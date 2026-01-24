package service

import edu.udo.cs.sopra.ntf.InitMessage
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.BeforeTest

/**
 * Test class for NetworkService.
 *
 */
class NetworkServiceTest {

    private lateinit var rootService: RootService
    private lateinit var networkService: NetworkService

    /**
     * Sets up the test environment before each test.
     * Initializes RootService and NetworkService instances.
     */
    @BeforeTest
    fun setup() {
        rootService = RootService()
        networkService = NetworkService(rootService)
    }

    /**
     * Tests that the initial connection state is DISCONNECTED.
     */
    @Test
    fun testInitialState() {
        assertEquals(ConnectionState.DISCONNECTED, networkService.connectionState)
        assertNull(networkService.client)
    }

    /**
     * Tests that disconnect sets client to null and updates state.
     */
    @Test
    fun testDisconnectClearsClient() {
        networkService.disconnect()

        assertEquals(ConnectionState.DISCONNECTED, networkService.connectionState)
        assertNull(networkService.client)
    }

    /**
     * Tests that sendInitMessage throws exception when not in correct state.
     */
    @Test
    fun testSendInitMessageWrongState() {
        assertThrows<IllegalStateException> {
            networkService.sendInitMessage("Host", listOf("Guest"))
        }
    }

    /**
     * Tests that onInitReceived throws exception when not waiting for init.
     */
    @Test
    fun testOnInitReceivedWrongState() {
        val message = InitMessage(
            players = listOf("Player1" to listOf(0, 1, 2)),
            drawStack = listOf(3, 4, 5),
            sanctuaryStack = listOf(0, 1, 2),
            isAdvanced = false
        )

        assertThrows<IllegalStateException> {
            networkService.onInitReceived(message, "Player1", "Player2")
        }
    }

    /**
     * Tests that sendSelectedRegionCardMessage throws exception when not in correct state.
     */
    @Test
    fun testSendSelectedRegionCardMessageWrongState() {
        assertThrows<IllegalStateException> {
            networkService.sendSelectedRegionCardMessage(0)
        }
    }

    /**
     * Tests that sendPhase2Message throws exception when not in correct state.
     */
    @Test
    fun testSendPhase2MessageWrongState() {
        assertThrows<IllegalStateException> {
            networkService.sendPhase2Message(0, 0)
        }
    }
    /**
     * Tests that SERVER_ADDRESS constant is correctly set.
     */
    @Test
    fun testServerAddressConstant() {
        assertEquals("sopra.cs.tu-dortmund.de:80/bgw-net/connect", NetworkService.SERVER_ADDRESS)
    }

    /**
     * Tests that GAME_ID constant is correctly set.
     */
    @Test
    fun testGameIdConstant() {
        assertEquals("FarAway", NetworkService.GAME_ID)
    }
}