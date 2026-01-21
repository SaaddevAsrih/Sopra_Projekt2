package service

import edu.udo.cs.sopra.ntf.InitMessage
import edu.udo.cs.sopra.ntf.PhaseTwoMessage
import edu.udo.cs.sopra.ntf.SelectedRegionCardMessage
import edu.udo.cs.sopra.ntf.SelectedStartingHandMessage
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertFalse
import kotlin.test.BeforeTest
import kotlin.test.assertNotNull

/**
 * Test class for NetworkService
 */
class NetworkServiceTest {

    private lateinit var rootService: RootService
    private lateinit var networkService: NetworkService
    private lateinit var rootServiceHost: RootService
    private lateinit var rootServiceGuest: RootService

    /**
     * Sets up the test environment before each test.
     */
    @BeforeTest
    fun setup() {
        rootService = RootService()
        rootServiceHost = RootService()
        rootServiceGuest = RootService()
        networkService = NetworkService(rootService)
    }

    /**
     * Tests initial state and constants.
     */
    @Test
    fun testInitialStateAndConstants() {
        assertEquals(ConnectionState.DISCONNECTED, networkService.connectionState)
        assertNull(networkService.client)
        assertFalse(networkService.hostAdvancedMode)
        assertEquals("sopra.cs.tu-dortmund.de:80/bgw-net/connect", NetworkService.SERVER_ADDRESS)
        assertEquals("Faraway", NetworkService.GAME_ID)
    }

    /**
     * Tests disconnect functionality.
     */
    @Test
    fun testDisconnect() {
        networkService.disconnect()
        assertEquals(ConnectionState.DISCONNECTED, networkService.connectionState)
        assertNull(networkService.client)

    }

    /**
     * Tests that sending messages throws exceptions when in wrong state.
     */
    @Test
    fun testSendMessagesWrongState() {
        assertThrows<IllegalStateException> {
            networkService.sendInitMessage("Host", listOf("Guest"))
        }

        assertThrows<IllegalStateException> {
            networkService.sendSelectedRegionCardMessage(0)
        }

        assertThrows<IllegalStateException> {
            networkService.sendPhase2Message(0, 0)
        }
    }

    /**
     * Tests that receiving messages throws exceptions when in wrong state.
     */
    @Test
    fun testReceiveMessagesWrongState() {
        val initMessage = InitMessage(
            players = listOf("Player1" to listOf(0, 1, 2)),
            drawStack = listOf(3, 4, 5),
            sanctuaryStack = listOf(0, 1, 2),
            isAdvanced = false
        )

        assertThrows<IllegalStateException> {
            networkService.onInitReceived(initMessage, "Player1", "Player2")
        }

        val phase2Message = PhaseTwoMessage(
            selectedRegionCard = 0,
            selectedSanctuaryCard = null
        )

        assertThrows<IllegalStateException> {
            networkService.onPhase2MessageReceived(phase2Message)
        }
    }

    /**
     * Tests that message handlers throw exceptions when game is null.
     */
    @Test
    fun testMessageHandlersWithNullGame() {
        assertThrows<IllegalStateException> {
            networkService.onSelectedRegionCardMessageReceived(
                SelectedRegionCardMessage(selectedCard = 0)
            )
        }

        assertThrows<IllegalStateException> {
            networkService.onSelectedStartingHandMessageReceived(
                SelectedStartingHandMessage(selectedCards = listOf(0, 1, 2))
            )
        }

        networkService.updateConnectionState(ConnectionState.PLAYING_WAITING_FOR_OPPONENT)
        assertThrows<IllegalStateException> {
            networkService.onPhase2MessageReceived(
                PhaseTwoMessage(selectedRegionCard = 0, selectedSanctuaryCard = null)
            )
        }
    }

    /**
     * Tests hostAdvancedMode property.
     */
    @Test
    fun testHostAdvancedMode() {
        networkService.hostAdvancedMode = true
        assertEquals(true, networkService.hostAdvancedMode)

        networkService.hostAdvancedMode = false
        assertEquals(false, networkService.hostAdvancedMode)
    }

    /**
     * Tests state transition for sendSelectedRegionCardMessage.
     */
    @Test
    fun testSendSelectedRegionCardStateTransition() {
        networkService.updateConnectionState(ConnectionState.PLAYING_SELECT_REGION_CARD)

        networkService.sendSelectedRegionCardMessage(0)

        assertEquals(ConnectionState.PLAYING_WAITING_FOR_OPPONENT, networkService.connectionState)
    }

    /**
     * Tests that sendSelectedRegionCardMessage works in both valid states.
     */
    @Test
    fun testSendSelectedRegionCardValidStates() {
        // Test from PLAYING_SELECT_REGION_CARD
        networkService.updateConnectionState(ConnectionState.PLAYING_SELECT_REGION_CARD)
        networkService.sendSelectedRegionCardMessage(0)
        assertEquals(ConnectionState.PLAYING_WAITING_FOR_OPPONENT, networkService.connectionState)

        // Test from PLAYING_WAITING_FOR_OPPONENT
        networkService.updateConnectionState(ConnectionState.PLAYING_WAITING_FOR_OPPONENT)
        networkService.sendSelectedRegionCardMessage(1)
        assertEquals(ConnectionState.PLAYING_WAITING_FOR_OPPONENT, networkService.connectionState)
    }

    //companion object {
    //    const val NETWORK_SECRET = "SoPra2526"
    // }

    /**
     * Initialize both connections and start the game, so that the players of both games
     * (represented by [rootServiceHost] and [rootServiceGuest]) are in their turns.
     */
    private fun initConnections() {
        rootServiceHost = RootService()
        rootServiceGuest = RootService()

        rootServiceHost.networkService.hostGame(NetworkServiceTest2.Companion.NETWORK_SECRET,
            "Test Host", null)
        val sessionID = rootServiceHost.networkService.client?.sessionID
        assertNotNull(sessionID)

        rootServiceGuest.networkService.joinGame(NetworkServiceTest2.Companion.NETWORK_SECRET,
            "Test Guest", sessionID)

    }

    /**
     * function to test if hosting a game works
     */
    @Test
    fun hostAndJoinGameWorks() {
        initConnections()

        assertEquals(rootServiceHost.networkService.connectionState, ConnectionState.WAITING_FOR_GUEST)
        assertEquals(rootServiceGuest.networkService.connectionState,
            ConnectionState.WAITING_FOR_HOST_CONFIRMATION)
    }
}