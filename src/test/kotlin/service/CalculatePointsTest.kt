package service

import entity.Color
import entity.Game
import entity.Player
import entity.PlayerType
import entity.RegionCard
import entity.SanctuaryCard
import entity.Wonder
import org.junit.jupiter.api.assertThrows
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
/**
 * Test class for calculatePoints method.
 */
class CalculatePointsTest {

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
     * Tests that calculatePoints throws an exception when no game is running.
     */
        @Test
        fun `calculatePoints should throw exception when no game is running`() {
            assertThrows<IllegalStateException> {
                gameService.calculatePoints()
            }
        }
    /**
     * Tests that calculatePoints correctly calculates score for a simple region
     * without any requirements
     */
        @Test
        fun `calculatePoints should calculate score for simple region without requirements`() {
            val player = Player("TestPlayer", PlayerType.HOTSEAT)

            val region = RegionCard(
                night = false,
                questScore = 5,
                clue = false,
                color = Color.BLUE,
                wonder = Wonder.MINERAL,
                requirementsNight = false,
                requirementsClue = false,
                requirementsQuartet = false,
                requirementsWonder = emptyList(),
                requirementsColor = emptyList(),
                explorationTime = 10,
                prerequisite = emptyList()
            )

            player.regionPile.add(region)

            val game = Game(
                players = listOf(player),
                hotSeat = true,
                advancedMode = false,
                randomOrder = false
            )
            game.roundCounter = 8
            player.chosenSanctuary = true

            rootService.currentGame = game

            gameService.calculatePoints()

            assertEquals(5, player.score, "Player should have 5 points")
        }
    /**
     * Tests that calculatePoints gives no points when requirements are not met.
     */
        @Test
        fun `calculatePoints should not give points when requirements are not met`() {
            val player = Player("TestPlayer", PlayerType.HOTSEAT)

            // Region benötigt 1 Animal
            val region = RegionCard(
                night = false,
                questScore = 10,
                clue = false,
                color = Color.BLUE,
                wonder = Wonder.MINERAL,
                requirementsNight = false,
                requirementsClue = false,
                requirementsQuartet = false,
                requirementsWonder = listOf(Wonder.ANIMAL),
                requirementsColor = emptyList(),
                explorationTime = 10,
                prerequisite = emptyList()
            )

            player.regionPile.add(region)

            val game = Game(
                players = listOf(player),
                hotSeat = true,
                advancedMode = false,
                randomOrder = false
            )
            game.roundCounter = 8
            player.chosenSanctuary = true

            rootService.currentGame = game

            gameService.calculatePoints()

            assertEquals(0, player.score, "Player should have 0 points (requirements not met)")
        }
    /**
     * Tests that calculatePoints gives points when requirements are met.
     */
        @Test
        fun `calculatePoints should give points when requirements are met`() {
            val player = Player("TestPlayer", PlayerType.HOTSEAT)

            // Erste Region: Gibt ANIMAL
            val region1 = RegionCard(
                night = false,
                questScore = 0,
                clue = false,
                color = Color.BLUE,
                wonder = Wonder.ANIMAL,
                requirementsNight = false,
                requirementsClue = false,
                requirementsQuartet = false,
                requirementsWonder = emptyList(),
                requirementsColor = emptyList(),
                explorationTime = 5,
                prerequisite = emptyList()
            )

            // Zweite Region: Benötigt ANIMAL, gibt 10 Punkte
            val region2 = RegionCard(
                night = false,
                questScore = 10,
                clue = false,
                color = Color.RED,
                wonder = Wonder.MINERAL,
                requirementsNight = false,
                requirementsClue = false,
                requirementsQuartet = false,
                requirementsWonder = listOf(Wonder.ANIMAL),
                requirementsColor = emptyList(),
                explorationTime = 10,
                prerequisite = emptyList()
            )
            player.regionPile.add(region2)
            player.regionPile.add(region1)


            val game = Game(
                players = listOf(player),
                hotSeat = true,
                advancedMode = false,
                randomOrder = false
            )
            game.roundCounter = 8
            player.chosenSanctuary = true

            rootService.currentGame = game

            gameService.calculatePoints()

            assertEquals(10, player.score, "Player should have 10 points")
        }
    /**
     * Tests that sanctuaries are scored without checking requirements.
     */
        @Test
        fun `calculatePoints should score sanctuaries without checking requirements`() {
            val player = Player("TestPlayer", PlayerType.HOTSEAT)

            val sanctuary = SanctuaryCard(
                night = false,
                questScore = 7,
                clue = true,
                color = Color.NONE,
                wonder = Wonder.MINERAL,
                requirementsNight = false,
                requirementsClue = false,
                requirementsQuartet = false,
                requirementsWonder = emptyList(),
                requirementsColor = emptyList()
            )

            player.sanctuaryPile.add(sanctuary)

            val game = Game(
                players = listOf(player),
                hotSeat = true,
                advancedMode = false,
                randomOrder = false
            )
            game.roundCounter = 8
            player.chosenSanctuary = true

            rootService.currentGame = game

            gameService.calculatePoints()

            assertEquals(7, player.score, "Player should have 7 points from sanctuary")
        }
    /**
     * Tests that regions are evaluated from right to left.
     */
        @Test
        fun `calculatePoints should evaluate regions from right to left`() {
            val player = Player("TestPlayer", PlayerType.HOTSEAT)

            // Rechte Karte: Benötigt MINERAL, gibt 10 Punkte
            val rightRegion = RegionCard(
                night = false,
                questScore = 10,
                clue = false,
                color = Color.BLUE,
                wonder = Wonder.ANIMAL,
                requirementsNight = false,
                requirementsClue = false,
                requirementsQuartet = false,
                requirementsWonder = listOf(Wonder.MINERAL),
                requirementsColor = emptyList(),
                explorationTime = 20,
                prerequisite = emptyList()
            )

            // Linke Karte: Gibt MINERAL
            val leftRegion = RegionCard(
                night = false,
                questScore = 0,
                clue = false,
                color = Color.RED,
                wonder = Wonder.MINERAL,
                requirementsNight = false,
                requirementsClue = false,
                requirementsQuartet = false,
                requirementsWonder = emptyList(),
                requirementsColor = emptyList(),
                explorationTime = 10,
                prerequisite = emptyList()
            )

            // Links nach rechts hinzufügen
            player.regionPile.add(leftRegion)
            player.regionPile.add(rightRegion)

            val game = Game(
                players = listOf(player),
                hotSeat = true,
                advancedMode = false,
                randomOrder = false
            )
            game.roundCounter = 8
            player.chosenSanctuary = true

            rootService.currentGame = game

            gameService.calculatePoints()

            assertEquals(0, player.score, "Right card should not score (no MINERAL available yet)")
        }
    /**
     * Tests that quartet requirement is checked correctly.
     */
        @Test
        fun `calculatePoints should check quartet requirement correctly`() {
            val player = Player("TestPlayer", PlayerType.HOTSEAT)

            // 4 Regionen mit verschiedenen Farben
            val blueRegion = RegionCard(
                night = false, questScore = 0, clue = false,
                color = Color.BLUE, wonder = Wonder.NONE,
                requirementsNight = false, requirementsClue = false,
                requirementsQuartet = false,
                requirementsWonder = emptyList(), requirementsColor = emptyList(),
                explorationTime = 10, prerequisite = emptyList()
            )

            val redRegion = RegionCard(
                night = false, questScore = 0, clue = false,
                color = Color.RED, wonder = Wonder.NONE,
                requirementsNight = false, requirementsClue = false,
                requirementsQuartet = false,
                requirementsWonder = emptyList(), requirementsColor = emptyList(),
                explorationTime = 20, prerequisite = emptyList()
            )

            val yellowRegion = RegionCard(
                night = false, questScore = 0, clue = false,
                color = Color.YELLOW, wonder = Wonder.NONE,
                requirementsNight = false, requirementsClue = false,
                requirementsQuartet = false,
                requirementsWonder = emptyList(), requirementsColor = emptyList(),
                explorationTime = 30, prerequisite = emptyList()
            )

            val greenRegion = RegionCard(
                night = false, questScore = 0, clue = false,
                color = Color.GREEN, wonder = Wonder.NONE,
                requirementsNight = false, requirementsClue = false,
                requirementsQuartet = false,
                requirementsWonder = emptyList(), requirementsColor = emptyList(),
                explorationTime = 40, prerequisite = emptyList()
            )

            // Karte die Quartet benötigt
            val quartetRegion = RegionCard(
                night = false, questScore = 10, clue = false,
                color = Color.BLUE, wonder = Wonder.NONE,
                requirementsNight = false, requirementsClue = false,
                requirementsQuartet = true,
                requirementsWonder = emptyList(), requirementsColor = emptyList(),
                explorationTime = 50, prerequisite = emptyList()
            )

            player.regionPile.add(quartetRegion)
            player.regionPile.add(blueRegion)
            player.regionPile.add(redRegion)
            player.regionPile.add(yellowRegion)
            player.regionPile.add(greenRegion)

            val game = Game(
                players = listOf(player),
                hotSeat = true,
                advancedMode = false,
                randomOrder = false
            )
            game.roundCounter = 8
            player.chosenSanctuary = true

            rootService.currentGame = game

            gameService.calculatePoints()

            assertEquals(10, player.score, "Player should have 10 points (quartet complete)")
        }
    }
