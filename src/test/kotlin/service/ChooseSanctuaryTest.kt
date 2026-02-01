package service

import entity.Color
import entity.Game
import entity.Player
import entity.PlayerType
import entity.SanctuaryCard
import entity.Wonder
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertFailsWith
import kotlin.test.assertNotNull
import kotlin.test.assertNull

/**
 * This class tests the functionality of the [PlayerActionService.chooseSanctuary] method.
 *
 * @property rootService The current rootService
 * @property playerActionService The current playerActionService
 * @property currentGame The running game
 * @property currentPlayer The player playing the current turn
 */
class ChooseSanctuaryTest {
    private lateinit var rootService: RootService
    private lateinit var playerActionService: PlayerActionService
    private lateinit var currentGame: Game
    private lateinit var currentPlayer : Player

    private val sanctuaryCard = SanctuaryCard(
        night = false,
        questScore = 5,
        clue = true,
        color = Color.RED,
        wonder = Wonder.NONE,
        requirementsNight = false,
        requirementsClue = false,
        requirementsQuartet = false,
        requirementsWonder = listOf(Wonder.NONE),
        requirementsColor = listOf(Color.YELLOW),
    )


    /**
     * Creates a game with 2 Players in Hotseat Mode and fills the SanctuaryChoice and SanctuaryDrawPile
     */
    @BeforeTest
    fun setup() {
        rootService = RootService()
        playerActionService = rootService.playerActionService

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
        currentPlayer = currentGame.players[currentGame.currentPlayer]

        repeat(5){
            currentGame.sanctuaryDrawPile.add(sanctuaryCard)
        }
        repeat(3){
            currentPlayer.sanctuaryChoice.add(sanctuaryCard)
        }
        currentGame.playOrder = mutableListOf<Int>(0,1)
    }

    /**
     * Test the Game=null call of [PlayerActionService.chooseSanctuary]
     */
    @Test
    fun testNullGame(){
        rootService.currentGame = null
        assertFailsWith<IllegalStateException>("The game should not be null") {
            playerActionService.chooseSanctuary(0)
        }
    }

    /**
     * Tests the invalid index call of [PlayerActionService.chooseSanctuary]
     */
    @Test
    fun testInvalidIndex() {
        assertFailsWith<IllegalArgumentException>("The index is invalid") {
            playerActionService.chooseSanctuary(-1)
        }

        assertFailsWith<IllegalArgumentException>("The index is invalid") {
            playerActionService.chooseSanctuary(3)
        }
    }

    /**
     * Test the valid call of [PlayerActionService.chooseSanctuary]
     */
    @Test
    fun testChooseSanctuary() {
        val sanctuaryPileSize = currentPlayer.sanctuaryPile.size
        val sanctuaryChoiceSize = currentPlayer.sanctuaryChoice.size
        val sanctuaryDrawPileSize = currentGame.sanctuaryDrawPile.size

        playerActionService.chooseSanctuary(1)

        assert(currentPlayer.sanctuaryPile.size == sanctuaryPileSize + 1)
        assert(currentPlayer.sanctuaryChoice.isEmpty())
        assert(currentGame.sanctuaryDrawPile.size == sanctuaryDrawPileSize + sanctuaryChoiceSize - 1)
    }

    /**
     * Tests choosing sanctuary in last round when the player is not last
     */
    @Test
    fun testChooseSanctuaryLastRoundNotLastPlayer() {
        val currentGame = rootService.currentGame
        assertNotNull(currentGame)

        currentGame.roundCounter = 8
        val sanctuaryPileSize = currentPlayer.sanctuaryPile.size
        val sanctuaryChoiceSize = currentPlayer.sanctuaryChoice.size
        val sanctuaryDrawPileSize = currentGame.sanctuaryDrawPile.size

        playerActionService.chooseSanctuary(1)

        assert(currentPlayer.sanctuaryPile.size == sanctuaryPileSize + 1)
        assert(currentPlayer.sanctuaryChoice.isEmpty())
        assert(currentGame.sanctuaryDrawPile.size == sanctuaryDrawPileSize + sanctuaryChoiceSize - 1)
    }

    /**
     * Tests the case when last player plays last round
     */
    @Test
    fun testChooseSanctuaryLastRoundLastPlayer(){
        val currentGame = rootService.currentGame
        assertNotNull(currentGame)

        currentGame.roundCounter = 8
        currentGame.currentPlayer = 1

        currentPlayer = currentGame.players[currentGame.currentPlayer]

        repeat(5){
            currentGame.sanctuaryDrawPile.add(sanctuaryCard)
        }
        repeat(3){
            currentPlayer.sanctuaryChoice.add(sanctuaryCard)
        }

        playerActionService.chooseSanctuary(1)

        assertNull(rootService.currentGame)
    }
}