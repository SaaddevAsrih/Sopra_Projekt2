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
    /**
     * Tests that prerequisites must be met before scoring region.
     */
    @Test
    fun `calculatePoints should not score region when prerequisites not met`() {
        val player = Player("TestPlayer", PlayerType.HOTSEAT)

        // Region requires MINERAL prerequisite but player has none
        val region = RegionCard(
            night = false,
            questScore = 15,
            clue = false,
            color = Color.BLUE,
            wonder = Wonder.NONE,
            requirementsNight = false,
            requirementsClue = false,
            requirementsQuartet = false,
            requirementsWonder = emptyList(),
            requirementsColor = emptyList(),
            explorationTime = 10,
            prerequisite = listOf(Wonder.MINERAL)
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

        assertEquals(0, player.score, "Player should have 0 points (prerequisite not met)")
    }

    /**
     * Tests scoring with multiple prerequisites (2 ANIMAL + 1 PLANT).
     */
    @Test
    fun `calculatePoints should handle multiple prerequisites correctly`() {
        val player = Player("TestPlayer", PlayerType.HOTSEAT)

        // Provide 2 ANIMAL and 1 PLANT
        val region1 = RegionCard(
            night = false, questScore = 0, clue = false,
            color = Color.BLUE, wonder = Wonder.ANIMAL,
            requirementsNight = false, requirementsClue = false,
            requirementsQuartet = false,
            requirementsWonder = emptyList(), requirementsColor = emptyList(),
            explorationTime = 5, prerequisite = emptyList()
        )

        val region2 = RegionCard(
            night = false, questScore = 0, clue = false,
            color = Color.RED, wonder = Wonder.ANIMAL,
            requirementsNight = false, requirementsClue = false,
            requirementsQuartet = false,
            requirementsWonder = emptyList(), requirementsColor = emptyList(),
            explorationTime = 6, prerequisite = emptyList()
        )

        val region3 = RegionCard(
            night = false, questScore = 0, clue = false,
            color = Color.GREEN, wonder = Wonder.PLANT,
            requirementsNight = false, requirementsClue = false,
            requirementsQuartet = false,
            requirementsWonder = emptyList(), requirementsColor = emptyList(),
            explorationTime = 7, prerequisite = emptyList()
        )

        // Requires 2 ANIMAL and 1 PLANT
        val region4 = RegionCard(
            night = false, questScore = 20, clue = false,
            color = Color.YELLOW, wonder = Wonder.NONE,
            requirementsNight = false, requirementsClue = false,
            requirementsQuartet = false,
            requirementsWonder = emptyList(), requirementsColor = emptyList(),
            explorationTime = 10,
            prerequisite = listOf(Wonder.ANIMAL, Wonder.ANIMAL, Wonder.PLANT)
        )

        player.regionPile.add(region4)
        player.regionPile.add(region3)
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

        assertEquals(20, player.score, "Player should have 20 points (all prerequisites met)")
    }

    /**
     * Tests color requirement with multiplication (2 RED + 3 YELLOW).
     */
    @Test
    fun `calculatePoints should multiply points by number of color cards`() {
        val player = Player("TestPlayer", PlayerType.HOTSEAT)

        // Provide 2 RED and 3 YELLOW
        val red1 = RegionCard(
            night = false, questScore = 0, clue = false,
            color = Color.RED, wonder = Wonder.NONE,
            requirementsNight = false, requirementsClue = false,
            requirementsQuartet = false,
            requirementsWonder = emptyList(), requirementsColor = emptyList(),
            explorationTime = 1, prerequisite = emptyList()
        )

        val red2 = RegionCard(
            night = false, questScore = 0, clue = false,
            color = Color.RED, wonder = Wonder.NONE,
            requirementsNight = false, requirementsClue = false,
            requirementsQuartet = false,
            requirementsWonder = emptyList(), requirementsColor = emptyList(),
            explorationTime = 2, prerequisite = emptyList()
        )

        val yellow1 = RegionCard(
            night = false, questScore = 0, clue = false,
            color = Color.YELLOW, wonder = Wonder.NONE,
            requirementsNight = false, requirementsClue = false,
            requirementsQuartet = false,
            requirementsWonder = emptyList(), requirementsColor = emptyList(),
            explorationTime = 3, prerequisite = emptyList()
        )

        val yellow2 = RegionCard(
            night = false, questScore = 0, clue = false,
            color = Color.YELLOW, wonder = Wonder.NONE,
            requirementsNight = false, requirementsClue = false,
            requirementsQuartet = false,
            requirementsWonder = emptyList(), requirementsColor = emptyList(),
            explorationTime = 4, prerequisite = emptyList()
        )

        val yellow3 = RegionCard(
            night = false, questScore = 0, clue = false,
            color = Color.YELLOW, wonder = Wonder.NONE,
            requirementsNight = false, requirementsClue = false,
            requirementsQuartet = false,
            requirementsWonder = emptyList(), requirementsColor = emptyList(),
            explorationTime = 5, prerequisite = emptyList()
        )

        // Requires RED OR YELLOW, gives 2 points each
        val scoringRegion = RegionCard(
            night = false, questScore = 2, clue = false,
            color = Color.GREEN, wonder = Wonder.NONE,
            requirementsNight = false, requirementsClue = false,
            requirementsQuartet = false,
            requirementsWonder = emptyList(),
            requirementsColor = listOf(Color.RED, Color.YELLOW),
            explorationTime = 10, prerequisite = emptyList()
        )

        player.regionPile.add(scoringRegion)
        player.regionPile.add(yellow3)
        player.regionPile.add(yellow2)
        player.regionPile.add(yellow1)
        player.regionPile.add(red2)
        player.regionPile.add(red1)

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

        assertEquals(10, player.score, "Player should have 10 points (2+3=5 colors × 2)")
    }

    /**
     * Tests Night requirement scoring with multiplication.
     */
    @Test
    fun `calculatePoints should score Night requirement correctly`() {
        val player = Player("TestPlayer", PlayerType.HOTSEAT)

        // Provide 2 Night symbols
        val region1 = RegionCard(
            night = true, questScore = 0, clue = false,
            color = Color.BLUE, wonder = Wonder.NONE,
            requirementsNight = false, requirementsClue = false,
            requirementsQuartet = false,
            requirementsWonder = emptyList(), requirementsColor = emptyList(),
            explorationTime = 5, prerequisite = emptyList()
        )

        val region2 = RegionCard(
            night = true, questScore = 0, clue = false,
            color = Color.RED, wonder = Wonder.NONE,
            requirementsNight = false, requirementsClue = false,
            requirementsQuartet = false,
            requirementsWonder = emptyList(), requirementsColor = emptyList(),
            explorationTime = 6, prerequisite = emptyList()
        )

        // Requires Night, gives 4 points per Night
        val scoringRegion = RegionCard(
            night = false, questScore = 4, clue = false,
            color = Color.GREEN, wonder = Wonder.NONE,
            requirementsNight = true, requirementsClue = false,
            requirementsQuartet = false,
            requirementsWonder = emptyList(), requirementsColor = emptyList(),
            explorationTime = 10, prerequisite = emptyList()
        )

        player.regionPile.add(scoringRegion)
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

        assertEquals(8, player.score, "Player should have 8 points (2 Night × 4)")
    }

    /**
     * Tests Clue requirement scoring with multiplication.
     */
    @Test
    fun `calculatePoints should score Clue requirement correctly`() {
        val player = Player("TestPlayer", PlayerType.HOTSEAT)

        // Provide 3 Clue symbols
        val region1 = RegionCard(
            night = false, questScore = 0, clue = true,
            color = Color.BLUE, wonder = Wonder.NONE,
            requirementsNight = false, requirementsClue = false,
            requirementsQuartet = false,
            requirementsWonder = emptyList(), requirementsColor = emptyList(),
            explorationTime = 1, prerequisite = emptyList()
        )

        val region2 = RegionCard(
            night = false, questScore = 0, clue = true,
            color = Color.RED, wonder = Wonder.NONE,
            requirementsNight = false, requirementsClue = false,
            requirementsQuartet = false,
            requirementsWonder = emptyList(), requirementsColor = emptyList(),
            explorationTime = 2, prerequisite = emptyList()
        )

        val region3 = RegionCard(
            night = false, questScore = 0, clue = true,
            color = Color.YELLOW, wonder = Wonder.NONE,
            requirementsNight = false, requirementsClue = false,
            requirementsQuartet = false,
            requirementsWonder = emptyList(), requirementsColor = emptyList(),
            explorationTime = 3, prerequisite = emptyList()
        )

        // Requires Clue, gives 5 points per Clue
        val scoringRegion = RegionCard(
            night = false, questScore = 5, clue = false,
            color = Color.GREEN, wonder = Wonder.NONE,
            requirementsNight = false, requirementsClue = true,
            requirementsQuartet = false,
            requirementsWonder = emptyList(), requirementsColor = emptyList(),
            explorationTime = 10, prerequisite = emptyList()
        )

        player.regionPile.add(scoringRegion)
        player.regionPile.add(region3)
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

        assertEquals(15, player.score, "Player should have 15 points (3 Clue × 5)")
    }

    /**
     * Tests Wonder PLANT requirement with multiplication.
     */
    @Test
    fun `calculatePoints should score Wonder PLANT requirement correctly`() {
        val player = Player("TestPlayer", PlayerType.HOTSEAT)

        // Provide 2 PLANT wonders
        val region1 = RegionCard(
            night = false, questScore = 0, clue = false,
            color = Color.BLUE, wonder = Wonder.PLANT,
            requirementsNight = false, requirementsClue = false,
            requirementsQuartet = false,
            requirementsWonder = emptyList(), requirementsColor = emptyList(),
            explorationTime = 5, prerequisite = emptyList()
        )

        val region2 = RegionCard(
            night = false, questScore = 0, clue = false,
            color = Color.RED, wonder = Wonder.PLANT,
            requirementsNight = false, requirementsClue = false,
            requirementsQuartet = false,
            requirementsWonder = emptyList(), requirementsColor = emptyList(),
            explorationTime = 6, prerequisite = emptyList()
        )

        // Requires PLANT, gives 6 points per PLANT
        val scoringRegion = RegionCard(
            night = false, questScore = 6, clue = false,
            color = Color.GREEN, wonder = Wonder.NONE,
            requirementsNight = false, requirementsClue = false,
            requirementsQuartet = false,
            requirementsWonder = listOf(Wonder.PLANT),
            requirementsColor = emptyList(),
            explorationTime = 10, prerequisite = emptyList()
        )

        player.regionPile.add(scoringRegion)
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

        assertEquals(12, player.score, "Player should have 12 points (2 PLANT × 6)")
    }
    /**
     * Tests multiple Wonder requirements (MINERAL + ANIMAL).
     */
    @Test
    fun `calculatePoints should score multiple Wonder requirements correctly`() {
        val player = Player("TestPlayer", PlayerType.HOTSEAT)

        // Provide 1 MINERAL and 2 ANIMAL
        val region1 = RegionCard(
            night = false, questScore = 0, clue = false,
            color = Color.BLUE, wonder = Wonder.MINERAL,
            requirementsNight = false, requirementsClue = false,
            requirementsQuartet = false,
            requirementsWonder = emptyList(), requirementsColor = emptyList(),
            explorationTime = 1, prerequisite = emptyList()
        )

        val region2 = RegionCard(
            night = false, questScore = 0, clue = false,
            color = Color.RED, wonder = Wonder.ANIMAL,
            requirementsNight = false, requirementsClue = false,
            requirementsQuartet = false,
            requirementsWonder = emptyList(), requirementsColor = emptyList(),
            explorationTime = 2, prerequisite = emptyList()
        )

        val region3 = RegionCard(
            night = false, questScore = 0, clue = false,
            color = Color.YELLOW, wonder = Wonder.ANIMAL,
            requirementsNight = false, requirementsClue = false,
            requirementsQuartet = false,
            requirementsWonder = emptyList(), requirementsColor = emptyList(),
            explorationTime = 3, prerequisite = emptyList()
        )

        // Requires MINERAL OR ANIMAL, gives 3 points each
        val scoringRegion = RegionCard(
            night = false, questScore = 3, clue = false,
            color = Color.GREEN, wonder = Wonder.NONE,
            requirementsNight = false, requirementsClue = false,
            requirementsQuartet = false,
            requirementsWonder = listOf(Wonder.MINERAL, Wonder.ANIMAL),
            requirementsColor = emptyList(),
            explorationTime = 10, prerequisite = emptyList()
        )

        player.regionPile.add(scoringRegion)
        player.regionPile.add(region3)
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

        assertEquals(9, player.score, "Player should have 9 points (1+2=3 wonders × 3)")
    }

    /**
     * Tests sanctuary with Wonder requirements (MINERAL).
     */
    @Test
    fun `calculatePoints should score sanctuary with Wonder requirements`() {
        val player = Player("TestPlayer", PlayerType.HOTSEAT)

        // Provide 3 MINERAL wonders from regions
        val region1 = RegionCard(
            night = false, questScore = 0, clue = false,
            color = Color.BLUE, wonder = Wonder.MINERAL,
            requirementsNight = false, requirementsClue = false,
            requirementsQuartet = false,
            requirementsWonder = emptyList(), requirementsColor = emptyList(),
            explorationTime = 1, prerequisite = emptyList()
        )

        val region2 = RegionCard(
            night = false, questScore = 0, clue = false,
            color = Color.RED, wonder = Wonder.MINERAL,
            requirementsNight = false, requirementsClue = false,
            requirementsQuartet = false,
            requirementsWonder = emptyList(), requirementsColor = emptyList(),
            explorationTime = 2, prerequisite = emptyList()
        )

        val region3 = RegionCard(
            night = false, questScore = 0, clue = false,
            color = Color.YELLOW, wonder = Wonder.MINERAL,
            requirementsNight = false, requirementsClue = false,
            requirementsQuartet = false,
            requirementsWonder = emptyList(), requirementsColor = emptyList(),
            explorationTime = 3, prerequisite = emptyList()
        )

        player.regionPile.add(region3)
        player.regionPile.add(region2)
        player.regionPile.add(region1)

        // Sanctuary requires MINERAL, gives 4 points per MINERAL
        val sanctuary = SanctuaryCard(
            night = false, questScore = 4, clue = false,
            color = Color.NONE, wonder = Wonder.NONE,
            requirementsNight = false, requirementsClue = false,
            requirementsQuartet = false,
            requirementsWonder = listOf(Wonder.MINERAL),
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

        assertEquals(12, player.score, "Player should have 12 points from sanctuary (3 MINERAL × 4)")
    }

    /**
     * Tests sanctuary with Night and Clue requirements.
     */
    @Test
    fun `calculatePoints should score sanctuary with Night and Clue requirements`() {
        val player = Player("TestPlayer", PlayerType.HOTSEAT)

        // Provide 2 Night and 1 Clue
        val region1 = RegionCard(
            night = true, questScore = 0, clue = false,
            color = Color.BLUE, wonder = Wonder.NONE,
            requirementsNight = false, requirementsClue = false,
            requirementsQuartet = false,
            requirementsWonder = emptyList(), requirementsColor = emptyList(),
            explorationTime = 1, prerequisite = emptyList()
        )

        val region2 = RegionCard(
            night = true, questScore = 0, clue = true,
            color = Color.RED, wonder = Wonder.NONE,
            requirementsNight = false, requirementsClue = false,
            requirementsQuartet = false,
            requirementsWonder = emptyList(), requirementsColor = emptyList(),
            explorationTime = 2, prerequisite = emptyList()
        )

        player.regionPile.add(region2)
        player.regionPile.add(region1)

        // Sanctuary requires Night AND Clue, gives 5 points each
        val sanctuary = SanctuaryCard(
            night = false, questScore = 5, clue = false,
            color = Color.NONE, wonder = Wonder.NONE,
            requirementsNight = true, requirementsClue = true,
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

        assertEquals(15, player.score, "Player should have 15 points (2 Night + 1 Clue = 3 × 5)")
    }

    /**
     * Tests sanctuary with color requirements (GREEN).
     */
    @Test
    fun `calculatePoints should score sanctuary with color requirements`() {
        val player = Player("TestPlayer", PlayerType.HOTSEAT)

        // Provide 4 GREEN cards
        val region1 = RegionCard(
            night = false, questScore = 0, clue = false,
            color = Color.GREEN, wonder = Wonder.NONE,
            requirementsNight = false, requirementsClue = false,
            requirementsQuartet = false,
            requirementsWonder = emptyList(), requirementsColor = emptyList(),
            explorationTime = 1, prerequisite = emptyList()
        )

        val region2 = RegionCard(
            night = false, questScore = 0, clue = false,
            color = Color.GREEN, wonder = Wonder.NONE,
            requirementsNight = false, requirementsClue = false,
            requirementsQuartet = false,
            requirementsWonder = emptyList(), requirementsColor = emptyList(),
            explorationTime = 2, prerequisite = emptyList()
        )

        val region3 = RegionCard(
            night = false, questScore = 0, clue = false,
            color = Color.GREEN, wonder = Wonder.NONE,
            requirementsNight = false, requirementsClue = false,
            requirementsQuartet = false,
            requirementsWonder = emptyList(), requirementsColor = emptyList(),
            explorationTime = 3, prerequisite = emptyList()
        )

        val region4 = RegionCard(
            night = false, questScore = 0, clue = false,
            color = Color.GREEN, wonder = Wonder.NONE,
            requirementsNight = false, requirementsClue = false,
            requirementsQuartet = false,
            requirementsWonder = emptyList(), requirementsColor = emptyList(),
            explorationTime = 4, prerequisite = emptyList()
        )

        player.regionPile.add(region4)
        player.regionPile.add(region3)
        player.regionPile.add(region2)
        player.regionPile.add(region1)

        // Sanctuary requires GREEN, gives 3 points per GREEN
        val sanctuary = SanctuaryCard(
            night = false, questScore = 3, clue = false,
            color = Color.NONE, wonder = Wonder.NONE,
            requirementsNight = false, requirementsClue = false,
            requirementsQuartet = false,
            requirementsWonder = emptyList(),
            requirementsColor = listOf(Color.GREEN)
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

        assertEquals(12, player.score, "Player should have 12 points from sanctuary (4 GREEN × 3)")
    }

    /**
     * Tests sanctuary with multiple color requirements (BLUE + RED).
     */
    @Test
    fun `calculatePoints should score sanctuary with multiple color requirements`() {
        val player = Player("TestPlayer", PlayerType.HOTSEAT)

        // Provide 2 BLUE and 3 RED
        val blue1 = RegionCard(
            night = false, questScore = 0, clue = false,
            color = Color.BLUE, wonder = Wonder.NONE,
            requirementsNight = false, requirementsClue = false,
            requirementsQuartet = false,
            requirementsWonder = emptyList(), requirementsColor = emptyList(),
            explorationTime = 1, prerequisite = emptyList()
        )

        val blue2 = RegionCard(
            night = false, questScore = 0, clue = false,
            color = Color.BLUE, wonder = Wonder.NONE,
            requirementsNight = false, requirementsClue = false,
            requirementsQuartet = false,
            requirementsWonder = emptyList(), requirementsColor = emptyList(),
            explorationTime = 2, prerequisite = emptyList()
        )

        val red1 = RegionCard(
            night = false, questScore = 0, clue = false,
            color = Color.RED, wonder = Wonder.NONE,
            requirementsNight = false, requirementsClue = false,
            requirementsQuartet = false,
            requirementsWonder = emptyList(), requirementsColor = emptyList(),
            explorationTime = 3, prerequisite = emptyList()
        )

        val red2 = RegionCard(
            night = false, questScore = 0, clue = false,
            color = Color.RED, wonder = Wonder.NONE,
            requirementsNight = false, requirementsClue = false,
            requirementsQuartet = false,
            requirementsWonder = emptyList(), requirementsColor = emptyList(),
            explorationTime = 4, prerequisite = emptyList()
        )

        val red3 = RegionCard(
            night = false, questScore = 0, clue = false,
            color = Color.RED, wonder = Wonder.NONE,
            requirementsNight = false, requirementsClue = false,
            requirementsQuartet = false,
            requirementsWonder = emptyList(), requirementsColor = emptyList(),
            explorationTime = 5, prerequisite = emptyList()
        )

        player.regionPile.add(red3)
        player.regionPile.add(red2)
        player.regionPile.add(red1)
        player.regionPile.add(blue2)
        player.regionPile.add(blue1)

        // Sanctuary requires BLUE OR RED, gives 2 points each
        val sanctuary = SanctuaryCard(
            night = false, questScore = 2, clue = false,
            color = Color.NONE, wonder = Wonder.NONE,
            requirementsNight = false, requirementsClue = false,
            requirementsQuartet = false,
            requirementsWonder = emptyList(),
            requirementsColor = listOf(Color.BLUE, Color.RED)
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

        assertEquals(10, player.score, "Player should have 10 points (2 BLUE + 3 RED = 5 × 2)")
    }

    /**
     * Tests sanctuary with quartet requirement.
     */
    @Test
    fun `calculatePoints should score sanctuary with quartet requirement`() {
        val player = Player("TestPlayer", PlayerType.HOTSEAT)

        // Provide 2 of each color (2 complete quartets)
        val colors = listOf(Color.BLUE, Color.RED, Color.YELLOW, Color.GREEN)
        var time = 1

        for (color in colors) {
                repeat(2) {
                    player.regionPile.add(
                        RegionCard(
                            night = false, questScore = 0, clue = false,
                            color = color, wonder = Wonder.NONE,
                            requirementsNight = false, requirementsClue = false,
                            requirementsQuartet = false,
                            requirementsWonder = emptyList(), requirementsColor = emptyList(),
                            explorationTime = time++, prerequisite = emptyList()
                        )
                    )
                }
            }

        // Sanctuary requires quartet, gives 7 points per quartet
        val sanctuary = SanctuaryCard(
            night = false, questScore = 7, clue = false,
            color = Color.NONE, wonder = Wonder.NONE,
            requirementsNight = false, requirementsClue = false,
            requirementsQuartet = true,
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

        assertEquals(14, player.score, "Player should have 14 points from sanctuary")
    }
    /**
     * Tests sanctuary with YELLOW color requirement.
     */
    @Test
    fun `calculatePoints should score sanctuary with YELLOW color requirement`() {
        val player = Player("TestPlayer", PlayerType.HOTSEAT)

        // Provide 3 YELLOW cards
        val yellow1 = RegionCard(
            night = false, questScore = 0, clue = false,
            color = Color.YELLOW, wonder = Wonder.NONE,
            requirementsNight = false, requirementsClue = false,
            requirementsQuartet = false,
            requirementsWonder = emptyList(), requirementsColor = emptyList(),
            explorationTime = 1, prerequisite = emptyList()
        )

        val yellow2 = RegionCard(
            night = false, questScore = 0, clue = false,
            color = Color.YELLOW, wonder = Wonder.NONE,
            requirementsNight = false, requirementsClue = false,
            requirementsQuartet = false,
            requirementsWonder = emptyList(), requirementsColor = emptyList(),
            explorationTime = 2, prerequisite = emptyList()
        )

        val yellow3 = RegionCard(
            night = false, questScore = 0, clue = false,
            color = Color.YELLOW, wonder = Wonder.NONE,
            requirementsNight = false, requirementsClue = false,
            requirementsQuartet = false,
            requirementsWonder = emptyList(), requirementsColor = emptyList(),
            explorationTime = 3, prerequisite = emptyList()
        )

        player.regionPile.add(yellow3)
        player.regionPile.add(yellow2)
        player.regionPile.add(yellow1)

        // Sanctuary requires YELLOW, gives 4 points per YELLOW
        val sanctuary = SanctuaryCard(
            night = false, questScore = 4, clue = false,
            color = Color.NONE, wonder = Wonder.NONE,
            requirementsNight = false, requirementsClue = false,
            requirementsQuartet = false,
            requirementsWonder = emptyList(),
            requirementsColor = listOf(Color.YELLOW)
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

        assertEquals(12, player.score, "Player should have 12 points from sanctuary")
    }
}