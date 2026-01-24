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

    var pendingRegionCardIndex: Int? = null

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
                rootService.gameService.nextRound()
            }
            else {
                rootService.gameService.nextPlayer()
            }
        }
        // Network Hook
        if (rootService.networkService.client != null && currentPlayer.playerType != PlayerType.ONLINE) {
             val regionIndex = pendingRegionCardIndex
             // Only send if we have a pending region card (meaning we are in Phase 2 flow)
             if (regionIndex != null) {
                 rootService.networkService.sendPhase2Message(regionIndex, indexSanctuary)
                 pendingRegionCardIndex = null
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
        // Network Hook
        val game = rootService.currentGame
        if (game != null && rootService.networkService.client != null) {
            val player = game.players[game.currentPlayer]
             if (player.playerType != PlayerType.ONLINE) {
                 rootService.networkService.sendSelectedRegionCardMessage(indexRegion)
             }
        }

        val currentGame = rootService.currentGame
        checkNotNull(currentGame){"The game should not be null"}

        val currentPlayer = currentGame.players[currentGame.currentPlayer]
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
            onAllRefreshables { refreshAfterRegionCardRevealed() }

            rootService.gameService.determinePlayerOrder()

            // Set the first player in the new order as current
            currentGame.currentPlayer = currentGame.playOrder[0]
            onAllRefreshables { refreshAfterNextTurn() }

            rootService.gameService.drawSanctuary()
        }
        else{
            rootService.gameService.nextPlayer()
        }
        // Network Hook
        if (rootService.networkService.client != null && currentPlayer.playerType != PlayerType.ONLINE) {
            // Check if we expect a sanctuary choice
            // Rule: playedDiscoveryTime > oldDiscoveryTime
            if (currentPlayer.playedDiscoveryTime > currentPlayer.oldDiscoveryTime) {
                // Buffer the index and wait for chooseSanctuary
                pendingRegionCardIndex = indexRegion
            } else {
                // No sanctuary expected, send immediately with null
                rootService.networkService.sendPhase2Message(indexRegion, -1)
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