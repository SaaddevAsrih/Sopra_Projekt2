package service

import entity.Color
import entity.Game
import entity.Player
import entity.PlayerType
import entity.RegionCard
import entity.Wonder
import kotlin.test.assertNotNull
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

/**
 * Class to test the [PlayerActionService.chooseRegionFromTable] method in the game.
 */
class ChooseRegionFromTableTest {
    private lateinit var rootServiceGame: RootService

    /**
     * Class to test the [PlayerActionService.chooseRegionFromTable] method in the game.
     */
    class ChooseRegionFromTableTest {
        private lateinit var rootServiceGame: RootService

        private val cardToPlay = RegionCard(
            night = false,
            questScore = 1,
            clue = false,
            color = Color.RED,
            wonder = Wonder.NONE,
            requirementsNight = false,
            requirementsClue = false,
            requirementsQuartet = false,
            requirementsWonder = listOf(Wonder.PLANT, Wonder.ANIMAL),
            requirementsColor = listOf(Color.RED, Color.YELLOW),
            explorationTime = 1,
            prerequisite = listOf()
        )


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

        currentGame.regionChoice.add(cardToPlay)
        currentGame.currentPlayer = 0
        currentGame.playOrder.add(0) // Ensure player is in playOrder for nextPlayer checks
    }

    @Test
    fun testChooseRegionSuccess() {
        val currentGame = checkNotNull(rootServiceGame.currentGame) { "Game must be initialized" }
        val player = currentGame.players[0]

        rootServiceGame.playerActionService.chooseRegionFromTable(0)

        assertEquals(1, player.playerHand.size)
        assertEquals(cardToPlay, player.playerHand[0])
        assertEquals(true, player.chosenRegionCard)
        assertEquals(0, currentGame.regionChoice.size)
    }


    /**
     * Test the case when the game is null.
     */
    @Test
    fun testNullGame() {
        rootServiceGame.currentGame = null
        assertFailsWith<IllegalStateException>("The game should not be null") {
            rootServiceGame.playerActionService.chooseRegionFromTable(0)
        }
    }

    @Test
    fun testChooseRegionInvalidIndex() {
        assertFailsWith<IllegalArgumentException> {
            rootServiceGame.playerActionService.chooseRegionFromTable(10)
        }
    }
}
