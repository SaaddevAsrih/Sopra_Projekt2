package service

import kotlinx.serialization.json.Json
import kotlinx.serialization.modules.SerializersModule
import kotlinx.serialization.modules.polymorphic
import kotlinx.serialization.modules.subclass
import java.io.File
import entity.*

/**
 * @property module so that [SnapshotOfGame] is being serialized as [Game] and [SanctuaryCard] as [RegionCard].
 * @property format connects the [module] to the Json operations.
 * @param rootService the current RootService
 */
class PlayerActionService(private val rootService: RootService): AbstractRefreshingService() {

    val module = SerializersModule {
        polymorphic(SnapshotOfGame::class) {
            subclass(Game::class)
        }

    }

    val format = Json { serializersModule = module }

    // Buffer for online Phase 2 moves
    var pendingSanctuaryId: Int? = null

    /**
     * The player selects a sanctuary card from the `sanctuaryChoice` list.
     *
     * Preconditions:
     * - The game is initialized: `currentGame` is not null.
     * - The `sanctuaryChoice` list is not empty.
     * - `indexSanctuary` is a valid index within the `sanctuaryChoice` list.
     *
     * Postconditions:
     * - The current game state is saved for undo (`saveUndo()`).
     * - The selected sanctuary card is removed from `sanctuaryChoice`.
     * - The selected sanctuary card is added to the player's `sanctuaryPile`.
     * - The player's `chosenSanctuary` flag is set to `true`.
     * - The `refreshAfterSanctuaryPlaced` method is called.
     *
     * @param indexSanctuary The index of the sanctuary card to be selected in `sanctuaryChoice`.
     * @throws IllegalStateException if `currentGame` is null.
     * @throws IndexOutOfBoundsException if `indexSanctuary` is invalid.
     */
    fun chooseSanctuary(indexSanctuary: Int) {
        val currentGame = rootService.currentGame
        checkNotNull(currentGame) { "The game must not be null" }

        val currentPlayer = currentGame.players[currentGame.currentPlayer]
        require(currentPlayer.sanctuaryChoice.isNotEmpty()){"Sanctuary choice must have at least one choice"}
        require(indexSanctuary in currentPlayer.sanctuaryChoice.indices)
        { "The indexRegion $indexSanctuary is out of bounds" }

        if (currentGame.hotSeat) {
            rootService.gameService.saveUndo()
        }

        val cardToPlay = currentPlayer.sanctuaryChoice[indexSanctuary]
        currentPlayer.sanctuaryPile.add(cardToPlay)

        currentPlayer.sanctuaryChoice.removeAt(indexSanctuary)
        currentGame.sanctuaryDrawPile.addAll(currentPlayer.sanctuaryChoice)
        currentPlayer.sanctuaryChoice.clear()

        currentPlayer.chosenSanctuary = true
        onAllRefreshables { refreshAfterSanctuaryPlaced(cardToPlay,currentPlayer) }

        // transition in case it is the last round
        if (currentGame.roundCounter == 8) {
            if(currentGame.playOrder.last() == currentGame.currentPlayer){
                println("player chose a sanctuary and he is the last in the round")
                rootService.gameService.nextRound()
            }
            else {
                println("player chose a sanctuary and its the turn of the other player now")
                rootService.gameService.nextPlayer()
            }
        }
        // Network Hook
        if (rootService.networkService.client != null && currentPlayer.playerType != PlayerType.ONLINE) {
             if (currentGame.roundCounter == 8) {
                 // Round 8: No Region Draft. Send message immediately.
                 // We send a valid dummy region ID (e.g. 0) because receive side ignores it in Round 8.
                 val dummyRegionId = if(currentGame.regionChoice.isNotEmpty()) currentGame.regionChoice[0].id else 0
                 rootService.networkService.sendPhase2Message(dummyRegionId, cardToPlay.id)
                 pendingSanctuaryId = null
             } else {
                 // We chose a sanctuary, now we wait for the region choice.
                 // Store the sanctuary index for the PhaseTwoMessage.
                 pendingSanctuaryId = cardToPlay.id
             }
        }
    }


    /**
     * The player chooses a region card from the table (regionChoice).
     *
     * Preconditions:
     * - The game is initialised: [RootService.currentGame] is not null.
     * - The [indexRegion] is a valid index in the [Game.regionChoice] list.
     *
     * Postconditions:
     * - The current game state will be saved for Undo (saveUndo()).
     * - The chosen [entity.RegionCard] will be removed from [Game.regionChoice].
     * - The chosen [entity.RegionCard] will be added to the [entity.Player.playerHand].
     * - [entity.Player.chosenRegionCard] of the player will be set to `true`.
     * - The [Refreshable.refreshAfterRegionCardDrawn] method will be called.
     *
     * - [GameService.nextPlayer] is called.
     *
     * @param indexRegion The index of the region card to choose from `regionChoice`.
     * @throws IllegalStateException If [RootService.currentGame] is null.
     * @throws IndexOutOfBoundsException If [indexRegion] is invalid.
     */
    fun chooseRegionFromTable(indexRegion: Int) {

        val currentGame = rootService.currentGame
        checkNotNull(currentGame){"The game should not be null"}

        val currentPlayer = currentGame.players[currentGame.currentPlayer]
        // Capture acting player for network check later
        val actingPlayer = currentPlayer

        require(indexRegion in currentGame.regionChoice.indices){"The indexRegion $indexRegion is out of bounds"}

        if(currentGame.hotSeat) {
            rootService.gameService.saveUndo()
        }

        val cardToChoose = currentGame.regionChoice.removeAt(indexRegion)
        currentPlayer.playerHand.add(cardToChoose)
        currentPlayer.chosenRegionCard = true

        onAllRefreshables { refreshAfterRegionCardDrawn(cardToChoose,currentPlayer) }

        val currentOrderIdx = currentGame.playOrder.indexOf(currentGame.currentPlayer)
        if (currentOrderIdx == currentGame.playOrder.size - 1) {

            // Letzter Spieler war dran -> Neue Runde
            rootService.gameService.nextRound()
        }

        else {
            rootService.gameService.nextPlayer()
        }

        // Network Hook
        if (rootService.networkService.client != null && actingPlayer.playerType != PlayerType.ONLINE) {
            // Send PhaseTwoMessage with current region index and potentially buffered sanctuary index
            val sanctuaryId = pendingSanctuaryId
            rootService.networkService.sendPhase2Message(cardToChoose.id, sanctuaryId)
            pendingSanctuaryId = null
        }
    }

    /**
     * The player plays a regionCard with index [indexRegion] from his hand.
     *
     * @param indexRegion is an index of a region card, that should be played, in the player's hand.
     *
     * Preconditions:
     * - The game is initialised: [RootService.currentGame] is not null.
     * - The [indexRegion] is within bounds of hand.
     *
     * Postconditions:
     * - The current game state will be saved for Undo (saveUndo()).
     * - The chosen [entity.RegionCard] will be deleted from the [entity.Player.playerHand].
     * - The chosen [entity.RegionCard] will be added to [entity.Player.regionPile].
     * - [entity.Player.playedRegionCard] will be set to `true`.
     * - When all players played a region card the new play order is determined by invoking
     *  [GameService.determinePlayerOrder]. Then the [GameService.nextPlayer] updates the [entity.Game.currentPlayer].
     *  Next, the new player draws a sanctuary card via [GameService.drawSanctuary]. Finally, the
     *  [Refreshable.refreshAfterRegionCardRevealed] is called.
     *
     *  -Otherwise, only [GameService.nextPlayer] and [Refreshable.refreshAfterRegionCardPlayed] are invoked.
     *  Furthermore, if the next player is a bot then the next move will be decided.
     * @throws IllegalStateException when the [RootService.currentGame] is null.
     * @throws IndexOutOfBoundsException when [indexRegion] is out of bounds in hand.
     */
    fun playRegionFromHand(indexRegion: Int) {
        val currentGame = rootService.currentGame
        checkNotNull(currentGame) { "The game should not be null" }

        val currentPlayer = currentGame.players[currentGame.currentPlayer]
        require(indexRegion in currentPlayer.playerHand.indices) { "The indexRegion $indexRegion is out of bounds" }

        if (currentGame.hotSeat) {
            rootService.gameService.saveUndo()
        }

        val cardToPlay = currentPlayer.playerHand[indexRegion]
        currentPlayer.playerHand.removeAt(indexRegion)
        currentPlayer.regionPile.add(cardToPlay)

        currentPlayer.playedRegionCard = true
        currentPlayer.playedDiscoveryTime = cardToPlay.explorationTime

        val everyPlayerPlayed = currentGame.players.all { it.playedRegionCard }

        onAllRefreshables { refreshAfterRegionCardPlayed(cardToPlay,currentPlayer) }


        if (everyPlayerPlayed) {
            println("If every player played")
            onAllRefreshables { refreshAfterRegionCardRevealed() }

            rootService.gameService.determinePlayerOrder()

            // Set the first player in the new order as current
            currentGame.currentPlayer = currentGame.playOrder[0]
            onAllRefreshables { refreshAfterNextTurn() }

            rootService.gameService.drawSanctuary()
        }
        else{println("else of If every player played")
            rootService.gameService.nextPlayer()
        }

        // Round 8 Logic
        val earnedSanctuary = currentPlayer.sanctuaryChoice.isNotEmpty()

        // Network Hook
        if (rootService.networkService.client != null && currentPlayer.playerType != PlayerType.ONLINE) {
            // For Playing from Hands (Phase 1), we now send SelectedRegionCardMessage
            println("Network Hook first if")
            rootService.networkService.sendSelectedRegionCardMessage(cardToPlay.id)

            val realCurrentPlayer = currentGame.players[currentGame.currentPlayer]

            if (currentGame.roundCounter == 8 && realCurrentPlayer == currentPlayer && !earnedSanctuary) {

                // Round 8, No Sanctuary earned, No Draft. Turn is over.
                println("Round 8 with no sanctuary earned")
                val dummyRegionId = if (currentGame.regionChoice.isNotEmpty()) currentGame.regionChoice[0].id else 0
                rootService.networkService.sendPhase2Message(dummyRegionId, null)

                // Advance game state locally since we are auto-passing
                val currentOrderIdx = currentGame.playOrder.indexOf(currentGame.currentPlayer)
                if (currentOrderIdx == currentGame.playOrder.size - 1) {
                    println("Last Player")
                    rootService.gameService.nextRound()
                } else {
                    println("Not the last Player")
                    rootService.gameService.nextPlayer()
                }

                // Update Network State for the new player
                val nextPlayer = currentGame.players[currentGame.currentPlayer]
                if (nextPlayer.playerType == PlayerType.ONLINE) {
                    println("state waiting for opponent")
                    rootService.networkService.updateConnectionState(ConnectionState.PLAYING_WAITING_FOR_OPPONENT)
                } else {
                    // Start of Round 8 Phase 2 for next local player
                    println("playing phase two")
                    rootService.networkService.updateConnectionState(ConnectionState.PLAYING_PHASE_TWO)
                }
            }
        }
    }

    /**
     * This function is for saving the game.
     *
     * refreshAfterGameSaved is called.
     * @throws IllegalStateException if no game is running or if the game is in Network mode.
     */
    fun save() {
        val game = rootService.currentGame
        checkNotNull(game){"Game not started yet."}
        check(game.hotSeat){"In network games save is forbidden."}

        val toSave = format.encodeToString(Game.serializer(), game)
        val savedGame = File("savedGame.json")
        savedGame.writeText(toSave)

        onAllRefreshables { refreshAfterGameSaved() }
    }

    /**
     * This function is for loading the saved game.
     *
     * refreshAfterGameLoad is called.
     * @throws IllegalStateException if the File does not exist.
     */
    fun load() {
        check(File("savedGame.json").exists()){"Path does not exist."}

        val file = File("savedGame.json").readText()
        val data = format.decodeFromString(Game.serializer(), file)

        rootService.currentGame = data

        onAllRefreshables { refreshAfterGameLoad() }
    }

    /**
     * Undoes the last move played
     * Preconditions:
     * - At least one move has been played.
     * - It is not a network game.
     * Postconditions:
     * - The snapshot has been removed from the list of moves.
     * - The snapshot has been added to the redo list.
     * - The game state has been reverted to the snapshot.
     * @throws IllegalStateException if there is no move to undo
     * @throws IllegalStateException if it is a network game
     * @returns This method has no return value (`Unit`).
     */
    fun undo() {
        val game: Game? = rootService.currentGame
        checkNotNull(game)
        if (!game.hotSeat) throw IllegalStateException("In network games undo is forbidden.")
        if (game.undoStack.isEmpty()) throw IllegalStateException ("No move to undo.")

        val snapshot = game.undoStack.removeLast()
        game.redoStack.add(snapshot)

        // Stacks übernehmen, da kein Teil des Snapshots
        if (snapshot is Game) {
            snapshot.undoStack.clear()
            snapshot.undoStack.addAll(game.undoStack)

            snapshot.redoStack.clear()
            snapshot.redoStack.addAll(game.redoStack)
        }

        rootService.currentGame = snapshot as Game

        onAllRefreshables { refreshAfterUndo() }
    }

    /**
     * re-executes the last undone move
     * Preconditions:
     * - The redo list is not empty
     * - The game is not a network game
     * Postconditions:
     * - The snapshot has been removed from the redo list
     * - The snapshot has been added to the list of moves
     * - The snapshot has been restored
     * @throws IllegalStateException if no move has been made previously
     * @throws IllegalStateException if there is no move to undo
     * @throws IllegalStateException if it is a network game
     * @returns This method has no return value (`Unit`).
     */
    fun redo() {
        val game: Game? = rootService.currentGame
        checkNotNull(game)
        if (!game.hotSeat) throw IllegalStateException("In network games redo is forbidden.")
        if (game.redoStack.isEmpty()) throw IllegalStateException ("No move to redo.")

        val snapshot = game.redoStack.removeLast()
        game.undoStack.add(snapshot)

        // Stacks übernehmen, da kein Teil des Snapshots
        if (snapshot is Game) {
            snapshot.undoStack.clear()
            snapshot.undoStack.addAll(game.undoStack)

            snapshot.redoStack.clear()
            snapshot.redoStack.addAll(game.redoStack)
        }

        rootService.currentGame = snapshot as Game

        onAllRefreshables { refreshAfterRedo() }
    }
}