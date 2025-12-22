package service

import entity.Player

class GameService(private val rootService: RootService): AbstractRefreshingService() {

    fun startGame (playerList: List<Player>) {

    }

    fun drawSanctuary() {

    }

    fun calculatePoints() {

    }

    fun endGame() {

    }

    fun nextRound() {

    }

    /**
     * This method determines the next player from [entity.Game.playOrder]
     * and sets the [entity.Game.currentPlayer] to the new player's index.
     *
     * Precondition:
     *	- [RootService.currentGame] should not be null.
     *
     * Postcondition:
     * 	- [entity.Game.currentPlayer] ist set to the next player.
     *
     * @throws IllegalStateException if [RootService.currentGame] is null.
     * @throws IllegalStateException if there is no index [entity.Game.currentPlayer] in [entity.Game.playOrder].
     *
     */

    fun nextPlayer() {
        val currentGame = rootService.currentGame
        checkNotNull(currentGame){"The game should not be null."}

        val currentPlayOrder = currentGame.playOrder
        val currentPlayer = currentGame.currentPlayer

        // get the index of the currentPlayer in currentPlayOrder
        val currentIndexInPlayOrder = currentPlayOrder.indexOf(currentPlayer)

        // if the currentPlayer is not in currentPlayOrder
        if (currentIndexInPlayOrder < 0) {
            throw IllegalStateException("The currentPlayer is not in currentPlayOrder")
        }

        val nextIndexInPlayOrder = (currentIndexInPlayOrder + 1) % currentPlayOrder.size
        currentGame.currentPlayer = currentPlayOrder[nextIndexInPlayOrder]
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