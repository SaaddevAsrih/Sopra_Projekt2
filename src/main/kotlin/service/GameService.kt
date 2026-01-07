package service

import entity.*

class GameService(private val rootService: RootService): AbstractRefreshingService() {

    /**
     * starts the game and initializes the game state
     * Preconditions:
     * - currently no game should be running
     * - number of players must be between 2 and 6
     * Postconditions:
     * - roundCounter is set to 1
     * - first player in playOrder is up = currentPlayer
     * @param playerList List of players
     * Flags how the game gets played:
     * @param hotSeat
     * @param advancedMode
     * @param randomOrder
     * @throws IllegalArgumentException if the player list is empty
     * @throws IllegalArgumentException if the player list is smaller than 2 or greater than 6
     * @throws IllegalStateException if another game is active
     * @throws IllegalArgumentException if not all names are different
     */
    fun startGame (playerList: List<Player>, hotSeat: Boolean = true, advancedMode: Boolean = false,
                   randomOrder: Boolean = true) {
        if (playerList.isEmpty()) {
            throw IllegalArgumentException("Names must be set.")
        }
        if (playerList.size < 2 || playerList.size > 6) {
            throw IllegalArgumentException("There must be 2-6 Players.")
        }
        if (rootService.currentGame != null) {
            throw IllegalStateException("There is already an active game.")
        }
        for (j in 0..playerList.size - 1) {
            for (i in 1..playerList.size - 1) {
                if (playerList[j].name == playerList[i].name || i != j) {
                    throw IllegalArgumentException("All names must be different.")
                }
            }
        }

        // shuffle if randomOrder is selected
        var list = playerList
        if (randomOrder) {
            list = playerList.shuffled()
        }

        val game = Game (players = list, hotSeat = hotSeat, advancedMode = advancedMode, randomOrder = randomOrder)
        game.roundCounter = 1

        // create region pile and sanctuary pile
        //for (i in 0..67) {
        //game.regionDrawPile.add(cards[i])
        //}
        //for (i in 68..112) {
        //game.sanctuaryDrawPile.add(cards[i])
        //}
        game.regionDrawPile.shuffle()
        game.sanctuaryDrawPile.shuffle()

        // distribute hand cards
        var handSize = 3
        if (advancedMode) { handSize = 5 }
        var j = 0
        while (j in 0..handSize - 1) {
            for (i in 0..game.players.size - 1) {
                game.players[i].playerHand.add(game.regionDrawPile.removeLast())
            }
            j++
        }

        // distribute cards to the region Pile
        var i = 0
        while ( i in 0..game.players.size - 1) {
            game.regionChoice.add(game.regionDrawPile.removeLast())
            i++
        }

        // create GameBoard
        this.createBoard()
        rootService.currentGame = game

        onAllRefreshables { refreshAfterGameStart() }
    }

    fun drawSanctuary() {

    }

    fun calculatePoints() {

    }

    fun endGame() {

    }

    fun nextRound() {

    }

    fun nextPlayer() {

    }

    fun determinePlayerOrder() {

    }

    fun refillRegionTable() {

    }

    private fun createBoard() {

    }

    private fun saveUndo() {

    }
}