package service

import entity.Game
import entity.Player
import entity.PlayerType
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

/**
* This class tests the functionality of the [GameService.determinePlayerOrder] method.
 *
 * @property rootService The current rootService
 * @property gameService The current GameService
 * @property currentGame The running game
 * @property players The current players
 * @property playerOrder The calculated List<Int> for the player turns
*/
class DeterminePlayerOrderTest {
    private lateinit var rootService: RootService
    private lateinit var gameService: GameService
    private lateinit var currentGame: Game
    private lateinit var players : List<Player>
    private lateinit var playerOrder : MutableList<Int>

    /**
     * Creates a game with 2 Players in HotSeat Mode and sets their playedDiscoveryTime
     */
    @BeforeTest
    fun setup() {
        rootService = RootService()
        gameService = rootService.gameService

        rootService.currentGame = Game(
            players = listOf(
                Player("Mike", PlayerType.HOTSEAT),
                Player("Olaf", PlayerType.HOTSEAT),
            ),
            hotSeat = true,
            advancedMode = false,
            randomOrder = false
        )
        currentGame = checkNotNull(rootService.currentGame) {
            "Game must not be null"
        }
        players = currentGame.players
        currentGame.players[0].playedDiscoveryTime = 5
        currentGame.players[1].playedDiscoveryTime = 10
        playerOrder = currentGame.playOrder
    }

    /**
     * Test the Game=null call of [GameService.determinePlayerOrder]
     */
    @Test
    fun testNullGame(){
        rootService.currentGame = null
        assertFailsWith<IllegalStateException>("The game should not be null") {
            gameService.determinePlayerOrder()
        }
    }

    /**
     * Tests the call of the [GameService.determinePlayerOrder] method on the first round with random start
     */
    @Test
    fun determinePlayerOrderRandomStart() {
        assert(playerOrder.isEmpty())
        gameService.determinePlayerOrder()
        assert(playerOrder.size == players.size)
    }

    /**
     * Tests the call of the [GameService.determinePlayerOrder] method on the first round and not random start
     */
    @Test
    fun determinePlayerOrderStart() {
        assert(playerOrder.isEmpty())
        gameService.determinePlayerOrder()
        assert(playerOrder.size == players.size)
        assert(players[0] == players[playerOrder[0]])
        assert(players[1] == players[playerOrder[1]])
    }

    /**
     * Tests the call of the [GameService.determinePlayerOrder] method on a round > 1
     */
    @Test
    fun determinePlayerOrderNotStartingRound() {
        currentGame.roundCounter = 5
        players[0].playedRegionCard = true
        players[1].playedRegionCard = true
        gameService.determinePlayerOrder()
        assertEquals(players[1],players[playerOrder[0]])
        assertEquals(players[0], players[playerOrder[1]])
    }
}