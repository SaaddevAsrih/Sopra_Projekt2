package service

import entity.PlayerType

class PlayerActionService(private val rootService: RootService): AbstractRefreshingService() {

    /**
     * Der Spieler wählt eine Sanctuary Karte aus der sanctuaryChoice Liste.
     *
     * Vorbedingungen:
     * - Das Spiel ist initialisiert: currentGame ist nicht null.
     * - Die sanctuaryChoice Liste ist nicht leer.
     * - Der indexSanctuary ist ein gültiger Index in der sanctuaryChoice Liste.
     *
     * Nachbedingungen:
     * - Der aktuelle Spielzustand wird für Undo gespeichert (saveUndo()).
     * - Die gewählte Sanctuary Karte wird aus sanctuaryChoice entfernt.
     * - Die gewählte Sanctuary Karte wird der sanctuaryPile des Spielers hinzugefügt.
     * - chosenSanctuary des Spielers wird auf `true` gesetzt.
     * - Die refreshAfterSanctuaryPlaced Methode wird aufgerufen.
     *
     * @param indexSanctuary Der Index der zu wählenden Sanctuary Karte in sanctuaryChoice.
     * @throws IllegalStateException Wenn currentGame null ist.
     * @throws IndexOutOfBoundsException Wenn indexSanctuary ungültig ist.
     */
    fun chooseSanctuary(indexSanctuary: Int) {
        val currentGame = rootService.currentGame
        checkNotNull(currentGame) { "The game should not be null" }

        val currentPlayer = currentGame.players[currentGame.currentPlayer]
        require(currentPlayer.sanctuaryChoice.isNotEmpty()){"Sanctuary choice must have at least one choice"}
        require(indexSanctuary in currentPlayer.sanctuaryChoice.indices)
        { "The indexRegion $indexSanctuary is out of bounds" }

        if (currentGame.hotSeat) {
            rootService.gameService.saveUndo()
        }

        val cardToPlay = currentPlayer.sanctuaryChoice[indexSanctuary]
        currentPlayer.sanctuaryChoice.removeAt(indexSanctuary)
        currentPlayer.sanctuaryPile.add(cardToPlay)

        currentPlayer.chosenSanctuary = true
        onAllRefreshables { refreshAfterSanctuaryPlaced() }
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