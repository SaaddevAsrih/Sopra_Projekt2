package service

import entity.Game
import entity.RegionCard
import entity.SanctuaryCard
import entity.SnapshotOfGame
import kotlinx.serialization.json.Json
import kotlinx.serialization.modules.SerializersModule
import kotlinx.serialization.modules.polymorphic
import kotlinx.serialization.modules.subclass
import java.io.File
import entity.PlayerType


/**
 * @property module so that [SnapshotOfGame] is being serialized as [Game] and [SanctuaryCard] as [RegionCard].
 * @property format connects the [module] to the Json operations.
 */
class PlayerActionService(private val rootService: RootService): AbstractRefreshingService() {


    val module = SerializersModule {
        polymorphic(SnapshotOfGame::class) {
            subclass(Game::class)
        }

        polymorphic(SanctuaryCard::class){
            subclass(RegionCard::class)
        }

    }

    val format = Json { serializersModule = module }

    fun chooseSanctuary(indexSanctuary: Int) {

    }

    fun chooseRegionFromTable(indexRegion: Int) {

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
     *  Furthermore, if the next player is a bot then [BotService.determineNextMove] will be  called.
     * @throws IllegalStateException when the [RootService.currentGame] is null.
     * @throws IndexOutOfBoundsException when [indexRegion] is out of bounds in hand.
     */
    fun playRegionFromHand(indexRegion: Int) {
        val currentGame = rootService.currentGame
        checkNotNull(currentGame) { "The game should not be null" }

        val currentPlayer = currentGame.players[currentGame.currentPlayer]
        require(indexRegion in currentPlayer.playerHand.indices) { "The indexRegion $indexRegion is out of bounds" }

        if (currentGame.hotSeat == true) {
            rootService.gameService.saveUndo()
        }

        val cardToPlay = currentPlayer.playerHand[indexRegion]
        currentPlayer.playerHand.removeAt(indexRegion)
        currentPlayer.regionPile.add(cardToPlay)

        currentPlayer.playedRegionCard = true
        currentPlayer.playedDiscoveryTime = cardToPlay.explorationTime

        // determine if every player has already played
        var everyPlayerPlayed = true
        for (player in currentGame.players) {
            if (player.playedRegionCard == false) {
                everyPlayerPlayed = false
            }
        }

        if (everyPlayerPlayed) {
            rootService.gameService.determinePlayerOrder()
            rootService.gameService.nextPlayer()
            rootService.gameService.drawSanctuary()
            onAllRefreshables { refreshAfterRegionCardRevealed() }
        }
        else{
            rootService.gameService.nextPlayer()
            onAllRefreshables { refreshAfterRegionCardPlayed() }

            val newCurrentPlayerPlayerType = currentGame.players[currentGame.currentPlayer].playerType
            // if the next player is bot
            if(newCurrentPlayerPlayerType == PlayerType.TEST_BOT ||
                newCurrentPlayerPlayerType == PlayerType.TOURNAMENT_BOT) {
                rootService.botService.determineNextMove()
            }
         }
    }

    /**
     * This function is for saving the game.
     *
     * refreshAfterGameSaved is called.
     * @throws IllegalStateException if no game is running.
     */
    fun save() {
        val game = rootService.currentGame
        checkNotNull(game){"Game not started yet."}

        val data = game
        val toSave = format.encodeToString(data)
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
        val data = format.decodeFromString<Game>(file)

        rootService.currentGame = data

        onAllRefreshables { refreshAfterGameLoad() }
    }

    fun undo() {

    }

    fun redo() {

    }
}