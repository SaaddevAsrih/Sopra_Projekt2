package service

import entity.*
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals

class RefillRegionTableTest {

    private lateinit var rootService: RootService
    private lateinit var gameService: GameService

    @BeforeTest
    fun setUp() {
        rootService = RootService()
        gameService = rootService.gameService
    }

    /**
     * Test für Auffüllen einer leeren Auslage
     * Also bei 2 Spielern = Auslage mit 3 Karten
     */
    @Test
    fun testRefillFromEmpty() {
        val p1 = Player("Alice", PlayerType.HOTSEAT)
        val p2 = Player("Bob", PlayerType.HOTSEAT)
        val game = Game(listOf(p1, p2), hotSeat = true, advancedMode = false, randomOrder = false)
        rootService.currentGame = game

        // Regions füllen
        repeat(10) { game.regionDrawPile.add(createDummyRegion()) }

        assertEquals(0, game.regionChoice.size)

        gameService.refillRegionTable()

        assertEquals(3, game.regionChoice.size, "Auslage muss auf Spieleranzahl + 1 aufgefüllt werden!!")
        assertEquals(7, game.regionDrawPile.size)
    }

    /**
     * Test für Auffüllen wenn schon Karten liegen
     * 3 Spieler und 2 Karten liegen schon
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

        // muss 3 Spieler + 1 = 4 Karten sein
        assertEquals(4, game.regionChoice.size)
        // Stapel minus 2
        assertEquals(8, game.regionDrawPile.size)
    }

    /**
     * Test Fall, dass Nachziehstapel leer läuft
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

    // werden immer nach selben muster erstellt da nur die Anzahl entscheidend ist
    private fun createDummyRegion(): RegionCard {
        return RegionCard(
            night = false, questScore = 0, clue = false, color = Color.BLUE, wonder = Wonder.NONE,
            requirementsNight = false, requirementsClue = false, requirementsQuartet = false,
            requirementsWonder = emptyList(), requirementsColor = emptyList(),
            explorationTime = 1, prerequisite = emptyList()
        )
    }
}