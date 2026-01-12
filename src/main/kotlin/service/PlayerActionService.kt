package service

import entity.PlayerType

class PlayerActionService(private val rootService: RootService): AbstractRefreshingService() {

    /**
     * The player selects a sanctuary card from the `sanctuaryChoice` list.
     *
     * Preconditions:
     * - The game is initialized: `currentGame` is not null.
     * - The `sanctuaryChoice` list is not empty.
     * - `indexSanctuary` is a valid index within the `sanctuaryChoice` list.
     *
     * Postconditions:
     * - The current game state is saved for undo (`saveUndo()`).
     * - The selected sanctuary card is removed from `sanctuaryChoice`.
     * - The selected sanctuary card is added to the player's `sanctuaryPile`.
     * - The player's `chosenSanctuary` flag is set to `true`.
     * - The `refreshAfterSanctuaryPlaced` method is called.
     *
     * @param indexSanctuary The index of the sanctuary card to be selected in `sanctuaryChoice`.
     * @throws IllegalStateException if `currentGame` is null.
     * @throws IndexOutOfBoundsException if `indexSanctuary` is invalid.
     */
    fun chooseSanctuary(indexSanctuary: Int) {
        val currentGame = rootService.currentGame
        checkNotNull(currentGame) { "The game must not be null" }

        val currentPlayer = currentGame.players[currentGame.currentPlayer]
        require(currentPlayer.sanctuaryChoice.isNotEmpty()){"Sanctuary choice must have at least one choice"}
        require(indexSanctuary in currentPlayer.sanctuaryChoice.indices)
        { "The indexRegion $indexSanctuary is out of bounds" }

        if (currentGame.hotSeat) {
            rootService.gameService.saveUndo()
        }

        val cardToPlay = currentPlayer.sanctuaryChoice[indexSanctuary]
        currentPlayer.sanctuaryPile.add(cardToPlay)

        currentPlayer.sanctuaryChoice.removeAt(indexSanctuary)
        currentGame.sanctuaryDrawPile.addAll(currentPlayer.sanctuaryChoice)
        currentPlayer.sanctuaryChoice.clear()

        currentPlayer.chosenSanctuary = true
        onAllRefreshables { refreshAfterSanctuaryPlaced() }
    }


    /**
     * The player chooses a region card from the table (regionChoice).
     *
     * Preconditions:
     * - The game is initialised: [RootService.currentGame] is not null.
     * - The [indexRegion] is a valid index in the [Game.regionChoice] list.
     *
     * Postconditions:
     * - The current game state will be saved for Undo (saveUndo()).
     * - The chosen [entity.RegionCard] will be removed from [Game.regionChoice].
     * - The chosen [entity.RegionCard] will be added to the [entity.Player.playerHand].
     * - [entity.Player.chosenRegionCard] of the player will be set to `true`.
     * - The [Refreshable.refreshAfterRegionCardDrawn] method will be called.
     *
     * - [GameService.nextPlayer] is called.
     *
     * @param indexRegion The index of the region card to choose from `regionChoice`.
     * @throws IllegalStateException If [RootService.currentGame] is null.
     * @throws IndexOutOfBoundsException If [indexRegion] is invalid.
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

        rootService.gameService.nextPlayer()

        val nextPlayer = currentGame.players[currentGame.currentPlayer]
        if (nextPlayer.playerType == entity.PlayerType.TEST_BOT ||
            nextPlayer.playerType == entity.PlayerType.TOURNAMENT_BOT) {
            rootService.botService.determineNextMove()
        }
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
     * - When all players played a region card the new play order is determined by invoking
     *  [GameService.determinePlayerOrder]. Then the [GameService.nextPlayer] updates the [entity.Game.currentPlayer].
     *  Next, the new player draws a sanctuary card via [GameService.drawSanctuary]. Finally, the
     *  [Refreshable.refreshAfterRegionCardRevealed] is called.
     *
     *  -Otherwise, only [GameService.nextPlayer] and [Refreshable.refreshAfterRegionCardPlayed] are invoked.
     *  Furthermore, if the next player is a bot then [BotService.determineNextMove] will be  called.
     * @throws IllegalStateException when the [RootService.currentGame] is null.
     * @throws IndexOutOfBoundsException when [indexRegion] is out of bounds in hand.
     */
    fun playRegionFromHand(indexRegion: Int) {
        val currentGame = rootService.currentGame
        checkNotNull(currentGame) { "The game should not be null" }

        val currentPlayer = currentGame.players[currentGame.currentPlayer]
        require(indexRegion in currentPlayer.playerHand.indices) { "The indexRegion $indexRegion is out of bounds" }

        if (currentGame.hotSeat == true) {
            rootService.gameService.saveUndo()
        }

        val cardToPlay = currentPlayer.playerHand[indexRegion]
        currentPlayer.playerHand.removeAt(indexRegion)
        currentPlayer.regionPile.add(cardToPlay)

        currentPlayer.playedRegionCard = true
        currentPlayer.playedDiscoveryTime = cardToPlay.explorationTime

        // determine if every player has already played
        var everyPlayerPlayed = true
        for (player in currentGame.players) {
            if (player.playedRegionCard == false) {
                everyPlayerPlayed = false
            }
        }

        if (everyPlayerPlayed) {
            rootService.gameService.determinePlayerOrder()
            rootService.gameService.nextPlayer()
            rootService.gameService.drawSanctuary()
            onAllRefreshables { refreshAfterRegionCardRevealed() }
        }
        else{
            rootService.gameService.nextPlayer()
            onAllRefreshables { refreshAfterRegionCardPlayed() }

            val newCurrentPlayerPlayerType = currentGame.players[currentGame.currentPlayer].playerType
            // if the next player is bot
            if(newCurrentPlayerPlayerType == PlayerType.TEST_BOT ||
                newCurrentPlayerPlayerType == PlayerType.TOURNAMENT_BOT) {
                rootService.botService.determineNextMove()
            }
         }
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