package service

import entity.*
import kotlin.test.*


/**
 * Class to test the [PlayerActionService.chooseRegionFromTable] method in the game.
 *
 * @property rootServiceGame The root service instance used for testing.
 * @property cardToPlay A sample region card used in tests.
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
        currentGame.playOrder.addAll(listOf(0, 1)) // Ensure players are in playOrder for nextPlayer checks
    }

    /**
     * Tests the successful selection of a region card from the table.
     *
     * This test verifies that:
     * - The selected card is added to the player's hand.
     * - The [Player.chosenRegionCard] flag is set to true.
     * - The selected card is removed from the [Game.regionChoice].
     */
    @Test
    fun testChooseRegionSuccess() {
        val currentGame = checkNotNull(rootServiceGame.currentGame) { "Game must be initialized" }
        val player = currentGame.players[0]

        rootServiceGame.playerActionService.chooseRegionFromTable(0)

        assertEquals(1, player.playerHand.size)
        assertEquals(cardToPlay, player.playerHand[0])
        assertEquals(true, player.chosenRegionCard)
        assertEquals(0, currentGame.regionChoice.size)
        assertEquals(1, currentGame.currentPlayer, "Current player should switch to next player (index 1)")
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

    /**
     * Tests that choosing a region with an invalid index throws an exception.
     */
    @Test
    fun testChooseRegionInvalidIndex() {
        assertFailsWith<IllegalArgumentException> {
            rootServiceGame.playerActionService.chooseRegionFromTable(10)
        }
    }
}
