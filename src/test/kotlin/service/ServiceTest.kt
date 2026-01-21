package service

import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/**
 * Class that tests if [Refreshable] inside [GameService] and [PlayerActionService] works.
 * [RefreshableTest] is used to validate correct refreshing behavior even though no GUI
 * is present.
 */
class ServiceTest {

    /**
     * The [RootService] is initialized in the [setUpGame] function
     * hence it is a late-initialized property.
     */
    private lateinit var rootService: RootService

    /**
     * This [setUpGame] function is executed before every test
     * due to the [BeforeTest] annotation.
     */
    @BeforeTest
    fun setUpGame() {
        rootService = RootService()
    }

    /**
     * Tests if [RootService.addRefreshable] adds a [Refreshable] to
     * its service classes.
     */
    @Test
    fun testRootServiceSingleRefreshable() {
        val testRefreshable = RefreshableTest()
        rootService.addRefreshable(testRefreshable)

        // Test if testRefreshable was successfully added to GameService
        assertFalse(testRefreshable.refreshAfterGameStartCalled)
        rootService.gameService.onAllRefreshables { refreshAfterGameStart() }
        assertTrue(testRefreshable.refreshAfterGameStartCalled)
        testRefreshable.reset()

        // Test if testRefreshable was successfully added to PlayerActionService
        assertFalse(testRefreshable.refreshAfterGameStartCalled)
        rootService.playerActionService.onAllRefreshables { refreshAfterGameStart() }
        assertTrue(testRefreshable.refreshAfterGameStartCalled)
        testRefreshable.reset()

    }

    /**
     * Tests if [RootService.addRefreshable] adds a [Refreshable] to
     * its service classes.
     */
    @Test
    fun testRootServiceMultiRefreshable() {
        val testRefreshable1 = RefreshableTest()
        val testRefreshable2 = RefreshableTest()
        rootService.addRefreshables(testRefreshable1, testRefreshable2)

        // Test if testRefreshables were successfully added to GameService
        assertFalse(testRefreshable1.refreshAfterGameStartCalled)
        assertFalse(testRefreshable2.refreshAfterGameStartCalled)
        rootService.gameService.onAllRefreshables { refreshAfterGameStart()}
        assertTrue(testRefreshable1.refreshAfterGameStartCalled)
        assertTrue(testRefreshable2.refreshAfterGameStartCalled)
        testRefreshable1.reset()
        testRefreshable2.reset()

        // Test if testRefreshable was successfully added to PlayerActionService
        assertFalse(testRefreshable1.refreshAfterGameStartCalled)
        assertFalse(testRefreshable2.refreshAfterGameStartCalled)
        rootService.playerActionService.onAllRefreshables { refreshAfterGameStart() }
        assertTrue(testRefreshable1.refreshAfterGameStartCalled)
        assertTrue(testRefreshable2.refreshAfterGameStartCalled)
        testRefreshable1.reset()
        testRefreshable2.reset()

    }

}