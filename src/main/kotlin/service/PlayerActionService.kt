package service

class PlayerActionService(private val rootService: RootService): AbstractRefreshingService() {

    fun chooseSanctuary(indexSanctuary: Int) {

    }

    fun chooseRegionFromTable(indexRegion: Int) {

    }

    /**
     * The player plays a regionCard with index [indexRegion] from his hand.
     *
     * @param indexRegion is an index of a region card, that should be played, in the player's hand.
     *
     * Preconditions:
     * - The game is initialised: [RootService.currentGame] is not null.
     * - The [indexRegion] is within bounds of hand.
     *
     * Postconditions:
     * - The current game state will be saved for Undo (saveUndo()).
     * - The chosen [entity.RegionCard] will be deleted from the [entity.Player.playerHand].
     * - The chosen [entity.RegionCard] will be added to [entity.Player.regionPile].
     * - [entity.Player.playedRegionCard] will be set to `true`.
     * - The [Refreshable.refreshAfterRegionCardPlayed] will be called if every player has played.
     * - When all players played a region card, the new [entity.Game.playOrder] will be determined:
     *  [GameService.determinePlayerOrder] will be called. Then the [GameService.nextPlayer] will be called.
     * - Otherwise only [GameService.nextPlayer] will be called.
     *
     * @throws IllegalStateException when the [RootService.currentGame] is null.
     * @throws IndexOutOfBoundsException when [indexRegion] is out of bounds in hand.
     */
    fun playRegionFromHand(indexRegion: Int) {
        val currentGame = rootService.currentGame
        checkNotNull(currentGame){"The game should not be null"}

        val currentPlayer = currentGame.players[currentGame.currentPlayer]
        require(indexRegion in currentPlayer.playerHand.indices){"The indexRegion $indexRegion is out of bounds"}

        if(currentGame.hotSeat == true) {
            rootService.gameService.saveUndo()
        }

        val cardToPlay = currentPlayer.playerHand[indexRegion]
        currentPlayer.playerHand.removeAt(indexRegion)
        currentPlayer.regionPile.add(cardToPlay)

        currentPlayer.playedRegionCard = true
        currentPlayer.playedDiscoveryTime = cardToPlay.explorationTime

        // determine if every player has already played
        var everyPlayerPlayed = true
        for (player in currentGame.players){
            if(player.playedRegionCard == false){
                everyPlayerPlayed = false
            }
        }

        if(everyPlayerPlayed){
            onAllRefreshables {refreshAfterRegionCardPlayed()}
            rootService.gameService.determinePlayerOrder()
        }

        rootService.gameService.nextPlayer()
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