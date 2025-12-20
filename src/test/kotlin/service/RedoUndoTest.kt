package service

import entity.*
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals

/**
 * A class to test the functions redo und undo
 */
class RedoUndoTest {

    /**
     * This service is initialized in the [setUp] function hence it is a late-initialized property.
     */
    private lateinit var rootService: RootService
    private lateinit var playerActionService: PlayerActionService
    private lateinit var game: Game

    /**
     * Initialize service to set up the test environment.
     */
    @BeforeTest
    fun setUp() {
        rootService = RootService()
        playerActionService = PlayerActionService(rootService)

        val list = listOf<Player>(Player("Anna", PlayerType.HOTSEAT),
            Player("Bob", PlayerType.HOTSEAT))
        game = Game(list, true, advancedMode = false, randomOrder = true)
        val snap = SnapshotOfGame (list, true, advancedMode = false, randomOrder = true)
        game.undoStack.add(snap)
        game.redoStack.add(snap)
        rootService.currentGame = game
    }

    /**
     * test if redo works
     */
    @Test
    fun testIfRedoWorked() {
        playerActionService.redo()
        assertEquals(0, game.undoStack.size)
    }

    /**
     * test if undo works
     */
    @Test
    fun testUndoWorked() {
        playerActionService.undo()
        assertEquals(2, game.redoStack.size)
    }
}