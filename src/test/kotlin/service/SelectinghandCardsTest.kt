package service

import entity.Player
import entity.PlayerType
import org.junit.jupiter.api.assertThrows
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals

/**
 * Test class for SelectingHandCards Method
 */
class DiscardStartingHandCardsTest {

    /**
     * initializing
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
     * test if after the method every player only has 3 hand card
     */
    @Test
    fun choosingCards() {
        val list = listOf(Player("Anna", PlayerType.HOTSEAT),
            Player("Bob", PlayerType.HOTSEAT))
        gameService.startGame(playerList = list, advancedMode = true)
        val game = checkNotNull(rootService.currentGame) { "Game not created"}
        val indices = listOf(0,2)

        gameService.discardStartingHandCards(indices)
        assertEquals(3, game.players[0].playerHand.size)
        assertEquals(3, game.players[1].playerHand.size)
    }

    /**
     * test if it does not work without advanced mode
     */
    @Test
    fun choosingCardsWrongMode() {
        val list = listOf(Player("Anna", PlayerType.HOTSEAT),
            Player("Bob", PlayerType.HOTSEAT))
        gameService.startGame(playerList = list, advancedMode = false)
        val indices = listOf(0,2)
        assertThrows<IllegalArgumentException> { gameService.discardStartingHandCards(indices) }

    }

    /**
     * test if it does not work in a random round
     */
    @Test
    fun choosingCardsWrongRound() {
        val list = listOf(Player("Anna", PlayerType.HOTSEAT),
            Player("Bob", PlayerType.HOTSEAT))
        gameService.startGame(playerList = list, advancedMode = false)
        val game = checkNotNull(rootService.currentGame) { "Game not created"}
        game.roundCounter = 2
        val indices = listOf(0,4)
        assertThrows<IllegalArgumentException> { gameService.discardStartingHandCards(indices) }

    }
}