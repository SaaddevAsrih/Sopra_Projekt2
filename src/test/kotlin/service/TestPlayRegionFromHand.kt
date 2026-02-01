package service

import entity.Color
import entity.Game
import entity.Player
import entity.PlayerType
import entity.RegionCard
import entity.Wonder
import org.junit.jupiter.api.Assertions.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

/**
 * Class to test the [PlayerActionService.playRegionFromHand] method in the game.
 * @property rootServiceGame is the [RootService].
 * @property cardToPlay1 is the [RegionCard] in [Player.playerHand]
 * @property indexCardToPlay is the index of cardToPlay in [Player.playerHand].
 * @property explorationCardToPlay1 is the exploration time of the [cardToPlay1]
 */
class TestPlayRegionFromHand {
    private lateinit var rootServiceGame: RootService

    private val cardToPlay1 = RegionCard(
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

    private val cardToPlay2 = RegionCard(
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
        explorationTime = 2,
        prerequisite = listOf()
    )

    private val indexCardToPlay = 0

    private val explorationCardToPlay1 = 1
    private val explorationCardToPlay2 = 2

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
        currentPlayer.playerHand.add(cardToPlay1)
        currentGame.players[1].playerHand.add(cardToPlay2)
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
        assert(currentPlayer.regionPile.contains(cardToPlay1)){"The player hand should contain the card"}
        assert(currentPlayer.playedRegionCard){"The ${currentPlayer.playedRegionCard} should be true"}
        assertEquals(explorationCardToPlay1, currentPlayer.playedDiscoveryTime,
            "The exploration ${currentPlayer.playedDiscoveryTime} should be $explorationCardToPlay1")
        assertEquals(1,currentGame.currentPlayer)
    }

    /**
     * Tests the case when all players played
     */
    @Test
    fun testAllPlayersPlayed(){
        val currentGame = rootServiceGame.currentGame
        assertNotNull(currentGame){"The game should not be null"}
        var currentPlayer = currentGame.players[currentGame.currentPlayer]

        val player1 = currentGame.players[0]
        val player2 = currentGame.players[1]

        // first player plays a card
        rootServiceGame.playerActionService.playRegionFromHand(indexCardToPlay)
        assert(currentPlayer.playerHand.isEmpty()){"The 1st player hand should be empty"}
        assert(currentPlayer.regionPile.contains(cardToPlay1)){"The 1st player hand should contain the card"}
        assert(currentPlayer.playedRegionCard){"The ${currentPlayer.playedRegionCard} should be true"}
        assertEquals(explorationCardToPlay1, currentPlayer.playedDiscoveryTime,
            "The exploration ${currentPlayer.playedDiscoveryTime} should be $explorationCardToPlay1")
        assertEquals(1,currentGame.currentPlayer)

        // second player plays a card
        currentPlayer = currentGame.players[currentGame.currentPlayer]
        rootServiceGame.playerActionService.playRegionFromHand(indexCardToPlay)
        assert(currentPlayer.playerHand.isEmpty()){"The 2nd player hand should be empty"}
        assert(currentPlayer.regionPile.contains(cardToPlay2)){"The 2nd player hand should contain the card"}
        assert(currentPlayer.playedRegionCard){"The ${currentPlayer.playedRegionCard} should be true"}
        assertEquals(explorationCardToPlay2, currentPlayer.playedDiscoveryTime,
            "The exploration ${currentPlayer.playedDiscoveryTime} should be $explorationCardToPlay1")



        assertEquals(currentGame.players[currentGame.currentPlayer],player1,
            "The player order is wrong" )

        assertEquals(currentGame.players[1],player2,
            "The player order is wrong" )


        assert(currentGame.players[0].chosenSanctuary)
        {"The ${player1.name}'s chosenSanctuary should be true"}

        assertFalse(currentGame.players[1].chosenSanctuary)
        {"The ${player2.name}'s chosenSanctuary should be true"}

    }

}