package service

import entity.Game
import entity.Player
import entity.PlayerType
import kotlin.test.assertNotNull
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNotEquals
import kotlin.test.assertNull

/**
 * Class to test the nextPlayer method in the game.
 * @property rootServiceGame is the [RootService].
 */
class NextPlayerTest {

    private lateinit var rootServiceGame: RootService

    /**
     * Sets up the test by creating a game with 2 hot seat players.
     */
    @BeforeTest
    fun setUp() {
        rootServiceGame = RootService()
        val differentName1 = "Yurii"
        val differentName2 = "Sasha"

        val player1 = Player(differentName1, PlayerType.HOTSEAT)
        val player2 = Player(differentName2, PlayerType.HOTSEAT)

        val playerList = listOf(player1, player2)
        val hotSeat = true
        val advancedMode = false
        val randomOrder = false

        rootServiceGame.currentGame= Game(playerList, hotSeat, advancedMode, randomOrder)
        val currentGame = rootServiceGame.currentGame
        assertNotNull(currentGame, "Game should not be null")

        currentGame.playOrder = mutableListOf(0, 1)
    }


    /**
     * Tests the case when the [Game.currentPlayer] is not in [Game.playOrder].
     */
    @Test
    fun testInvalidCurrentPlayer() {
        val currentGame = rootServiceGame.currentGame
        assertNotNull(currentGame, "Game should not be null")

        currentGame.currentPlayer = 3
        assertFailsWith<IllegalStateException>("The currentPlayer should be in playOrder") {
            rootServiceGame.gameService.nextPlayer()
        }
    }

    /**
     * Tests the valid case of the nextPlayer() when the net player is 1 (No wrapping around)
     */
    @Test
    fun testNextPlayerNoWrap(){
        val currentGame = rootServiceGame.currentGame
        assertNotNull(currentGame, "Game should not be null")
        currentGame.currentPlayer = 0

        val expectedNextPlayer = 1

        rootServiceGame.gameService.nextPlayer()

        assertEquals(expectedNextPlayer, currentGame.currentPlayer,
            "The current player should be $expectedNextPlayer")
    }

    /**
     * Tests the valid case of the nextPlayer() when the net player is 0 (With wrapping around)
     */
    @Test
    fun testNextPlayerWithWrap(){
        val currentGame = rootServiceGame.currentGame
        assertNotNull(currentGame, "Game should not be null")
        currentGame.currentPlayer = 1

        val expectedNextPlayer = 0

        rootServiceGame.gameService.nextPlayer()

        assertEquals(expectedNextPlayer, currentGame.currentPlayer,
            "The current player should be $expectedNextPlayer")
    }

    /**
     * Tests for non-existent game
     */
    @Test
    fun noGameTest(){
        rootServiceGame.currentGame = null

        rootServiceGame.gameService.nextPlayer()

        assertNull(rootServiceGame.currentGame)
    }

    /**
     * Tests the allPlayed == true case
     */
    @Test
    fun allPlayedTest(){
        val currentGame = rootServiceGame.currentGame
        assertNotNull(currentGame, "Game should not be null")
        currentGame.players[0].playedRegionCard = true
        currentGame.players[1].playedRegionCard = true
        val currentPlayer = currentGame.currentPlayer

        rootServiceGame.gameService.nextPlayer()

        assertNotEquals(currentPlayer, currentGame.currentPlayer)
    }

}