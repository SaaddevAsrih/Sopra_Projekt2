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



    /**
     * This method starts the next round.
     *
     * Preconditions:
     * - [RootService.currentGame] should not be null.
     *
     * Postconditions:
     *  If [entity.Game.roundCounter] >= 8, [endGame] is called and the method returns
     *
     *  Otherwise:
     *   - [entity.Game.roundCounter] is incremented
     *   - Player choices ([entity.Player.chosenRegionCard],
     *     [entity.Player.chosenSanctuary], [entity.Player.playedRegionCard]) are reset
     *   - The region table is refilled via [refillRegionTable]
     *   - [entity.Game.currentPlayer] is set to 0
     *
     * @throws IllegalStateException if [RootService.currentGame] is null.
     */
    fun nextRound() {
        val game = rootService.currentGame
        checkNotNull(game) { "The game should not be null." }

        if (game.roundCounter >= 8) {
            endGame()
            return
        }

        game.roundCounter++

        // Reset for new round

        for (player in game.players) {
            player.chosenRegionCard = false
            player.chosenSanctuary = false
            player.playedRegionCard = false
        }

        refillRegionTable()

        game.currentPlayer = 0

        onAllRefreshables { refreshAfterRoundStart() }
    }



    fun nextPlayer() {

    }

    fun determinePlayerOrder() {

    }

    fun refillRegionTable() {

    }

    private fun createBoard() {

    }

    fun saveUndo() {

    }
}