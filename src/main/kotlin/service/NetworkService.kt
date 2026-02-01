package service

import edu.udo.cs.sopra.ntf.*
import entity.*

/**
 * Service layer class that realizes the necessary logic for sending and receiving messages
 * in multiplayer network games. Bridges between the [NetworkClient] and the other services.
 *
 * @param rootService The [RootService] instance to access the other service methods and entity layer
 */
class NetworkService(private val rootService: RootService) : AbstractRefreshingService() {

    // Load cards once to have a shared reference for IDs (index in list)
    val allRegions: List<RegionCard>
    val allSanctuaries: List<SanctuaryCard>

    // State tracking for synchronization
    private var opponentSelectedRegion: Boolean = false

    /** Configuration for hosting a game */
    var hostAdvancedMode: Boolean = false
    var hostRandomOrder: Boolean = false

    /** Type of the local player (Human or Bot) */
    var localPlayerType: PlayerType = PlayerType.HOTSEAT


    init {
        val (regions, sanctuaries) = CardLoaderNew.loadAllCards()
        allRegions = regions
        allSanctuaries = sanctuaries
    }

    /** Network client. Nullable for offline games. */
    var client: NetworkClient? = null
        private set

    /**
     * current state of the connection in a network game.
     */
    var connectionState: ConnectionState = ConnectionState.DISCONNECTED

    /**
     * Connects to server and creates a new game session.
     *
     * @param secret Server secret.
     * @param name Player name.
     * @param sessionID identifier of the hosted session (to be used by guest on join)
     *
     * @throws IllegalStateException if already connected to another game or connection attempt fails
     */
    fun hostGame(secret: String, name: String, sessionID: String?) {
        if (!connect(secret, name)) {
            error("Connection failed")
        }
        updateConnectionState(ConnectionState.CONNECTED)

        if (sessionID.isNullOrBlank()) {
            client?.createGame(GAME_ID, "Welcome!")
        } else {
            client?.createGame(GAME_ID, sessionID, "Welcome!")
        }
        updateConnectionState(ConnectionState.WAITING_FOR_HOST_CONFIRMATION)
    }


    /**
     * Disconnects the [client] from the server, nulls it and updates the
     * [connectionState] to [ConnectionState.DISCONNECTED]. Can safely be called
     * even if no connection is currently active.
     */
    fun disconnect() {
        client?.apply {
            if (sessionID != null) leaveGame("Goodbye!")
            if (isOpen) disconnect()
        }
        client = null
        updateConnectionState(ConnectionState.DISCONNECTED)
    }


    /**
     * Connects to server and joins a game session as guest player.
     *
     * @param secret Server secret.
     * @param name Player name.
     * @param sessionID identifier of the joined session (as defined by host on create)
     *
     * @throws IllegalStateException if already connected to another game or connection attempt fails
     */
    fun joinGame(secret: String, name: String, sessionID: String) {

        if (!connect(secret, name)) {
            error("Connection failed")
        }
        updateConnectionState(ConnectionState.CONNECTED)

        client?.joinGame(sessionID, "Hello!")

        updateConnectionState(ConnectionState.WAITING_FOR_JOIN_CONFIRMATION)


    }

    /**
     * Connects to server, sets the [NetworkService.client] if successful and returns `true` on success.
     * @param secret Network secret. Must not be blank (i.e. empty or only whitespaces)
     * @param name Player name. Must not be blank
     *
     * @throws IllegalArgumentException if secret or name is blank
     * @throws IllegalStateException if already connected to another game
     */
    private fun connect(secret: String, name: String): Boolean {
        require(connectionState == ConnectionState.DISCONNECTED && client == null)
        { "already connected to another game" }

        require(secret.isNotBlank()) { "server secret must be given" }
        require(name.isNotBlank()) { "player name must be given" }

        val newClient =
            NetworkClient(
                playerName = name,
                host = SERVER_ADDRESS,
                secret = secret,
                networkService = this
            )

        if (newClient.connect()) {
            client = newClient
            updateConnectionState(ConnectionState.CONNECTED)
            return true
        } else {
            return false
        }

    }

    /**
     * set up the game using [GameService.startGame] and send the game init message
     * to the guest player. [connectionState] needs to be [ConnectionState.WAITING_FOR_GUEST].
     * This method should be called from the [NetworkClient] when the guest joined notification
     * arrived. See [NetworkClient.onPlayerJoined].
     *
     * @param hostPlayerName player name of the host player
     * @param guestPlayerNames player name of the guest player
     *
     * @throws IllegalStateException if [connectionState] != [ConnectionState.WAITING_FOR_GUEST]
     */
    fun sendInitMessage(hostPlayerName: String, guestPlayerNames: List<String>) {
        check(connectionState == ConnectionState.WAITING_FOR_GUEST)
        { "currently not prepared to start a new hosted game." }

        val allPlayers = mutableListOf<Player>()
        allPlayers.add(Player(hostPlayerName, localPlayerType))

        for (guestName in guestPlayerNames) {
            allPlayers.add(Player(guestName, PlayerType.ONLINE))
        }

        rootService.gameService.startGame(
            allPlayers,
            advancedMode = hostAdvancedMode,
            randomOrder = hostRandomOrder
        )
        val game = rootService.currentGame
        checkNotNull(game) { "game should not be null right after starting it." }

        // Construct InitMessage
        val playersList = mutableListOf<Pair<String, List<Int>>>()
        for (player in game.players) {
            val handIndices = mutableListOf<Int>()
            for (card in player.playerHand) {
                handIndices.add(allRegions.indexOf(card))
            }
            playersList.add(Pair(player.name, handIndices))
        }

        val regionIds = mutableListOf<Int>()

        // Add Table Cards first so Client can extract them
        for (card in game.regionChoice) {
            regionIds.add(allRegions.indexOf(card))
        }

        // Add Draw Pile Cards
        for (card in game.regionDrawPile) {
            regionIds.add(allRegions.indexOf(card))
        }

        val sanctuaryIds = mutableListOf<Int>()
        for (card in game.sanctuaryDrawPile) {
            sanctuaryIds.add(allSanctuaries.indexOf(card) + 68)
        }

        val message = InitMessage(
            players = playersList,
            drawStack = regionIds,
            sanctuaryStack = sanctuaryIds,
            isAdvanced = game.advancedMode
        )

        if (game.advancedMode) {
            updateConnectionState(ConnectionState.SELECT_ADVANCED_MODE_CARDS)
        } else {
            if (game.players[game.currentPlayer].playerType != PlayerType.ONLINE) {
                updateConnectionState(ConnectionState.PLAYING_SELECT_REGION_CARD)
            } else {
                updateConnectionState(ConnectionState.PLAYING_WAITING_FOR_OPPONENT)
            }
        }
        client?.sendGameActionMessage(message)
    }

    /**
     * Initializes the entity structure with the data given by the [InitMessage] sent by the host.
     * [connectionState] needs to be [ConnectionState.WAITING_FOR_INIT].
     * This method should be called from the [NetworkClient] when the host sends the init message.
     * See [NetworkClient.onInitReceived].
     *
     * @throws IllegalStateException if not currently waiting for an init message
     */
    fun onInitReceived(message: InitMessage, playerName: String) {
        if (connectionState != ConnectionState.WAITING_FOR_INIT) {
            throw IllegalStateException("not waiting for game init message. ")
        }

        // Determine correct hotSeat/Online player assignment
        val allPlayers = mutableListOf<Player>()

        // Use the order from the message to ensure consistent player order
        for ((name, cardIndices) in message.players) {

            val type = if (name == playerName) localPlayerType else PlayerType.ONLINE
            val player = Player(name, type)


            // Setup initial hand
            player.playerHand.clear()


            for (index in cardIndices) {
                if (index in allRegions.indices) {
                    player.playerHand.add(allRegions[index])
                }
            }
            allPlayers.add(player)
        }

        //rootService.gameService.startGame(allPlayers, advancedMode = message.isAdvanced, randomOrder = false)
        val game = Game(allPlayers,false, message.isAdvanced, false)
        rootService.currentGame = game

        // Setup draw piles
        for (index in message.drawStack) {
            if (index in allRegions.indices) {
                game.regionDrawPile.add(allRegions[index])
            }
        }

        for (index in message.sanctuaryStack) {
            if (index in 68..112) {
                game.sanctuaryDrawPile.add(allSanctuaries[index - 68])
            }
        }

        rootService.gameService.refillRegionTable()

        if (game.advancedMode) {
            updateConnectionState(ConnectionState.SELECT_ADVANCED_MODE_CARDS)
        } else {
            if (game.players[game.currentPlayer].playerType != PlayerType.ONLINE) {
                updateConnectionState(ConnectionState.PLAYING_SELECT_REGION_CARD)
            } else {
                updateConnectionState(ConnectionState.PLAYING_WAITING_FOR_OPPONENT)
            }
        }
        rootService.gameService.determinePlayerOrder()

        onAllRefreshables { refreshAfterGameStart() }
    }

    /**
     * Updates the [connectionState] to [newState] and notifies
     * all Refreshables via [Refreshable.refreshConnectionState]
     */
    fun updateConnectionState(newState: ConnectionState) {
        this.connectionState = newState
        onAllRefreshables {
            refreshConnectionState(newState)
        }
    }

    /**
     * Notify Refreshables that a player joined.
     */
    fun onPlayerJoined(sender: String) {
        onAllRefreshables {
            refreshAfterPlayerJoined(sender)
        }
    }

    /**
     * function to send the chosen hand cards in advanced mode
     */
    fun sendSelectedStartingHandMessage(cards: List<Int>) {
        check(connectionState == ConnectionState.SELECT_ADVANCED_MODE_CARDS)

        client?.sendGameActionMessage(SelectedStartingHandMessage(cards))

        val game = rootService.currentGame
        checkNotNull(game) { "Game must be started" }

        // Check if we stay in Setup Phase (anyone still has 5 cards)
        // We look at all players because if ANYONE is not ready, we are not in Playing Phase yet.
        if (game.players.any { it.playerHand.size == 5 }) {
            updateConnectionState(ConnectionState.SELECT_ADVANCED_MODE_CARDS)
        } else {
            // Setup Done. Transitioning to Phase 1.
            // We need to know who is the NEXT player to set the correct state.
            // Since this method is called before nextPlayer(), we calculate it manually.
            val currentPlayOrder = game.playOrder
            val currentPlayerId = game.currentPlayer
            val currentIndexInPlayOrder = currentPlayOrder.indexOf(currentPlayerId)
            val nextIndexInPlayOrder = (currentIndexInPlayOrder + 1) % currentPlayOrder.size
            val nextPlayerId = currentPlayOrder[nextIndexInPlayOrder]
            val nextPlayer = game.players[nextPlayerId]

            if (nextPlayer.playerType == PlayerType.ONLINE) {
                updateConnectionState(ConnectionState.PLAYING_WAITING_FOR_OPPONENT)
            } else {
                updateConnectionState(ConnectionState.PLAYING_SELECT_REGION_CARD)
            }
        }
    }

    /**
     * Sends the selected region card to the opponent and updates the state.
     */
    fun sendSelectedRegionCardMessage(cardId: Int) {
        check(connectionState == ConnectionState.PLAYING_SELECT_REGION_CARD ||
                connectionState == ConnectionState.PLAYING_WAITING_FOR_OPPONENT)
        /*val game = rootService.currentGame
        checkNotNull(game) { "Game must be started" }*/
        client?.sendGameActionMessage(SelectedRegionCardMessage(cardId))

        updateStateBasedOnTurn()
    }

    /**
     * Sends the Phase Two selection (Region + Sanctuary) to the opponent.
     */
    fun sendPhase2Message(regionId: Int?, sanctuaryId: Int?) {
        check(connectionState == ConnectionState.PLAYING_PHASE_TWO)
        /*val game = rootService.currentGame
        checkNotNull(game) { "Game must be started" }*/

        client?.sendGameActionMessage(
            PhaseTwoMessage(
                selectedRegionCard = regionId,
                selectedSanctuaryCard = sanctuaryId
            )
        )

        // After sending, logic in PlayerActionService updates the game state.
        updateStateBasedOnTurn()
    }

    /**
     * Handles opponent's region card selection.
     * Updates local state via [PlayerActionService.chooseRegionFromTable] and manages phase transition.
     *
     * @param message [SelectedRegionCardMessage] with selected card index.
     */
    fun onSelectedRegionCardMessageReceived(message: SelectedRegionCardMessage) {
        val game = rootService.currentGame
        checkNotNull(game) { "Game must be started" }
        require(connectionState == ConnectionState.PLAYING_WAITING_FOR_OPPONENT)

        // Gegner bestimmen und aktiven Spieler setzen
        val opponentIndex = game.players.indexOfFirst { it.playerType == PlayerType.ONLINE }
        require(opponentIndex != -1) { "No opponent player found" }
        game.currentPlayer = opponentIndex

        // Find the card from the message ID
        val cardId = message.selectedCard
        require(cardId in allRegions.indices) { "Invalid region card ID" }
        val card = allRegions[cardId]

        val player = game.players[game.currentPlayer]
        val handIndex = player.playerHand.indexOf(card)

        rootService.playerActionService.playRegionFromHand(handIndex)

        opponentSelectedRegion = true

        updateStateBasedOnTurn()
    }

    /**
     * Handles opponent's starting hand selection.
     * Updates the online player's hand with cards corresponding to the received IDs.
     *
     * @param message [SelectedStartingHandMessage] with selected card IDs.
     */
    fun onSelectedStartingHandMessageReceived(message: SelectedStartingHandMessage) {
        val game = rootService.currentGame
        checkNotNull(game) { "Game must be started" }

        for (player in game.players) {
            if (player.playerType == PlayerType.ONLINE) {
                player.playerHand.clear()
                for (index in message.selectedCards) {
                    if (index in allRegions.indices) {
                        player.playerHand.add(allRegions[index])
                    }
                }
            }
        }
        rootService.gameService.nextPlayer()

        if (connectionState == ConnectionState.SELECT_ADVANCED_MODE_CARDS) {

            // Check if the NEW current player still needs to discard (Hand size 5)
            // If so, stay in SELECT_ADVANCED_MODE_CARDS (waiting for them to act)
            // If hand size is 3, they are ready -> Phase 1 starts (or they wait)

            val currentPlayer = game.players[game.currentPlayer]

            if (currentPlayer.playerHand.size == 5) {
                // Still setup phase for the new player
                updateConnectionState(ConnectionState.SELECT_ADVANCED_MODE_CARDS)
            } else {
                // Setup done for everyone (assuming 2 players or sequential completeness)
                if (currentPlayer.playerType != PlayerType.ONLINE) {
                    updateConnectionState(ConnectionState.PLAYING_SELECT_REGION_CARD)
                } else {
                    updateConnectionState(ConnectionState.PLAYING_WAITING_FOR_OPPONENT)
                }
            }
        }
    }

    /**
     * Handles opponent's Phase Two actions (playing region and optional sanctuary).
     * Replicates moves locally via [PlayerActionService.playRegionFromHand] and [PlayerActionService.chooseSanctuary].
     *
     * @param message [PhaseTwoMessage] with played region and optional sanctuary.
     */
    fun onPhase2MessageReceived(message: PhaseTwoMessage) {
        check(connectionState == ConnectionState.PLAYING_WAITING_FOR_OPPONENT)

        val game = rootService.currentGame
        checkNotNull(game) { "Game must be started" }

        val player = game.players[game.currentPlayer]

        // If a sanctuary was selected, find it in the player's choices
        val sanctuaryId = message.selectedSanctuaryCard
        if (sanctuaryId != null) {

            require(sanctuaryId in 68..112) { "Invalid sanctuary card ID" }
            val sanctuaryCard = allSanctuaries[sanctuaryId - 68]

            // Check if sanctuary is available
            require(sanctuaryCard in player.sanctuaryChoice) { "Selected sanctuary card not found in choice" }
            val sanctuaryIndex = player.sanctuaryChoice.indexOf(sanctuaryCard)

        rootService.playerActionService.chooseSanctuary(sanctuaryIndex)
        }

        // In Round 8, there is no drafting (Phase 2 part 2).
        if (game.roundCounter != 8) {
            val regionId = message.selectedRegionCard
            require(regionId in allRegions.indices) { "Invalid region card ID" }
            checkNotNull(regionId)
            val regionCard = allRegions[regionId]

            // Check if card is on the table
            require(regionCard in game.regionChoice) { "Selected region card not found on table" }
            val tableIndex = game.regionChoice.indexOf(regionCard)


            rootService.playerActionService.chooseRegionFromTable(tableIndex)
        }

        updateStateBasedOnTurn()
    }

    /**
     * Updates the connection state based on whose turn it is and the current phase.
     */
    private fun updateStateBasedOnTurn() {
        val game = rootService.currentGame ?: return
        val player = game.players[game.currentPlayer]

        if (player.playerType == PlayerType.ONLINE) {
            updateConnectionState(ConnectionState.PLAYING_WAITING_FOR_OPPONENT)
        } else {
            // It is my turn. 
            // If I have already played my region card (Phase 1), I am now in Phase 2 (Drafting).
            // If I haven't played my region card, I am in Phase 1.
            if (player.playedRegionCard) {
                updateConnectionState(ConnectionState.PLAYING_PHASE_TWO)
            } else {
                updateConnectionState(ConnectionState.PLAYING_SELECT_REGION_CARD)
            }
        }
    }
    /**
     * Object for the Server insides
     */
    companion object {
        /** URL of the BGW net server hosted for SoPra participants */
        const val SERVER_ADDRESS = "sopra.cs.tu-dortmund.de:80/bgw-net/connect"

        /** Name of the game as registered with the server */
        const val GAME_ID = "FarAway"
    }
}
