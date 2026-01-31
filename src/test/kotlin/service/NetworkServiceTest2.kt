package service

import entity.Player
import entity.PlayerType
import org.junit.jupiter.api.Assertions.assertDoesNotThrow
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

/**
 * Second Test class for NetworkService.
 */
class NetworkServiceTest2 {

    private lateinit var rootServiceHost: RootService
    private lateinit var rootServiceGuest: RootService

    /**
     * Initialize both connections and start the game, so that the players of both games
     * (represented by [rootServiceHost] and [rootServiceGuest]) are in their turns.
     */
    @BeforeTest
    fun initConnections() {
        rootServiceHost = RootService()
        rootServiceGuest = RootService()

        rootServiceHost.networkService.hostGame("SoFarAway", "Test Host", null)
        rootServiceHost.waitForState(ConnectionState.WAITING_FOR_GUEST)
        val sessionID: String? = rootServiceHost.networkService.client?.sessionID

        if (sessionID != null) {
            rootServiceGuest.networkService.joinGame("SoFarAway", "Test Guest", sessionID)
        }
        rootServiceGuest.waitForState(ConnectionState.WAITING_FOR_INIT)

    }

    /**
     * busy waiting for the game represented by this [RootService] to reach the desired network [state].
     * Polls the desired state every 100 ms until the [timeout] is reached.
     *
     * This is a simplification hack for testing purposes, so that tests can be linearized on
     * a single thread.
     *
     * @param state the desired network state to reach
     * @param timeout maximum milliseconds to wait (default: 5000)
     * @throws IllegalStateException if desired state is not reached within the [timeout]
     */
    private fun RootService.waitForState(state: ConnectionState, timeout: Int = 5000) {
        var timePassed = 0
        while (timePassed < timeout) {
            if (networkService.connectionState == state)
                return
            else {
                Thread.sleep(100)
                timePassed += 100
            }
        }
        error("Did not arrive at state $state after waiting $timeout ms")
    }

    /**
     * Tests that disconnect sets client to null and updates state.
     */
    @Test
    fun testDisconnectClearsClient() {
        rootServiceHost.networkService.disconnect()

        assertDoesNotThrow { rootServiceHost.waitForState(ConnectionState.DISCONNECTED)  }
        assertNull(rootServiceHost.networkService.client)
    }

    /**
     * test if a SendSelectedStartingHandMessage reduces the hand size to tree cards
     */
    @Test
    fun testSendSelectedStartingHandMessage() {
        rootServiceHost.gameService.startGame(
            listOf(Player("Test Host", PlayerType.ONLINE),
                Player("Test Guest", PlayerType.ONLINE)),
            hotSeat = false, advancedMode = true, randomOrder = false)

        val game = rootServiceGuest.currentGame
        checkNotNull(game)
        val guestPlayer = game.players[1]

        rootServiceGuest.networkService.updateConnectionState(ConnectionState.SELECT_ADVANCED_MODE_CARDS)
        rootServiceGuest.networkService.sendSelectedStartingHandMessage(listOf(0, 2))

        assertEquals(3, guestPlayer.playerHand.size)
    }
}