package service

import entity.*
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFails
import kotlin.test.assertTrue

/**
 * Test class for verifying the functionality of drawSanctuary
 *
 * class ensures that the logic for drawing sanctuary cards works according to the game rules
 */

class DrawSanctuaryTest {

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
     * test if exactly 1 card is drawn if player is allowed +
     * has no clues
     */
    @Test
    fun testDrawSanctuaryBasic() {

        val player = Player("Alice", PlayerType.HOTSEAT)

        player.playedDiscoveryTime = 10
        player.oldDiscoveryTime = 5

        val game = Game(listOf(player), hotSeat = true, advancedMode = false, randomOrder = false)
        rootService.currentGame = game

        repeat(5) { game.sanctuaryDrawPile.add(createDummySanctuary(hasClue = false)) }

        gameService.drawSanctuary()

        assertEquals(1, player.sanctuaryChoice.size, "Spieler sollte genau nur 1 Karte ziehen")
        assertEquals(4, game.sanctuaryDrawPile.size)
    }

    /**
     * test if clues on players field
     * increase amount of drawn cards
     */
    @Test
    fun testDrawSanctuaryWithClues() {

        val player = Player("Bob", PlayerType.HOTSEAT)
        player.playedDiscoveryTime = 20
        player.oldDiscoveryTime = 10

        player.regionPile.add(createDummyRegion(hasClue = true))
        player.sanctuaryPile.add(createDummySanctuary(hasClue = true))
        player.regionPile.add(createDummyRegion(hasClue = false))

        val game = Game(listOf(player), hotSeat = true, advancedMode = false, randomOrder = false)
        rootService.currentGame = game

        repeat(5) { game.sanctuaryDrawPile.add(createDummySanctuary(hasClue = false)) }

        gameService.drawSanctuary()

        assertEquals(3, player.sanctuaryChoice.size, "Spieler sollte 3 Karten ziehen dürfen aufgrund seiner clues und der standard +1")
    }

    /**
     * test if nothing is drawn if time value isn't higher than before
     */
    @Test
    fun testDrawSanctuaryNotAllowed() {
        val player = Player("Alice", PlayerType.HOTSEAT)
        player.playedDiscoveryTime = 5
        player.oldDiscoveryTime = 10

        val game = Game(listOf(player), hotSeat = true, advancedMode = false, randomOrder = false)
        rootService.currentGame = game
        game.sanctuaryDrawPile.add(createDummySanctuary(false))

        gameService.drawSanctuary()

        assertTrue(player.sanctuaryChoice.isEmpty(), "Spieler darf keine Karte ziehen, weil seine Discovery Time nicht höher als vorher ist")
    }

    /**
     * Tests for non-existent [Game]
     */
    @Test
    fun noGameTest(){
        rootService.currentGame = null

        assertFails { gameService.drawSanctuary() }
    }

    /**
     * Tests the cases of roundCounter == 8
     */
    @Test
    fun testLastRoundCases(){
        val player1 = Player("Alice", PlayerType.HOTSEAT)
        val player2 = Player("Bob", PlayerType.HOTSEAT)

        val game = Game(listOf(player1,player2), hotSeat = true, advancedMode = false, randomOrder = false)
        game.playOrder.add(0)
        game.playOrder.add(1)
        rootService.currentGame = game

        game.roundCounter = 8

        game.currentPlayer = 0
        gameService.drawSanctuary()

        assertEquals(0,player1.sanctuaryChoice.size)
        assertEquals(0,player1.sanctuaryChoice.size)

        game.currentPlayer = 1
        gameService.drawSanctuary()

        assertEquals(0,player1.sanctuaryChoice.size)
        assertEquals(0,player1.sanctuaryChoice.size)
    }

    //outsourced and always same cards just with selectable clue for tests
    private fun createDummySanctuary(hasClue: Boolean): SanctuaryCard {
        return SanctuaryCard(
            night = false, questScore = 0, clue = hasClue, color = Color.RED, wonder = Wonder.NONE,
            requirementsNight = false, requirementsClue = false, requirementsQuartet = false,
            requirementsWonder = emptyList(), requirementsColor = emptyList()
        )
    }

    private fun createDummyRegion(hasClue: Boolean): RegionCard {
        return RegionCard(
            night = false, questScore = 0, clue = hasClue, color = Color.BLUE, wonder = Wonder.NONE,
            requirementsNight = false, requirementsClue = false, requirementsQuartet = false,
            requirementsWonder = emptyList(), requirementsColor = emptyList(),
            explorationTime = 10, prerequisite = emptyList()
        )
    }
}