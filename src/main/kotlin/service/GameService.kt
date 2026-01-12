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
        for (i in playerList.indices) {
            for (j in i + 1 until playerList.size) { 
                 if (playerList[i].name == playerList[j].name) {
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

        // create GameBoard
        rootService.currentGame = game
        this.createBoard()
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


        onAllRefreshables { refreshAfterGameStart() }
    }

    fun drawSanctuary() {

    }

    fun calculatePoints() {

        val game = checkNotNull(rootService.currentGame) {
            "Current Game should not be null"
        }
        for (player in game.players) {
            var totalScore = 0

            //create list of already evaluated regions
            val evaluatedRegions = mutableListOf<RegionCard>()

            // score regions right to left
            val regionsReversed = player.regionPile.reversed()
            for (region in regionsReversed) {
                // update collectionArray
                updateCollectionArray(player, evaluatedRegions)

                // check if requirements are met
                if (checkRequirements(region, player)) {
                    totalScore = totalScore + region.questScore
                }
                // add region to evaluatedRegions
                evaluatedRegions.add(region)
            }
            // update collectionArray with ALL regions for sanctuary scoring
            updateCollectionArray(player,player.regionPile)

            // score all sanctuaries
            for (sanctuary in player.sanctuaryPile) {
                totalScore = totalScore + sanctuary.questScore
            }

            player.score = totalScore
        }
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