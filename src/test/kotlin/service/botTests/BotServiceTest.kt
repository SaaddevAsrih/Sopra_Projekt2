package service.botTests

import entity.*
import service.*
import kotlin.test.*

/**
 * Tests the [service.bot.BotService] functionality
 *
 * @property rootService The current rootService
 * @property playerActionService The current playerActionService
 * @property currentGame The running game
 * @property currentPlayer The player playing the current turn
 * @property sanctuaryCard a Basic [SanctuaryCard]
 * @property regionCard a basic [RegionCard]
 */
class BotServiceTest {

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
        requirementsColor = listOf(Color.YELLOW)
    )

    private val regionCard = RegionCard(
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
        explorationTime = 5,
        prerequisite = emptyList()
    )

    /**
     * Creates a game with 2 Bots and 1 Player in Hotseat Mode and fills the SanctuaryChoice, regionTable and Handcards
     */
    @BeforeTest
    fun setUp() {
        rootService = RootService()
        playerActionService = rootService.playerActionService

        rootService.currentGame = Game(
            players = listOf(
                Player("Mike", PlayerType.EASY_BOT),
                Player("Olaf", PlayerType.HOTSEAT),
                Player("Hartmut", PlayerType.HARD_BOT)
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
        repeat(3){
            currentPlayer.playerHand.add(regionCard)
        }
        repeat(3){
            currentGame.regionChoice.add(regionCard)
        }
        rootService.gameService.determinePlayerOrder()
    }

    /**
     * Tests the if-cases in makeBotMove()
     */
    @Test
    fun testCorrectMoveSelected(){
        currentPlayer = currentGame.players[0]

        currentPlayer.playedRegionCard = false
        currentPlayer.chosenSanctuary = false
        currentPlayer.chosenRegionCard = false

        currentGame.currentPlayer = 0
        rootService.botService.makeBotMove()
        assert(currentPlayer.playedRegionCard)

        currentGame.currentPlayer = 0
        rootService.botService.makeBotMove()
        assert(currentPlayer.chosenSanctuary)

        currentGame.currentPlayer = 0
        rootService.botService.makeBotMove()
        assert(currentPlayer.chosenRegionCard)
    }

    /**
     * Tests the makeBotMove() on a Player
     *
    @Test
    fun testBotMoveSelectedOnPlayer(){
        currentGame.currentPlayer = 1

        assertFailsWith<IllegalStateException> {
            rootService.botService.makeBotMove()
        }
    }
    **/
}