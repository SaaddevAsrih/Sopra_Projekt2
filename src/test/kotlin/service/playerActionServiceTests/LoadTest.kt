package service.playerActionServiceTests

import entity.Game
import entity.Player
import entity.PlayerType
import service.PlayerActionService
import service.RootService
import java.io.File
import kotlin.test.*

/**
 * This class tests the method [PlayerActionService.load].
 */
class LoadTest {

    /**
     * The [RootService] is initialized in the [setUp] function hence it is a late-initialized property.
     */
    private lateinit var root: RootService
    /**
     * The [PlayerActionService] is initialized in the [setUp] function hence it is a late-initialized property.
     */
    private lateinit var playerService : PlayerActionService

    /**
     * This function is executed before every test.
     * Creates a fresh RootService instance and binds PlayerActionService before each test.
     */
    @BeforeTest
    fun setUp() {
        root = RootService()
        playerService = root.playerActionService
    }

    /**
     * This function tests if there is no saved File.
     *
     * It sets the currentGame to null. Delete the savedGame file if one exists.
     */
    @Test
    fun fileDoesNotExists(){
        root.currentGame = null
        File("savedGame.json").delete()

        val actual = assertFailsWith<IllegalStateException> { root.playerActionService.load() }

        assertEquals("Path does not exist.", actual.message)
    }


    /**
     * This function tests if the load was successful.
     *
     * It creates a game with two players and saves it to savedGame.json. Then it verifies that
     * the file exists and is not empty. After that, resets currentGame to null and loads the savedGame.
     */
    @Test
    fun fileExists(){
        val forParameter = true
        val players1 = listOf(Player("Kevin", PlayerType.HOTSEAT), Player("Devin", PlayerType.HOTSEAT))
        root.currentGame = Game(players1, forParameter, forParameter,
            forParameter)

        File("savedGame.json").delete()
        root.playerActionService.save()

        assertTrue { File("savedGame.json").exists() }
        assertTrue { File("savedGame.json").length() > 0}

        root.currentGame = null

        root.playerActionService.load()
        assertTrue(root.currentGame != null)
        assertTrue { root.currentGame?.players?.size == 2 }
    }
}