package service

import edu.udo.cs.sopra.ntf.*
import service.message.*
import entity.*
// import tools.aqua.bgw.net.common.Message import tools.aqua.bgw.net.common.response.*

/**
 * Service layer class that realizes the necessary logic for sending and receiving messages
 * in multiplayer network games. Bridges between the [NetworkClient] and the other services.
 *
 * @param rootService The [RootService] instance to access the other service methods and entity layer
 */

class NetworkService(private val rootService: RootService) : AbstractRefreshingService() {

    companion object {
        /** URL of the BGW net server hosted for SoPra participants */
        const val SERVER_ADDRESS = "sopra.cs.tu-dortmund.de:80/bgw-net/connect"

        /** Name of the game as registered with the server */
        const val GAME_ID = "Faraway"
    }


    // Load cards once to have a shared reference for IDs (index in list)
    private val allRegions: List<RegionCard>
    private val allSanctuaries: List<SanctuaryCard>

    // State tracking for synchronization
    private var opponentSelectedRegion: Boolean = false

    init {
        val (regions, sanctuaries) = CardLoaderNew.loadAllCards()
        allRegions = regions
        allSanctuaries = sanctuaries
    }


    // Simple ID mapping using entity ID
    private fun getCardId(card: RegionCard): Int = card.id
    private fun getCardId(card: SanctuaryCard): Int = card.id

    private fun getRegionCardById(id: Int): RegionCard? = allRegions.getOrNull(id)
    private fun getSanctuaryCardById(id: Int): SanctuaryCard? = allSanctuaries.getOrNull(id)


    /** Network client. Nullable for offline games. */
    var client: NetworkClient? = null
        private set

    /**
     * current state of the connection in a network game.
     */
    var connectionState: ConnectionState = ConnectionState.DISCONNECTED
        private set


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

        try {
            newClient.connect()
            this.client = newClient
            return true
        } catch (_: Exception) {
            return false
        }

    }

    /**
     * set up the game using [GameService.startNewGame] and send the game init message
     * to the guest player. [connectionState] needs to be [ConnectionState.WAITING_FOR_GUEST].
     * This method should be called from the [NetworkClient] when the guest joined notification
     * arrived. See [NetworkClient.onPlayerJoined].
     *
     * @param hostPlayerName player name of the host player
     * @param guestPlayerName player name of the guest player
     *
     * @throws IllegalStateException if [connectionState] != [ConnectionState.WAITING_FOR_GUEST]
     */
    fun sendInitMessage(hostPlayerName: String, guestPlayerName: String) {
        check(connectionState == ConnectionState.WAITING_FOR_GUEST)
        { "currently not prepared to start a new hosted game." }

        rootService.gameService.startGame(
            listOf(
                Player(hostPlayerName, PlayerType.HOTSEAT),
                Player(guestPlayerName, PlayerType.ONLINE)
            )
        )
        val game = rootService.currentGame
        checkNotNull(game) { "game should not be null right after starting it." }

        // Construct InitMessage
        val playersList = mutableListOf<Pair<String, List<Int>>>()
        for (player in game.players) {
            val cardIds = mutableListOf<Int>()
            for (card in player.playerHand) {
                cardIds.add(getCardId(card))
            }
            playersList.add(player.name to cardIds)
        }

        val regionIds = mutableListOf<Int>()
        for (card in game.regionDrawPile) {
            regionIds.add(getCardId(card))
        }

        val sanctuaryIds = mutableListOf<Int>()
        for (card in game.sanctuaryDrawPile) {
            sanctuaryIds.add(getCardId(card))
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
            updateConnectionState(ConnectionState.PLAYING_SELECT_REGION_CARD)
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
    fun onInitReceived(message: InitMessage, playerName: String, otherPlayerName: String) {
        if (connectionState != ConnectionState.WAITING_FOR_INIT) {
            throw IllegalStateException("not waiting for game init message. ")
        }

        val player1 = Player(otherPlayerName, PlayerType.ONLINE)
        val player2 = Player(playerName, PlayerType.HOTSEAT)

        // Setup initial hands based on message

        for ((name, cardIds) in message.players) {

            // Determine which player object corresponds to the name
            val player: Player
            if (name == playerName) {
                player = player2
            } else {
                player = player1
            }

            player.playerHand.clear()

            // Add cards to hand
            for (id in cardIds) {
                val card = getRegionCardById(id)
                if (card != null) {
                    player.playerHand.add(card)
                }
            }
        }

        rootService.gameService.startGame(listOf(player1, player2))
        val game = rootService.currentGame!!

        // Setup draw piles
        game.regionDrawPile.clear()
        for (id in message.drawStack) {
            val card = getRegionCardById(id)
            if (card != null) {
                game.regionDrawPile.add(card)
            }
        }

        game.sanctuaryDrawPile.clear()
        for (id in message.sanctuaryStack) {
            val card = getSanctuaryCardById(id)
            if (card != null) {
                game.sanctuaryDrawPile.add(card)
            }
        }

        if (game.advancedMode) {
            updateConnectionState(ConnectionState.SELECT_ADVANCED_MODE_CARDS)
        } else {
            updateConnectionState(ConnectionState.PLAYING_SELECT_REGION_CARD)
        }
        onAllRefreshables { refreshAfterGameStart() }
    }

    /**
     * Updates the [connectionState] to [newState] and notifies
     * all refreshables via [Refreshable.refreshConnectionState]
     */
    fun updateConnectionState(newState: ConnectionState) {
        this.connectionState = newState
        onAllRefreshables {
            refreshConnectionState(newState)
        }
    }

    /**
     * Sends the selected starting hand to the opponent and updates the state.
     */
    fun sendSelectedStartingHandMessage(selectedCardIds: List<Int>) {
        check(connectionState == ConnectionState.SELECT_ADVANCED_MODE_CARDS)
        client?.sendGameActionMessage(SelectedStartingHandMessage(selectedCardIds))
        updateConnectionState(ConnectionState.PLAYING_SELECT_REGION_CARD)
    }

    /**
     * Sends the selected region card to the opponent and updates the state.
     */
    fun sendSelectedRegionCardMessage(cardIndex: Int) {
        check(connectionState == ConnectionState.PLAYING_SELECT_REGION_CARD)
        client?.sendGameActionMessage(SelectedRegionCardMessage(cardIndex))

        if (opponentSelectedRegion) {
            updateConnectionState(ConnectionState.PLAYING_PHASE_TWO)
            opponentSelectedRegion = false // Reset for next round
        } else {
            updateConnectionState(ConnectionState.PLAYING_WAITING_FOR_OPPONENT)
        }
    }

    /**
     * Sends the Phase Two selection (Region + Sanctuary) to the opponent.
     */
    fun sendPhase2Message(regionIndex: Int, sanctuaryIndex: Int?) {
        check(connectionState == ConnectionState.PLAYING_PHASE_TWO)
        client?.sendGameActionMessage(
            PhaseTwoMessage(
                selectedRegionCard = regionIndex,
                selectedSanctuaryCard = sanctuaryIndex
            )
        )

        // After sending, we wait for the next round or end game
        updateConnectionState(ConnectionState.PLAYING_WAITING_FOR_OPPONENT)
    }

    /**
     * Handles the region card selection message sent by the opponent.
     *
     * This method is triggered when the opponent chooses a region card from the table.
     * It extracts the card index from the message and delegates the action to [PlayerActionService.chooseRegionFromTable],
     * which updates the local game state to reflect the opponent's choice (e.g., removing the card from the table).
     *
     * @param message The [SelectedRegionCardMessage] containing the index of the selected card.
     */
    fun onSelectedRegionCardMessageReceived(message: SelectedRegionCardMessage) {
        rootService.playerActionService.chooseRegionFromTable(message.selectedCard)
        opponentSelectedRegion = true

        // If I am waiting for opponent (meaning I already played), we move to Phase 2
        if (connectionState == ConnectionState.PLAYING_WAITING_FOR_OPPONENT) {
            updateConnectionState(ConnectionState.PLAYING_PHASE_TWO)
            opponentSelectedRegion = false // Reset
        }
    }

    /**
     * Handles the starting hand selection message sent by the opponent.
     *
     * This method is triggered when the opponent has finished selecting their starting hand.
     * It ensures that the local representation of the opponent's hand matches their selection.
     * Note: This method currently updates the [entity.Player.playerHand] of the online player directly.
     *
     * @param message The [SelectedStartingHandMessage] containing the IDs of the selected cards.
     */
    fun onSelectedStartingHandMessageReceived(message: SelectedStartingHandMessage) {
        val game = rootService.currentGame
        checkNotNull(game) { "Game must be started" }

        val player = game.players.firstOrNull { it.playerType == PlayerType.ONLINE }
        if (player != null) {
            player.playerHand.clear()
            for (id in message.selectedCards) {
                val card = getRegionCardById(id)
                if (card != null) {
                    player.playerHand.add(card)
                }
            }
        }
    }

    /**
     * Handles the 'Phase Two' message sent by the opponent.
     *
     * This method is triggered when the opponent plays a region card from their hand and optionally places a sanctuary card.
     * It is crucial for synchronizing the game state, as it replicates the opponent's move locally:
     * 1. Calls [PlayerActionService.playRegionFromHand] to play the opponent's region card.
     * 2. If a sanctuary was chosen, calls [PlayerActionService.chooseSanctuary] to handle that action.
     *
     * Without this handler, the local game would not know that the opponent has made their move.
     *
     * @param message The [PhaseTwoMessage] containing the index of the played region card and optional sanctuary card.
     */
    fun onPhase2MessageReceived(message: PhaseTwoMessage) {
        {
            rootService.playerActionService.playRegionFromHand(message.selectedRegionCard)
            if (message.selectedSanctuaryCard != null) {
                rootService.playerActionService.chooseSanctuary(message.selectedSanctuaryCard!!)
            }
        }
    }
}

