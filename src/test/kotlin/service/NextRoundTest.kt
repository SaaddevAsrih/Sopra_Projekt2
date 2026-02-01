package service

import entity.*
import kotlin.test.*

/**
 * Class to test the [GameService.nextRound] method in the game.
 * @property rootServiceGame is the [RootService].
 */
class NextRoundTest {

    private lateinit var rootServiceGame: RootService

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

        rootServiceGame.currentGame = Game(playerList, hotSeat, advancedMode, randomOrder)
        val currentGame = rootServiceGame.currentGame
        assertNotNull(currentGame, "Game should not be null")

        currentGame.roundCounter = 1
        currentGame.playOrder.addAll(listOf(0, 1))
        

    }

    /**
     * Tests the case when the [RootService.currentGame] is null.
     */
    @Test
    fun testGameIsNull(){
        rootServiceGame.currentGame = null

        rootServiceGame.gameService.nextRound()

        assert(rootServiceGame.currentGame == null)
    }

    /**
     * Tests the valid case of the nextRound()
     */
    @Test
    fun testNextRoundSuccess(){
        val currentGame = rootServiceGame.currentGame
        assertNotNull(currentGame, "Game should not be null")

        // Setup state indicating end of round
        for (player in currentGame.players) {
            player.chosenRegionCard = true
            player.playedRegionCard = true
            player.chosenSanctuary = true
        }

        rootServiceGame.gameService.nextRound()

        assertEquals(2, currentGame.roundCounter, "Round counter should increment")
        assertEquals(0, currentGame.currentPlayer, "Current player should reset to 0 (or first)")

        for (player in currentGame.players) {
            assertEquals(false, player.chosenRegionCard)
            assertEquals(false, player.playedRegionCard)
            assertEquals(false, player.chosenSanctuary)
        }
    }

    /**
     * Tests that [GameService.nextRound] removes remaining cards from table before refilling.
     */
    @Test
    fun testNextRoundRemovesRemainingCards() {
        val differentName1 = "Yurii"
        val differentName2 = "Sasha"

        val player1 = Player(differentName1, PlayerType.HOTSEAT)
        val player2 = Player(differentName2, PlayerType.HOTSEAT)

        val playerList = listOf(player1, player2)
        val hotSeat = true

        rootServiceGame.currentGame = null
        rootServiceGame.gameService.startGame(playerList, hotSeat)
        val game = checkNotNull(rootServiceGame.currentGame)

        assertTrue(game.regionChoice.isNotEmpty(), "Table should have cards initially")
        
        val oldCard = game.regionChoice[0]
        
        game.roundCounter = 1
        
        rootServiceGame.gameService.nextRound()
        
        assertEquals(2, game.roundCounter)
        
        // The old card should be gone from the table
        assertFalse(game.regionChoice.contains(oldCard),
            "Old remaining card should be removed from table")
        
        // Table size should be correct (Players + 1)
        assertEquals(3, game.regionChoice.size, "Table should be refilled to correct size (Players + 1)")
    }

    /**
     * Tests that the game ends (currentGame becomes null) when nextRound is called
     * and the round counter is 8.
     */
    @Test
    fun testNextRoundEndsGame() {
        val game = checkNotNull(rootServiceGame.currentGame) { "Game should not be null" }

        val player1 = game.players[0]
        val player2 = game.players[1]
        player1.playedRegionCard = true
        player2.playedRegionCard = true
        player1.chosenSanctuary = true
        player2.chosenSanctuary = true
        player1.chosenRegionCard = true
        player2.chosenRegionCard = true


        game.roundCounter = 8
        rootServiceGame.gameService.nextRound()

        assertNull(rootServiceGame.currentGame, "Game should be null after nextRound() in round 8")
    }
}
