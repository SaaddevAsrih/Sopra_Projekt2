package service

import entity.*
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import kotlin.test.assertEquals
import kotlin.test.BeforeTest
/**
 * Test class for saveUndo methodd
 */
class SaveUndoTest {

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
     * Tests that saveUndo throws an exception when no game is running.
     */
    @Test
    fun testGameIsNull() {
        assertThrows<IllegalStateException> {
            gameService.saveUndo()
        }
    }
    /**
     * Tests that saveUndo throws an exception when game is not in Hotseat mode.
     */
    @Test
    fun testGameIsNotHotseat() {
        val player = Player("TestPlayer", PlayerType.ONLINE)

        val game = Game(
            players = listOf(player),
            hotSeat = false,
            advancedMode = false,
            randomOrder = false
        )

        rootService.currentGame = game

        assertThrows<IllegalArgumentException> {
            gameService.saveUndo()
        }
    }
    /**
     * Tests that saveUndo adds a snapshot to the undo stack.
     */
    @Test
    fun testSnapshotAddedToUndoStack() {
        val player = Player("TestPlayer", PlayerType.HOTSEAT)

        val game = Game(
            players = listOf(player),
            hotSeat = true,
            advancedMode = false,
            randomOrder = false
        )

        rootService.currentGame = game

        assertEquals(0, game.undoStack.size)

        gameService.saveUndo()

        assertEquals(1, game.undoStack.size)
    }
    /**
     * Tests that saveUndo clears the redo stack.
     */
    @Test
    fun testRedoStackIsCleared() {
        val player = Player("TestPlayer", PlayerType.HOTSEAT)

        val game = Game(
            players = listOf(player),
            hotSeat = true,
            advancedMode = false,
            randomOrder = false
        )

        val dummySnapshot = SnapshotOfGame(
            players = listOf(player),
            hotSeat = true,
            advancedMode = false,
            randomOrder = false
        )
        game.redoStack.add(dummySnapshot)

        rootService.currentGame = game

        gameService.saveUndo()

        assertEquals(0, game.redoStack.size)
    }
    /**
     * Tests that player data (regions, sanctuaries, hand) is saved in snapshot.
     */
    @Test
    fun testPlayerDataIsSaved() {
        val player = Player("TestPlayer", PlayerType.HOTSEAT)

        val region = RegionCard(
            night = false, questScore = 5, clue = false,
            color = Color.BLUE, wonder = Wonder.MINERAL,
            requirementsNight = false, requirementsClue = false,
            requirementsQuartet = false,
            requirementsWonder = emptyList(), requirementsColor = emptyList(),
            explorationTime = 10, prerequisite = emptyList()
        )

        val sanctuary = SanctuaryCard(
            night = false, questScore = 7, clue = true,
            color = Color.NONE, wonder = Wonder.MINERAL,
            requirementsNight = false, requirementsClue = false,
            requirementsQuartet = false,
            requirementsWonder = emptyList(), requirementsColor = emptyList()
        )

        player.regionPile.add(region)
        player.sanctuaryPile.add(sanctuary)
        player.playerHand.add(region)

        val game = Game(
            players = listOf(player),
            hotSeat = true,
            advancedMode = false,
            randomOrder = false
        )

        rootService.currentGame = game

        gameService.saveUndo()

        val snapshot = game.undoStack[0]
        assertEquals(1, snapshot.players[0].regionPile.size)
        assertEquals(1, snapshot.players[0].sanctuaryPile.size)
        assertEquals(1, snapshot.players[0].playerHand.size)
    }
    /**
     * Tests that game state (roundCounter, currentPlayer, drawPiles) is saved.
     */
    @Test
    fun testGameStateIsSaved() {
        val player = Player("TestPlayer", PlayerType.HOTSEAT)

        val region = RegionCard(
            night = false, questScore = 5, clue = false,
            color = Color.BLUE, wonder = Wonder.MINERAL,
            requirementsNight = false, requirementsClue = false,
            requirementsQuartet = false,
            requirementsWonder = emptyList(), requirementsColor = emptyList(),
            explorationTime = 10, prerequisite = emptyList()
        )

        val game = Game(
            players = listOf(player),
            hotSeat = true,
            advancedMode = false,
            randomOrder = false
        )
        game.roundCounter = 5
        game.currentPlayer = 0
        game.regionDrawPile.add(region)

        rootService.currentGame = game

        gameService.saveUndo()

        val snapshot = game.undoStack[0]
        assertEquals(5, snapshot.roundCounter)
        assertEquals(0, snapshot.currentPlayer)
        assertEquals(1, snapshot.regionDrawPile.size)
    }
}