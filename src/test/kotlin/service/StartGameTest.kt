package service

import entity.Player
import entity.PlayerType
import org.junit.jupiter.api.assertDoesNotThrow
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
        val list = listOf<Player>(Player("Anna", PlayerType.HOTSEAT),
            Player("Bob", PlayerType.HOTSEAT))
        gameService.startGame(playerList = list)
        assertDoesNotThrow("Names must be set.") { rootService }
        assertDoesNotThrow("There must be 2-6 Players.") { rootService }
        assertEquals("Anna", rootService.currentGame?.players[0]?.name)
        assertEquals("Bob", rootService.currentGame?.players[1]?.name)
        assertEquals(0, rootService.currentGame?.players[0]?.score)
        assertEquals(0, rootService.currentGame?.players[1]?.score)
        assertEquals(0, rootService.currentGame?.players[0]?.collectionArray?.size)
        assertEquals(0, rootService.currentGame?.players[1]?.collectionArray?.size)
        assertEquals(PlayerType.HOTSEAT, rootService.currentGame?.players[0]?.playerType)
        assertEquals(PlayerType.HOTSEAT, rootService.currentGame?.players[1]?.playerType)
    }

    /**
     * test for to many players
     */
    @Test
    fun testToManyPlayers() {
        val list = listOf<Player>(Player("Anna", PlayerType.HOTSEAT),
            Player("Bob", PlayerType.HOTSEAT),
            Player("Alice", PlayerType.HOTSEAT),
            Player("B", PlayerType.HOTSEAT),
            Player("C", PlayerType.TOURNAMENT_BOT),
            Player("D", PlayerType.HOTSEAT),
            Player("E", PlayerType.TEST_BOT))
        assertThrows< IllegalArgumentException> {
            gameService.startGame(playerList = list)
        }
    }

    /**
     * test only one player
     */
    @Test
    fun testNotEnoughPlayers() {
        val list = listOf<Player>(Player("Anna", PlayerType.HOTSEAT))
        assertThrows< IllegalArgumentException> {
            gameService.startGame(playerList = list)
        }
    }

    /**
     * test if the attributes are set correctly if they were not mentioned
     */
    @Test
    fun testAttributeDefaults() {
        val list = listOf<Player>(Player("Anna", PlayerType.HOTSEAT),
            Player("Bob", PlayerType.HOTSEAT))
        gameService.startGame(playerList = list)
        assertEquals(true, rootService.currentGame?.hotSeat)
        assertEquals(false, rootService.currentGame?.advancedMode)
        assertEquals(true, rootService.currentGame?.randomOrder)
    }

    /**
     * test if Advanced Mode works
     */
    @Test
    fun testAdvancedMode() {
        val list = listOf<Player>(Player("Anna", PlayerType.HOTSEAT),
            Player("Bob", PlayerType.HOTSEAT))
        gameService.startGame(playerList = list, advancedMode = true)
        assertEquals(true, rootService.currentGame?.hotSeat)
        assertEquals(true, rootService.currentGame?.randomOrder)
        assertEquals(5, rootService.currentGame?.players[0]?.playerHand?.size)
        assertEquals(3, rootService.currentGame?.regionChoice?.size)
    }
}