package service

import edu.udo.cs.sopra.ntf.InitMessage
import edu.udo.cs.sopra.ntf.PhaseTwoMessage
import entity.*
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.BeforeTest
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse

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
        assertFalse(networkService.hostAdvancedMode)
        assertFalse(networkService.hostRandomOrder)
        assertEquals("sopra.cs.tu-dortmund.de:80/bgw-net/connect", NetworkService.SERVER_ADDRESS)
        assertEquals("FarAway", NetworkService.GAME_ID)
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
    fun testSendMessagesWrongState() {
        assertFailsWith<IllegalStateException> {
            networkService.sendInitMessage("Host", listOf("Guest"))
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
     * Tests that sendPhase2Message throws exception when not in correct state.
     */
    @Test
    fun testSendPhase2MessageWrongState() {
        assertThrows<IllegalStateException> {
            networkService.sendPhase2Message(0, 0)
        }
    }
    /**
     * test if the ConnectionState updates in a game correctly
     */
    @Test
    fun testSendSelectedRegionUpdatesStateWithGame() {
        val players = listOf(
            Player("Anna", PlayerType.ONLINE),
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
    fun testServerAddressConstant() {
        assertEquals("sopra.cs.tu-dortmund.de:80/bgw-net/connect", NetworkService.SERVER_ADDRESS)
    }

    /**
     * Tests that GAME_ID constant is correctly set.
     */
    @Test
    fun testSendSelectedRegionCardStateTransition() {
        networkService.updateConnectionState(ConnectionState.PLAYING_SELECT_REGION_CARD)

        networkService.sendSelectedRegionCardMessage(0)

        assertEquals(ConnectionState.PLAYING_SELECT_REGION_CARD, networkService.connectionState)
    }

    /**
     * Tests that sendSelectedRegionCardMessage works in both valid states.
     */
    @Test
    fun testSendSelectedRegionCardValidStates() {
        // Test from PLAYING_SELECT_REGION_CARD
        networkService.updateConnectionState(ConnectionState.PLAYING_SELECT_REGION_CARD)
        networkService.sendSelectedRegionCardMessage(0)
        assertEquals(ConnectionState.PLAYING_SELECT_REGION_CARD, networkService.connectionState)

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

    /**
     * test, if receiving an [InitMessage] works
     */
    @Test
    fun testOnInitReceived() {
        networkService.connectionState = ConnectionState.WAITING_FOR_INIT

        val message = InitMessage(players = listOf("Anna" to listOf(0, 1, 2), "Bob" to listOf(3, 4, 5)),
            drawStack = listOf(6, 7, 8), sanctuaryStack = listOf(68, 69), isAdvanced = false)

        networkService.onInitReceived(message = message, playerName = "Anna")

        val game = rootService.currentGame
        requireNotNull(game)

        // Player attributes
        assertEquals(2, game.players.size)
        assertEquals("Anna", game.players[0].name)
        assertEquals(PlayerType.HOTSEAT, game.players[0].playerType)
        assertEquals("Bob", game.players[1].name)
        assertEquals(PlayerType.ONLINE, game.players[1].playerType)

        // hand cards
        assertEquals(3, game.players[0].playerHand.size)
        assertEquals(3, game.players[1].playerHand.size)

        // Draw piles
        assertEquals(3, game.regionDrawPile.size)
        assertEquals(2, game.sanctuaryDrawPile.size)

        // ConnectionState
        assertTrue(networkService.connectionState == ConnectionState.PLAYING_SELECT_REGION_CARD ||
                    networkService.connectionState == ConnectionState.PLAYING_WAITING_FOR_OPPONENT)
    }

    /**
     * test if onInitReceived fails in the wrong [ConnectionState]
     */
    @Test
    fun testOnInitReceivedFail() {
        networkService.connectionState = ConnectionState.CONNECTED

        val message = InitMessage(players = listOf("Anna" to listOf(0, 1, 2), "Bob" to listOf(3, 4, 5)),
            drawStack = listOf(6, 7, 8), sanctuaryStack = listOf(68, 69), isAdvanced = false)

        assertThrows<IllegalStateException> {
            networkService.onInitReceived(message, "Anna")
        }

    /**
     * test if hosting a game does not work without a connection
     */
    @Test
    fun testHostGameFail() {
        networkService.connectionState = ConnectionState.DISCONNECTED
        // korrekte Durchführung könnte nur mit einer echter Connection getestet werden
        assertThrows<IllegalStateException> {
            networkService.hostGame(secret = "secret", name = "Anna", sessionID = null)
        }
    }

    /**
     * test if joining a game does not work without a connection
     */
    @Test
    fun testJoinGameFail() {
        networkService.connectionState = ConnectionState.DISCONNECTED
        // korrekte Durchführung könnte nur mit einer echter Connection getestet werden
        assertThrows<IllegalStateException> {
            networkService.joinGame(secret = "secret", name = "Bob", sessionID = "SESSION123")
        }
    }

    /**
     * test, if receiving an [InitMessage] works
     */
    @Test
    fun testOnInitReceived() {
        networkService.connectionState = ConnectionState.WAITING_FOR_INIT

        val message = InitMessage(players = listOf("Anna" to listOf(0, 1, 2), "Bob" to listOf(3, 4, 5)),
            drawStack = listOf(6, 7, 8), sanctuaryStack = listOf(68, 69), isAdvanced = false)

        networkService.onInitReceived(message = message, playerName = "Anna")

        val game = rootService.currentGame
        requireNotNull(game)

        // Player attributes
        assertEquals(2, game.players.size)
        assertEquals("Anna", game.players[0].name)
        assertEquals(PlayerType.HOTSEAT, game.players[0].playerType)
        assertEquals("Bob", game.players[1].name)
        assertEquals(PlayerType.ONLINE, game.players[1].playerType)

        // hand cards
        assertEquals(3, game.players[0].playerHand.size)
        assertEquals(3, game.players[1].playerHand.size)

        // Draw piles
        assertEquals(3, game.regionDrawPile.size)
        assertEquals(2, game.sanctuaryDrawPile.size)

        // ConnectionState
        assertTrue(networkService.connectionState == ConnectionState.PLAYING_SELECT_REGION_CARD ||
                networkService.connectionState == ConnectionState.PLAYING_WAITING_FOR_OPPONENT)
    }

    /**
     * test if onInitReceived fails in the wrong [ConnectionState]
     */
    @Test
    fun testOnInitReceivedFail() {
        networkService.connectionState = ConnectionState.CONNECTED

        val message = InitMessage(
            players = listOf("Anna" to listOf(0, 1, 2), "Bob" to listOf(3, 4, 5)),
            drawStack = listOf(6, 7, 8), sanctuaryStack = listOf(68, 69), isAdvanced = false
        )

        assertThrows<IllegalStateException> {
            networkService.onInitReceived(message, "Anna")
        }
    }
}