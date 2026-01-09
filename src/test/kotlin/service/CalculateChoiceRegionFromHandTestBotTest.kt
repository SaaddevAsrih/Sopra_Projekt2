package service

import entity.Color
import entity.Game
import entity.Player
import entity.PlayerType
import entity.RegionCard
import entity.Wonder
import kotlin.test.assertFailsWith
import kotlin.test.assertNotNull
import kotlin.test.BeforeTest
import kotlin.test.Test

/**
 * The class that tests the implementation of [service.TestBotService.calculateChoiceRegionFromHand].
 * @property rootServiceGame is the [RootService].
 * @property cardForTestBot is the only card in the hand of the test bot.
 * @property cardForPlayer is the only card in the hand of the player.
 * @property cardForTestBot is the only card in the hand of the tournament bot.
 */
class CalculateChoiceRegionFromHandTestBotTest {
    private lateinit var rootServiceGame: RootService
    private val cardForTestBot = RegionCard(
        false,
        1,
        false,
        Color.RED,
        Wonder.NONE,
        false,
        false,
        false,
        listOf(Wonder.PLANT, Wonder.ANIMAL),
        listOf(Color.RED, Color.YELLOW),
        1,
        listOf()
    )

    private val cardForPlayer= RegionCard(
        false,
        1,
        false,
        Color.RED,
        Wonder.NONE,
        false,
        false,
        false,
        listOf(Wonder.PLANT, Wonder.MINERAL),
        listOf(Color.RED, Color.YELLOW),
        1,
        listOf()
    )

    private val cardForTournamentBot = RegionCard(
        false,
        1,
        false,
        Color.RED,
        Wonder.NONE,
        false,
        false,
        false,
        listOf(Wonder.PLANT, Wonder.ANIMAL),
        listOf(Color.GREEN, Color.YELLOW),
        1,
        listOf()
    )
    /**
     * Sets up the test by creating a game with 3 players: a test bot, a normal player and a tournament bot.
     */
    @BeforeTest
    fun setUp() {
        rootServiceGame = RootService()
        val differentName1 = "Yurii"
        val differentName2 = "Sasha"
        val differentName3 = "Pavlo"

        val testBot = Player(differentName1, PlayerType.TEST_BOT)
        val player = Player(differentName2, PlayerType.HOTSEAT)
        val tournamentBot = Player(differentName3, PlayerType.TOURNAMENT_BOT)


        val playerList = listOf(testBot, player, tournamentBot)
        val hotSeat = true
        val advancedMode = false
        val randomOrder = false

        rootServiceGame.currentGame= Game(playerList, hotSeat, advancedMode, randomOrder)
        val currentGame = rootServiceGame.currentGame
        assertNotNull(currentGame, "Game should not be null")
        currentGame.playOrder = mutableListOf(0, 1, 2)

        currentGame.players[0].playerHand.add(cardForTestBot)
        currentGame.players[1].playerHand.add(cardForPlayer)
        currentGame.players[2].playerHand.add(cardForTournamentBot)
    }

    /**
     * Tests the case when the [RootService.currentGame] is null.
     *
    @Test
    fun testGameIsNull(){
        rootServiceGame.currentGame = null
        assertFailsWith<IllegalStateException>("The game should not be null") {
            rootServiceGame.botService.testBotService.
        }
    }
    */

}