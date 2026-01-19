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
 * Class to test the [PlayerActionService.playRegionFromHand] method in the game.
 * @property rootServiceGame is the [RootService].
 * @property cardToPlay is the [RegionCard] in [Player.playerHand]
 * @property indexCardToPlay is the index of cardToPlay in [Player.playerHand].
 * @property explorationCardToPlay is the exploration time of the [cardToPlay]
 */
class TestPlayRegionFromHand {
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

    private val indexCardToPlay = 0

    private val explorationCardToPlay = 1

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

        val currentPlayer = currentGame.players[currentGame.currentPlayer]
        currentPlayer.playerHand.add(cardToPlay)
    }

    /**
     * Test the case when the game is null.
     */
    @Test
    fun testNullGame() {
        rootServiceGame.currentGame = null
        rootServiceGame.currentGame = null
        assertFailsWith<IllegalStateException>("The game should not be null") {
            rootServiceGame.playerActionService.playRegionFromHand(indexCardToPlay)
        }
    }

    /**
     * Tests the case when the index of card to play is invalid.
     */
    @Test
    fun testInvalidIndex() {
        assertFailsWith<IllegalArgumentException>("The index is invalid") {
            rootServiceGame.playerActionService.playRegionFromHand(1)
        }

        assertFailsWith<IllegalArgumentException>("The index is invalid") {
            rootServiceGame.playerActionService.playRegionFromHand(-1)
        }

        assertFailsWith<IllegalArgumentException>("The index is invalid") {
            rootServiceGame.playerActionService.playRegionFromHand(6)
        }
    }

    /**
     * Tests the valid case of [PlayerActionService.playRegionFromHand].
     */
    @Test
    fun testPlayRegion() {
        val currentGame = rootServiceGame.currentGame
        assertNotNull(currentGame){"The game should not be null"}
        val currentPlayer = currentGame.players[currentGame.currentPlayer]

        rootServiceGame.playerActionService.playRegionFromHand(indexCardToPlay)

        assert(currentPlayer.playerHand.isEmpty()){"The player hand should be empty"}
        assert(currentPlayer.regionPile.contains(cardToPlay)){"The player hand should contain the card"}
        assert(currentPlayer.playedRegionCard){"The ${currentPlayer.playedRegionCard} should be true"}
        assertEquals(explorationCardToPlay, currentPlayer.playedDiscoveryTime,
            "The exploration ${currentPlayer.playedDiscoveryTime} should be $explorationCardToPlay")
        assertEquals(1,currentGame.currentPlayer)
    }
}