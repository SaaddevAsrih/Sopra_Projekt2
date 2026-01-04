package service

class PlayerActionService(private val rootService: RootService): AbstractRefreshingService() {

    fun chooseSanctuary(indexSanctuary: Int) {

    }

    /**
     * The player chooses a region card from the table (regionChoice).
     *
     * Preconditions:
     * - The game is initialised: `currentGame` is not null.
     * - The `indexRegion` is a valid index in the `regionChoice` list.
     *
     * Postconditions:
     * - The current game state will be saved for Undo (`saveUndo()`).
     * - The chosen region card will be removed from `regionChoice`.
     * - The chosen region card will be added to the player's `playerHand`.
     * - `chosenRegionCard` of the player will be set to `true`.
     * - The `refreshAfterRegionCardDrawn` method will be called.
     * - The next player starts their turn (`nextPlayer()` is called).
     *
     * @param indexRegion The index of the region card to choose from `regionChoice`.
     * @throws IllegalStateException If `currentGame` is null.
     * @throws IndexOutOfBoundsException If `indexRegion` is invalid.
     */
    fun chooseRegionFromTable(indexRegion: Int) {
        val currentGame = rootService.currentGame
        checkNotNull(currentGame){"The game should not be null"}

        val currentPlayer = currentGame.players[currentGame.currentPlayer]
        require(indexRegion in currentGame.regionChoice.indices){"The indexRegion $indexRegion is out of bounds"}

        if(currentGame.hotSeat == true) {
            rootService.gameService.saveUndo()
        }

        val cardToChoose = currentGame.regionChoice.removeAt(indexRegion)
        currentPlayer.playerHand.add(cardToChoose)
        currentPlayer.chosenRegionCard = true

        onAllRefreshables { refreshAfterRegionCardDrawn() }

        // determine if every player has chosen a card
        var everyPlayerChosen = true
        for (player in currentGame.players){
            if(player.chosenRegionCard == false){
                everyPlayerChosen = false
            }
        }

        if(everyPlayerChosen){
            rootService.gameService.nextRound()
        } else {
            rootService.gameService.nextPlayer()
        }
    }

    fun playRegionFromHand(indexRegion: Int) {

    }

    fun save(destination: String) {

    }

    fun load(destination: String) {

    }

    fun undo() {

    }

    fun redo() {

    }
}