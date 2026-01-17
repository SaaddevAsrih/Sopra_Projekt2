package service

import entity.*
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.BeforeTest
/**
 * Test class for endGame method.
 */
class EndGameTest {

    private lateinit var rootService: RootService
    private lateinit var gameService: GameService
    /**
     * Sets up the test environment before each test.
     * Initializes RootService and GameService instances.
     */
    @BeforeTest
    fun setup() {
        rootService = RootService()
        gameService = rootService.gameService
    }
    /**
     * Tests that endGame throws an exception when no game is running.
     */
    @Test
    fun `endGame throws exception when no game is running`() {
        assertThrows<IllegalStateException> {
            gameService.endGame()
        }
    }
    /**
     * Tests that endGame throws an exception when not in round 8.
     */
    @Test
    fun `endGame throws exception when not in round 8`() {
        val player = Player("TestPlayer", PlayerType.HOTSEAT)
        player.chosenSanctuary = true

        val game = Game(
            players = listOf(player),
            hotSeat = true,
            advancedMode = false,
            randomOrder = false
        )
        game.roundCounter = 7

        rootService.currentGame = game

        assertThrows<IllegalArgumentException> {
            gameService.endGame()
        }
    }
    /**
     * Tests that endGame throws an exception when a player has not chosen a sanctuary.
     */
    @Test
    fun `endGame throws exception when player has not chosen sanctuary`() {
        val player = Player("TestPlayer", PlayerType.HOTSEAT)
        player.chosenSanctuary = false

        val game = Game(
            players = listOf(player),
            hotSeat = true,
            advancedMode = false,
            randomOrder = false
        )
        game.roundCounter = 8

        rootService.currentGame = game

        assertThrows<IllegalArgumentException> {
            gameService.endGame()
        }
    }
    /**
     * Tests that endGame sets currentGame to null after ending.
     */
    @Test
    fun `endGame sets currentGame to null`() {
        val player = Player("TestPlayer", PlayerType.HOTSEAT)
        player.chosenSanctuary = true

        val game = Game(
            players = listOf(player),
            hotSeat = true,
            advancedMode = false,
            randomOrder = false
        )
        game.roundCounter = 8

        rootService.currentGame = game

        gameService.endGame()

        assertNull(rootService.currentGame)
    }
    /**
     * Tests that endGame calculates points before ending.
     */
    @Test
    fun `endGame calculates points before ending`() {
        val player = Player("TestPlayer", PlayerType.HOTSEAT)
        player.chosenSanctuary = true

        val region = RegionCard(
            night = false, questScore = 5, clue = false,
            color = Color.BLUE, wonder = Wonder.MINERAL,
            requirementsNight = false, requirementsClue = false,
            requirementsQuartet = false,
            requirementsWonder = emptyList(), requirementsColor = emptyList(),
            explorationTime = 10, prerequisite = emptyList()
        )
        player.regionPile.add(region)

        val game = Game(
            players = listOf(player),
            hotSeat = true,
            advancedMode = false,
            randomOrder = false
        )
        game.roundCounter = 8

        rootService.currentGame = game

        gameService.endGame()

        assertEquals(5, player.score)
    }
    /**
     * Tests that endGame works correctly with multiple players.
     */
    @Test
    fun `endGame works with multiple players`() {
        val player1 = Player("Player1", PlayerType.HOTSEAT)
        val player2 = Player("Player2", PlayerType.HOTSEAT)

        player1.chosenSanctuary = true
        player2.chosenSanctuary = true

        val region1 = RegionCard(
            night = false, questScore = 10, clue = false,
            color = Color.BLUE, wonder = Wonder.NONE,
            requirementsNight = false, requirementsClue = false,
            requirementsQuartet = false,
            requirementsWonder = emptyList(), requirementsColor = emptyList(),
            explorationTime = 10, prerequisite = emptyList()
        )

        val region2 = RegionCard(
            night = false, questScore = 15, clue = false,
            color = Color.RED, wonder = Wonder.NONE,
            requirementsNight = false, requirementsClue = false,
            requirementsQuartet = false,
            requirementsWonder = emptyList(), requirementsColor = emptyList(),
            explorationTime = 20, prerequisite = emptyList()
        )

        player1.regionPile.add(region1)
        player2.regionPile.add(region2)

        val game = Game(
            players = listOf(player1, player2),
            hotSeat = true,
            advancedMode = false,
            randomOrder = false
        )
        game.roundCounter = 8

        rootService.currentGame = game

        gameService.endGame()

        assertEquals(10, player1.score)
        assertEquals(15, player2.score)
        assertNull(rootService.currentGame)
    }
}