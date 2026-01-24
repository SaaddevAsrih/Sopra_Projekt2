package service

import edu.udo.cs.sopra.ntf.InitMessage
import edu.udo.cs.sopra.ntf.PhaseTwoMessage
import edu.udo.cs.sopra.ntf.SelectedRegionCardMessage
import edu.udo.cs.sopra.ntf.SelectedStartingHandMessage
import entity.*
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertFalse
import kotlin.test.BeforeTest
import kotlin.test.assertFailsWith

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
        assertFalse(networkService.hostRandomOrder)
        assertEquals("sopra.cs.tu-dortmund.de:80/bgw-net/connect", NetworkService.SERVER_ADDRESS)
        assertEquals("FarAway", NetworkService.GAME_ID)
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
        assertFailsWith<IllegalStateException> {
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
     * Tests that receiving a init message in wrong state fails.
     */
    @Test
    fun testOnInitReceivedWrongState() {
        val initMessage = InitMessage(
            players = listOf("Player1" to listOf(0, 1, 2)),
            drawStack = listOf(3, 4, 5),
            sanctuaryStack = listOf(0, 1, 2),
            isAdvanced = false
        )

        assertThrows<IllegalStateException> {
            networkService.onInitReceived(initMessage, "Player1")
        }
    }

    /**
     * Tests that receiving a phase 2 message in wrong state fails.
     */
    @Test
    fun testOnPhase2ReceivedWrongState() {
        val message = PhaseTwoMessage(null, 0)

        assertThrows<IllegalStateException> {
            networkService.onPhase2MessageReceived(message)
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
     * test if the ConnectionState updates in a game correctly
     */
    @Test
    fun testSendSelectedRegionUpdatesStateWithGame() {
        val players = listOf(
            Player("Anna", PlayerType.HOTSEAT),
            Player("Bob", PlayerType.ONLINE)
        )

        rootService.gameService.startGame(players, false, false, false)

        networkService.updateConnectionState(ConnectionState.PLAYING_SELECT_REGION_CARD)
        networkService.sendSelectedRegionCardMessage(0)

        assertEquals(ConnectionState.PLAYING_WAITING_FOR_OPPONENT, networkService.connectionState)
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

    /**
     * test, if sending a Phase 2 message works without a client
     */
    @Test
    fun testSendPhase2MessageNoClient() {
        val players = listOf(
            Player("Anna", PlayerType.HOTSEAT),
            Player("Bob", PlayerType.ONLINE)
        )

        rootService.gameService.startGame(players, hotSeat = false, advancedMode = false, randomOrder = false)

        networkService.updateConnectionState(ConnectionState.PLAYING_PHASE_TWO)

        // sollte nicht crashen
        networkService.sendPhase2Message(0, null)
    }
}