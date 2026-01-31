package service

import entity.*
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals

/**
 * Test class for verifying the functionality of refillRegionTable
 *
 * This class ensures that the region cards are refilled to the correct size,
 * which is: number of players + 1
 */
class RefillRegionTableTest {

    private lateinit var rootService: RootService
    private lateinit var gameService: GameService

    /**
     * set up the services
     */
    @BeforeTest
    fun setUp() {
        rootService = RootService()
        gameService = rootService.gameService
    }

    /**
     * test for refilling empty display
     * so for 2 players = display with 3 cards
     */
    @Test
    fun testRefillFromEmpty() {
        val p1 = Player("Alice", PlayerType.HOTSEAT)
        val p2 = Player("Bob", PlayerType.HOTSEAT)
        val game = Game(listOf(p1, p2), hotSeat = true, advancedMode = false, randomOrder = false)
        rootService.currentGame = game

        // fill regions
        repeat(10) { game.regionDrawPile.add(createDummyRegion()) }

        assertEquals(0, game.regionChoice.size)

        gameService.refillRegionTable()

        assertEquals(3, game.regionChoice.size, "Auslage muss auf Spieleranzahl + 1 aufgefüllt werden!!")
        assertEquals(7, game.regionDrawPile.size)
    }

    /**
     * test for refilling if cards are already there
     * 3 players and 2 cards are already present
     */
    @Test
    fun testRefillPartial() {
        val p1 = Player("Alice", PlayerType.HOTSEAT)
        val p2 = Player("Bob", PlayerType.HOTSEAT)
        val p3 = Player("Chris", PlayerType.HOTSEAT)

        val game = Game(listOf(p1, p2, p3), hotSeat = true, advancedMode = false, randomOrder = false)
        rootService.currentGame = game

        repeat(10) { game.regionDrawPile.add(createDummyRegion()) }

        game.regionChoice.add(createDummyRegion())
        game.regionChoice.add(createDummyRegion())

        gameService.refillRegionTable()

        // must be 3 players + 1 = 4 cards
        assertEquals(4, game.regionChoice.size)
        // pile minus 2
        assertEquals(8, game.regionDrawPile.size)
    }

    /**
     * test case where draw pile runs empty
     */
    @Test
    fun testRefillWithEmptyPile() {
        val p1 = Player("Alice", PlayerType.HOTSEAT)
        val game = Game(listOf(p1), hotSeat = true, advancedMode = false, randomOrder = false)
        rootService.currentGame = game

        game.regionDrawPile.add(createDummyRegion())

        gameService.refillRegionTable()

        assertEquals(1, game.regionChoice.size)
        assertEquals(0, game.regionDrawPile.size)
    }

    // always created with same pattern since only amount matters
    private fun createDummyRegion(): RegionCard {
        return RegionCard(
            night = false, questScore = 0, clue = false, color = Color.BLUE, wonder = Wonder.NONE,
            requirementsNight = false, requirementsClue = false, requirementsQuartet = false,
            requirementsWonder = emptyList(), requirementsColor = emptyList(),
            explorationTime = 1, prerequisite = emptyList()
        )
    }
}