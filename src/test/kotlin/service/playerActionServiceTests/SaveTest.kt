package service.playerActionServiceTests

import entity.Game
import entity.Player
import entity.PlayerType
import service.PlayerActionService
import service.RootService
import java.io.File
import kotlin.test.*

/**
 * This class tests the method [PlayerActionService.save].
 *
 * @property root is initialized in the [setUp] function hence it is a late-initialized property.
 * @property playerService is initialized in the [setUp] function hence it is a late-initialized property.
 */
class SaveTest {

    private lateinit var root: RootService

    private lateinit var playerService : PlayerActionService


    /**
     * This function is executed before every test.
     * Creates a fresh RootService instance and PlayerActionService before each test.
     */
    @BeforeTest
    fun setUp() {
        root = RootService()
        playerService = root.playerActionService

    }

    /**
     * This function tests the method if the game is null.
     *
     * Sets the currentGame to null and tries to save.
     */
    @Test
    fun gameIsNull(){
        root.currentGame = null

        val actual = assertFailsWith<IllegalStateException>{ playerService.save() }

        assertEquals("Game not started yet.", actual.message)
    }

    /**
     * This function tests if the save was successful.
     *
     * It creates a game with two players and saves it to savedGame.json. Then it verifies that
     * the file exists and is not empty. After that, resets currentGame to null and loads the savedGame.
     */
    @Test
    fun gameIsNotNull(){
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


    /**
     * This function tests the save(), if the game is in Network mode.
     */
    @Test
    fun gameIsInNetwork(){
        val forParameter = true
        val players1 = listOf(Player("Kevin", PlayerType.HOTSEAT), Player("Devin", PlayerType.HOTSEAT))
        root.currentGame = Game(players1, false, forParameter,
            forParameter)

        val actual = assertFailsWith<IllegalStateException> { playerService.save() }
        assertEquals("In network games save is forbidden.", actual.message)

    }

}