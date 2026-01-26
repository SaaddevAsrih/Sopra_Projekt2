package service

import entity.Player
import entity.PlayerType
import org.junit.jupiter.api.assertThrows
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals

/**
 * A class to test if starting a game works correctly
 */
class StartGameTest {
    /**
     * This service is initialized in the [setUp] function hence it is a late-initialized property.
     */
    private lateinit var rootService: RootService
    private lateinit var gameService: GameService

    /**
     * Initialize service to set up the test environment.
     */
    @BeforeTest
    fun setUp() {
        rootService = RootService()
        gameService = GameService(rootService)
    }

    /**
     * test if the names and scores are set correctly
     */
    @Test
    fun testNamesAndScoreAndT() {
        val list = listOf(Player("Anna", PlayerType.HOTSEAT),
            Player("Bob", PlayerType.HOTSEAT))
        gameService.startGame(playerList = list, randomOrder = false)
        val game = checkNotNull(rootService.currentGame) { "Game not created" }
        assertEquals("Anna", game.players[0].name)
        assertEquals("Bob", game.players[1].name)
        assertEquals(0, game.players[0].score)
        assertEquals(0, game.players[1].score)
        assertEquals(0, game.players[0].collectionArray.size)
        assertEquals(0, game.players[1].collectionArray.size)    
        assertEquals(PlayerType.HOTSEAT, game.players[0].playerType)
        assertEquals(PlayerType.HOTSEAT, game.players[1].playerType)
    }

    /**
     * test for to many players
     */
    @Test
    fun testToManyPlayers() {
        val list = listOf(Player("Anna", PlayerType.HOTSEAT),
            Player("Bob", PlayerType.HOTSEAT),
            Player("Alice", PlayerType.HOTSEAT),
            Player("B", PlayerType.HOTSEAT),
            Player("C", PlayerType.HARD_BOT),
            Player("D", PlayerType.HOTSEAT),
            Player("E", PlayerType.EASY_BOT))
        assertThrows< IllegalArgumentException> {
            gameService.startGame(playerList = list)
        }
    }

    /**
     * test only one player
     */
    @Test
    fun testNotEnoughPlayers() {
        val list = listOf(Player("Anna", PlayerType.HOTSEAT))
        assertThrows< IllegalArgumentException> {
            gameService.startGame(playerList = list)
        }
    }

    /**
     * test if the attributes are set correctly if they were not mentioned
     */
    @Test
    fun testAttributeDefaults() {
        val list = listOf(Player("Anna", PlayerType.HOTSEAT),
            Player("Bob", PlayerType.HOTSEAT))
        gameService.startGame(playerList = list)
        val game = checkNotNull(rootService.currentGame)

        assertEquals(true, game.hotSeat)
        assertEquals(false, game.advancedMode)
        assertEquals(true, game.randomOrder)
    }

    /**
     * test if Advanced Mode works
     */
    @Test
    fun testAdvancedMode() {
        val list = listOf(Player("Anna", PlayerType.HOTSEAT),
            Player("Bob", PlayerType.HOTSEAT))
        gameService.startGame(playerList = list, advancedMode = true)
        val game = checkNotNull(rootService.currentGame)

        assertEquals(true, game.hotSeat)
        assertEquals(true, game.randomOrder)
        
        assertEquals(5, game.players[0].playerHand.size)
        assertEquals(3, game.regionChoice.size)
    }

    /**
     * test if starting does not work if another game is already started
     */
    @Test
    fun testCurrentGame() {
        val list = listOf(Player("Anna", PlayerType.HOTSEAT),
            Player("Anna", PlayerType.HOTSEAT), Player("Bob", PlayerType.HOTSEAT))
        gameService.startGame(playerList = list)
        checkNotNull(rootService.currentGame)

        assertThrows<IllegalStateException> {
            gameService.startGame(playerList = list)
        }
    }

    /**
     * test if staring a game fails when two persons have the same name
     */
    @Test
    fun testEqualNames() {
        val list = listOf(Player("Anna", PlayerType.HOTSEAT),
            Player("Anna", PlayerType.HOTSEAT), Player("Bob", PlayerType.HOTSEAT))

        assertThrows< IllegalArgumentException> {
            gameService.startGame(playerList = list)
        }
    }
}