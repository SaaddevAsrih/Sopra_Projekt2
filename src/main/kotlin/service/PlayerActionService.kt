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

    fun playRegionFromHand(indexRegion: Int) {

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