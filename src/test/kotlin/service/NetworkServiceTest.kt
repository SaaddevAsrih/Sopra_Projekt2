package service

import edu.udo.cs.sopra.ntf.*
import entity.*
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import kotlin.test.*

/**
 * Test class for NetworkService.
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
     * Tests that receiving an init message in wrong state fails.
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
     * test if hosting a game works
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

    /**
     * Tests that disconnect works even when client is connected.
     */
    @Test
    fun testDisconnectWithActiveClient() {
        networkService.updateConnectionState(ConnectionState.CONNECTED)

        networkService.disconnect()

        assertEquals(ConnectionState.DISCONNECTED, networkService.connectionState)
        assertNull(networkService.client)
    }
    /**
     * Tests that disconnect can be called multiple times safely.
     */
    @Test
    fun testMultipleDisconnects() {
        networkService.disconnect()
        networkService.disconnect()
        networkService.disconnect()

        assertEquals(ConnectionState.DISCONNECTED, networkService.connectionState)
        assertNull(networkService.client)
    }
    /**
     * Tests sendInitMessage throws when not in WAITING_FOR_GUEST state.
     */
    @Test
    fun testSendInitMessageWrongState() {
        assertThrows<IllegalStateException> {
            networkService.sendInitMessage("Host", listOf("Guest"))
        }
    }
    /**
     * Tests sendInitMessage with empty guest list fails at startGame.
     */
    @Test
    fun testSendInitMessageEmptyGuestList() {
        networkService.updateConnectionState(ConnectionState.WAITING_FOR_GUEST)

        assertThrows<Exception> {
            networkService.sendInitMessage("Host", emptyList())
        }
    }

    /**
     * Tests sendInitMessage with single guest completes without error.
     */
    @Test
    fun testSendInitMessageSingleGuest() {
        networkService.updateConnectionState(ConnectionState.WAITING_FOR_GUEST)

        networkService.sendInitMessage("HostPlayer", listOf("GuestPlayer"))

        assertNotNull(rootService.currentGame)
    }


    /**
     * Tests sendInitMessage with multiple guests completes without error.
     */
    @Test
    fun testSendInitMessageMultipleGuests() {
        networkService.updateConnectionState(ConnectionState.WAITING_FOR_GUEST)

        networkService.sendInitMessage("Host", listOf("Guest1", "Guest2"))

        assertNotNull(rootService.currentGame)
        assertEquals(3, rootService.currentGame?.players?.size) // Host + 2 Guests
    }

    /**
     * Tests sendInitMessage respects hostAdvancedMode setting.
     */
    @Test
    fun testSendInitMessageWithAdvancedMode() {
        networkService.updateConnectionState(ConnectionState.WAITING_FOR_GUEST)
        networkService.hostAdvancedMode = true

        networkService.sendInitMessage("Host", listOf("Guest"))

        assertNotNull(rootService.currentGame)
        assertTrue(rootService.currentGame!!.advancedMode)
        assertEquals(ConnectionState.SELECT_ADVANCED_MODE_CARDS, networkService.connectionState)
    }

    /**
     * Tests sendInitMessage without advanced mode.
     */
    @Test
    fun testSendInitMessageWithoutAdvancedMode() {
        networkService.updateConnectionState(ConnectionState.WAITING_FOR_GUEST)
        networkService.hostAdvancedMode = false

        networkService.sendInitMessage("Host", listOf("Guest"))

        assertNotNull(rootService.currentGame)
        assertFalse(rootService.currentGame!!.advancedMode)

        assertTrue(
            networkService.connectionState == ConnectionState.PLAYING_SELECT_REGION_CARD ||
                    networkService.connectionState == ConnectionState.PLAYING_WAITING_FOR_OPPONENT
        )
    }

    /**
     * Tests sendInitMessage with random order enabled.
     */
    @Test
    fun testSendInitMessageWithRandomOrder() {
        networkService.updateConnectionState(ConnectionState.WAITING_FOR_GUEST)
        networkService.hostRandomOrder = true

        networkService.sendInitMessage("Host", listOf("Guest"))

        assertNotNull(rootService.currentGame)
        assertTrue(rootService.currentGame!!.randomOrder)
    }

    /**
     * Tests sendInitMessage without random order.
     */
    @Test
    fun testSendInitMessageWithoutRandomOrder() {
        networkService.updateConnectionState(ConnectionState.WAITING_FOR_GUEST)
        networkService.hostRandomOrder = false

        networkService.sendInitMessage("Host", listOf("Guest"))

        assertNotNull(rootService.currentGame)
        assertFalse(rootService.currentGame!!.randomOrder)
    }

    /**
     * Tests onInitReceived creates game with correct players.
     */
    @Test
    fun testOnInitReceivedCreatesPlayers() {
        networkService.updateConnectionState(ConnectionState.WAITING_FOR_INIT)

        val message = InitMessage(
            players = listOf(
                "Host" to listOf(0, 1, 2),
                "Guest" to listOf(3, 4, 5)
            ),
            drawStack = listOf(6, 7, 8, 9, 10),
            sanctuaryStack = listOf(68, 69, 70),
            isAdvanced = false
        )

        networkService.onInitReceived(message, "Guest")

        val game = rootService.currentGame
        assertNotNull(game)
        assertEquals(2, game.players.size)

        assertEquals("Host", game.players[0].name)
        assertEquals(PlayerType.ONLINE, game.players[0].playerType)

        assertEquals("Guest", game.players[1].name)
        assertEquals(PlayerType.HOTSEAT, game.players[1].playerType)
    }

    /**
     * Tests onInitReceived sets up game with advanced mode.
     */
    @Test
    fun testOnInitReceivedWithAdvancedMode() {
        networkService.updateConnectionState(ConnectionState.WAITING_FOR_INIT)

        val message = InitMessage(
            players = listOf(
                "Player1" to listOf(0, 1, 2),
                "Player2" to listOf(3, 4, 5)
            ),
            drawStack = listOf(6, 7, 8),
            sanctuaryStack = listOf(68, 69, 70),
            isAdvanced = true  // Advanced mode!
        )

        networkService.onInitReceived(message, "Player2")

        val game = rootService.currentGame
        assertNotNull(game)
        assertTrue(game.advancedMode)
        assertEquals(ConnectionState.SELECT_ADVANCED_MODE_CARDS, networkService.connectionState)
    }

    /**
     * Tests onInitReceived sets up game without advanced mode.
     */
    @Test
    fun testOnInitReceivedWithoutAdvancedMode() {
        networkService.updateConnectionState(ConnectionState.WAITING_FOR_INIT)

        val message = InitMessage(
            players = listOf(
                "Player1" to listOf(0, 1, 2),
                "Player2" to listOf(3, 4, 5)
            ),
            drawStack = listOf(6, 7, 8),
            sanctuaryStack = listOf(68, 69, 70),
            isAdvanced = false  // No advanced mode
        )

        networkService.onInitReceived(message, "Player1")

        val game = rootService.currentGame
        assertNotNull(game)
        assertFalse(game.advancedMode)

        assertTrue(
            networkService.connectionState == ConnectionState.PLAYING_SELECT_REGION_CARD ||
                    networkService.connectionState == ConnectionState.PLAYING_WAITING_FOR_OPPONENT
        )
    }

    /**
     * Tests that [NetworkService.sendSelectedStartingHandMessage] updates state correctly.
     */
    @Test
    fun testSendSelectedStaringHand() {

        rootService.gameService.startGame(playerList = listOf(Player("Anna", PlayerType.HOTSEAT),
            Player("Bob", PlayerType.HOTSEAT)),
            hotSeat = true, advancedMode = true, randomOrder = false)

        networkService.updateConnectionState(ConnectionState.SELECT_ADVANCED_MODE_CARDS)

        networkService.sendSelectedStartingHandMessage(listOf(0,2,3))

        assertEquals(ConnectionState.SELECT_ADVANCED_MODE_CARDS, networkService.connectionState)
    }

    /**
     * Tests that [NetworkService.sendSelectedStartingHandMessage] works only in the valid state.
     */
    @Test
    fun testSendSelectedStaringHandNotValidStates() {
        networkService.updateConnectionState(ConnectionState.PLAYING_SELECT_REGION_CARD)
        assertThrows<IllegalStateException> { networkService.sendSelectedStartingHandMessage(listOf(0,1,2)) }
    }

    /**
     * test for selecting hand cards, but no more 5 cards in hand
     */
    @Test
    fun testAdvancedModeNonOnlinePlayerSelectRegion() {

        rootService.gameService.startGame(playerList = listOf(Player("Anna", PlayerType.HOTSEAT),
            Player("Bob", PlayerType.HOTSEAT)),
            hotSeat = true, advancedMode = true, randomOrder = false)
        val game = rootService.currentGame
        checkNotNull(game)
        networkService.updateConnectionState(ConnectionState.SELECT_ADVANCED_MODE_CARDS)

        game.players[game.currentPlayer].playerHand.clear()
        repeat(3) {
            game.players[game.currentPlayer].playerHand.add(game.regionDrawPile.first())
        }

        val message = SelectedStartingHandMessage(selectedCards = listOf(0, 1, 2))
        networkService.onSelectedStartingHandMessageReceived(message)

        assertEquals(ConnectionState.SELECT_ADVANCED_MODE_CARDS, networkService.connectionState)
    }
    /**
     * Tests that [NetworkService.updateConnectionState] correctly updates the connection state.
     */
    @Test
    fun testRefreshablesUpdates() {

        networkService.updateConnectionState(ConnectionState.CONNECTED)
        assertEquals(ConnectionState.CONNECTED, networkService.connectionState)
    }

    /**
     * Tests the logic for verifying the starting hand selection in a network game context.
     * Ensures that when a starting hand is selected, the state transitions correctly
     * (example: to [ConnectionState.PLAYING_WAITING_FOR_OPPONENT]).
     */
    @Test
    fun testStartingHandLogic() {
        // Setup game with Online player
        val localPlayer = Player("Local", PlayerType.HOTSEAT)
        val onlinePlayer = Player("Online", PlayerType.ONLINE)
        rootService.gameService.startGame(listOf(localPlayer, onlinePlayer),
            hotSeat = false,
            advancedMode = true,
            randomOrder = false
        )
        val game = checkNotNull(rootService.currentGame)

        networkService.updateConnectionState(ConnectionState.SELECT_ADVANCED_MODE_CARDS)

        // Clear hands (simulating they picked cards)
        localPlayer.playerHand.clear()
        onlinePlayer.playerHand.clear()

        game.currentPlayer = 0

        networkService.sendSelectedStartingHandMessage(listOf(1, 2, 3))
        assertEquals(ConnectionState.PLAYING_WAITING_FOR_OPPONENT, networkService.connectionState)
    }

    /**
     * Tests that a valid [PhaseTwoMessage] is received and processed correctly.
     */
    @Test
    fun testPhase2MessageReceived() {
        // Setup game
        val localPlayer = Player("Local", PlayerType.HOTSEAT)
        val onlinePlayer = Player("Online", PlayerType.ONLINE)
        rootService.gameService.startGame(listOf(localPlayer, onlinePlayer),
            hotSeat = false,
            advancedMode = false,
            randomOrder = false
        )
        networkService.updateConnectionState(ConnectionState.PLAYING_WAITING_FOR_OPPONENT)

        val game = checkNotNull(rootService.currentGame)
        game.currentPlayer = 1 // OnlinePlayer turn

        // Give OnlinePlayer a sanctuary choice so it works
        val sanct = networkService.allSanctuaries[0]
        onlinePlayer.sanctuaryChoice.add(sanct)

        // Test receive valid message
        game.regionChoice.add(networkService.allRegions[0])
        val sanctId = networkService.allSanctuaries.indexOf(sanct) + 68
        val msg = PhaseTwoMessage(sanctId, 0)
        networkService.onPhase2MessageReceived(msg)

        // Check if sanctuary was taken
        assertTrue(onlinePlayer.sanctuaryPile.contains(sanct))
    }

    /**
     * Tests that receiving an invalid [PhaseTwoMessage] (example: with an invalid Sanctuary ID)
     * throws an [IllegalArgumentException].
     */
    @Test
    fun testPhase2MessageError() {
        // Setup game
        val localPlayer = Player("Local", PlayerType.HOTSEAT)
        val onlinePlayer = Player("Online", PlayerType.ONLINE)
        rootService.gameService.startGame(listOf(localPlayer, onlinePlayer),
            hotSeat = false,
            advancedMode = false,
            randomOrder = false
        )
        networkService.updateConnectionState(ConnectionState.PLAYING_WAITING_FOR_OPPONENT)

        // Should fail because sanctuary ID 500 is invalid
        assertThrows<IllegalArgumentException> {
            networkService.onPhase2MessageReceived(PhaseTwoMessage(0, 500))
        }
    }
}