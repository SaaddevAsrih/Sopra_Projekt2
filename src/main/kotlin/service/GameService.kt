package service

import entity.*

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
    /**
     * Speichert den aktuellen Spielzustand im Undo-Stack.
     *
     * Diese Methode erstellt einen Snapshot des aktuellen Spielzustands und
     * fügt ihn dem Undo-Stack hinzu. Sie wird vor jeder Aktion aufgerufen,
     * die rückgängig gemacht werden kann.
     *
     * Vorbedingungen:
     * - Ein Spiel muss laufen (currentGame ist nicht null).
     * - Das Spiel muss im Hotseat-Modus sein (hotSeat == true).
     *
     * Nachbedingungen:
     * - Der aktuelle Spielzustand wurde im undoStack gespeichert.
     * - Der redoStack wurde geleert (da neue Aktion ausgeführt wurde).
     *
     * @throws IllegalStateException wenn kein Spiel läuft.
     * @throws IllegalStateException wenn das Spiel nicht im Hotseat-Modus ist.
     */
    fun saveUndo() {
            val game = checkNotNull(rootService.currentGame) {
                "Cannot save undo: No game is running"
            }

            require(game.hotSeat) {
                "Cannot save undo: Undo is only available in Hotseat mode"
            }

            // Erstelle Deep-Copy der Spieler
            val playersCopy = mutableListOf<Player>()
            for (player in game.players) {
                val playerCopy = Player(player.name, player.playerType)

                playerCopy.score = player.score
                playerCopy.oldDiscoveryTime = player.oldDiscoveryTime
                playerCopy.playedDiscoveryTime = player.playedDiscoveryTime
                playerCopy.playedRegionCard = player.playedRegionCard
                playerCopy.chosenSanctuary = player.chosenSanctuary
                playerCopy.chosenRegionCard = player.chosenRegionCard

                // Kopiere Listen
                for (sanctuary in player.sanctuaryPile) {
                    playerCopy.sanctuaryPile.add(sanctuary)
                }
                for (sanctuary in player.sanctuaryChoice) {
                    playerCopy.sanctuaryChoice.add(sanctuary)
                }
                for (region in player.regionPile) {
                    playerCopy.regionPile.add(region)
                }
                for (card in player.playerHand) {
                    playerCopy.playerHand.add(card)
                }

                // Kopiere collectionArray
                for ((key, value) in player.collectionArray) {
                    playerCopy.collectionArray[key] = value
                }

                playersCopy.add(playerCopy)
            }

            // Erstelle Snapshot
            val snapshot = SnapshotOfGame(
                players = playersCopy,
                hotSeat = game.hotSeat,
                advancedMode = game.advancedMode,
                randomOrder = game.randomOrder
            )

            // Kopiere Snapshot-Properties
            snapshot.currentPlayer = game.currentPlayer
            snapshot.roundCounter = game.roundCounter

            for (index in game.playOrder) {
                snapshot.playOrder.add(index)
            }
            for (region in game.regionDrawPile) {
                snapshot.regionDrawPile.add(region)
            }
            for (sanctuary in game.sanctuaryDrawPile) {
                snapshot.sanctuaryDrawPile.add(sanctuary)
            }
            for (region in game.regionChoice) {
                snapshot.regionChoice.add(region)
            }

            // Füge Snapshot zum Undo-Stack hinzu
            game.undoStack.add(snapshot)

            // Lösche Redo-Stack
            game.redoStack.clear()
        }

}