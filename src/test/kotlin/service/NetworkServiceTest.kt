package service

import edu.udo.cs.sopra.ntf.*
import entity.*
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import kotlin.test.*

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

        rootService.gameService.startGame(players, hotSeat = false, advancedMode = false, randomOrder = false)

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
     * Tests that [NetworkService.sendSelectedRegionCardMessage] updates state correctly.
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
     * Tests that [NetworkService.sendPhase2Message] does not crash when client is null.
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
     * Tests that a received SelectedRegionCardMessage updates the game state correctly.
     */

    @Test
    fun testOnSelectedRegionCardMessageReceived() {
        val players = listOf(
            Player("Anna", PlayerType.HOTSEAT),
            Player("Bob", PlayerType.ONLINE)
        )
        // Set up game
        rootService.gameService.startGame(players, hotSeat = false, advancedMode = false, randomOrder = false)
        networkService.updateConnectionState(ConnectionState.PLAYING_WAITING_FOR_OPPONENT)

        val game = checkNotNull(rootService.currentGame) { "Game must be started" }

        val bob = game.players[1]

        val bobHandCard = bob.playerHand[0]
        val cardId = networkService.allRegions.indexOf(bobHandCard)

        networkService.onSelectedRegionCardMessageReceived(SelectedRegionCardMessage(cardId))

        // 1. Bob should have played the card
        assertTrue(bob.playedRegionCard, "Bob sent message, so he should have played the card")
        assertEquals(bobHandCard, bob.regionPile.last(), "The card should be in Bob's region pile")
        assertFalse(bob.playerHand.contains(bobHandCard), "The card should no longer be in Bob's hand")

        // 2. Connection State should update
        assertEquals(ConnectionState.PLAYING_SELECT_REGION_CARD, networkService.connectionState)
    }

    /**
     * Tests that [NetworkService.onSelectedStartingHandMessageReceived] updates the opponent's hand.
     */
    @Test
    fun testOnSelectedStartingHandMessageReceived() {
         val players = listOf(
            Player("Anna", PlayerType.HOTSEAT),
            Player("Bob", PlayerType.ONLINE)
        )
        rootService.gameService.startGame(players, hotSeat = false, advancedMode = false, randomOrder = false)
        networkService.updateConnectionState(ConnectionState.PLAYING_WAITING_FOR_OPPONENT)
        
        // Pick 3 arbitrary indices
        val selectedIndices = listOf(0, 1, 2)
        
        networkService.onSelectedStartingHandMessageReceived(SelectedStartingHandMessage(selectedIndices))
        
        val game = checkNotNull(rootService.currentGame) { "Game must be started" }
        val bob = game.players[1]
        

        assertEquals(3, bob.playerHand.size)
        assertEquals(networkService.allRegions[0], bob.playerHand[0])
        assertEquals(networkService.allRegions[1], bob.playerHand[1])
        assertEquals(networkService.allRegions[2], bob.playerHand[2])
    }

    /**
     * Tests that [NetworkService.onPhase2MessageReceived] updates game state.
     */
    @Test
    fun testOnPhase2MessageReceived() {
        val players = listOf(
            Player("Anna", PlayerType.HOTSEAT),
            Player("Bob", PlayerType.ONLINE)
        )
        // Start game (Round 1)
        rootService.gameService.startGame(players, hotSeat = false, advancedMode = false, randomOrder = false)
        networkService.updateConnectionState(ConnectionState.PLAYING_WAITING_FOR_OPPONENT)
        
        val game = checkNotNull(rootService.currentGame) { "Game must be started" }

        val bobIndex = 1
        game.currentPlayer = bobIndex

        // Pick a region from table
        val regionInTable = game.regionChoice[0]
        val regionId = networkService.allRegions.indexOf(regionInTable)

        networkService.onPhase2MessageReceived(PhaseTwoMessage(selectedRegionCard = regionId,
            selectedSanctuaryCard = null))

        val bob = game.players[bobIndex]
        assertTrue(bob.playerHand.contains(regionInTable), "Bob should have the chosen card in hand")
        assertFalse(game.regionChoice.contains(regionInTable), "Table should not have the chosen card")

        // Verify Round Counter increased (since Bob was last in playOrder [0, 1], and he finished turn)
        assertEquals(2, game.roundCounter, "Round should increment after last player finishes turn")
        
        // Check: New round start Anna (0) is current player -> SELECT_REGION_CARD
        assertEquals(ConnectionState.PLAYING_SELECT_REGION_CARD, networkService.connectionState)
    }

}