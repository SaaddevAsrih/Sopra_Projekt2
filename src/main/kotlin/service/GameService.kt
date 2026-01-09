package service

import entity.Color
import entity.Player
import entity.RegionCard
import entity.SanctuaryCard
import entity.TaskRequirement
import entity.Wonder

class GameService(private val rootService: RootService): AbstractRefreshingService() {

    fun startGame (playerList: List<Player>) {

    }

    /**
     * Lässt aktuellen Spieler Heiligtum-Karten ziehen wenn dieser berechtigt ist sonst nicht
     *
     * Dabei immer Anzahl der gezogenen Karten ist 1 + Anzahl der Clues der gelgeten Karten des Spielers
     * gezogenen Karten werden in Player.sanctuaryChoice gesaved
     *
     * Vorbedingung:
     * Spiel muss laufen
     *
     * Nachbedingung:
     * Refreshable.refreshAfterSanctuaryDrawn Methode wird aufgerufen
     */
    fun drawSanctuary() {

        val game = checkNotNull(rootService.currentGame) { "Kein SPiel aktiv" }
        val currentPlayer = game.players[game.currentPlayer]

        // Bedingung prüfen
        if (currentPlayer.playedDiscoveryTime > currentPlayer.oldDiscoveryTime) {

            var CardsToDraw = 1

            // Clue check regions
            CardsToDraw += currentPlayer.regionPile.count { it.clue }

            // Clue check sanctuaries
            CardsToDraw += currentPlayer.sanctuaryPile.count { it.clue }

            repeat(CardsToDraw) {
                if (game.sanctuaryDrawPile.isNotEmpty()) {
                    val card = game.sanctuaryDrawPile.removeFirst()
                    currentPlayer.sanctuaryChoice.add(card)
                }
            }
            onAllRefreshables { refreshAfterSanctuaryDrawn() }
        }
    }

    /**
     * Diese Methode berechnet die erreichten Punkte aller Spieler. Indem man von
     * rechts nach links nacheinander die gesammelten Regionskarten
     * aufdeckt und man mit einbetrachtung der Heiligtümerkarten die Aufgaben Punkte
     * addiert.
     *
     * Vorbedingung:
     * 	- Ein Spiel muss laufen.
     *	- Die 8te Runde ist zuende.
     * Nachbedingung:
     *	- Die erzielten Punkte stehen bei jedem Spieler im [score].
     * @throws IllegalStateException wenn kein Spiel läuft.
     */
    fun calculatePoints() {
        val game = checkNotNull(rootService.currentGame) {
            "Current Game should not be null"
        }

        for (player in game.players) {
            var totalScore = 0

            // Erstelle Liste der bereits gewerteten Regionen
            val evaluatedRegions = mutableListOf<RegionCard>()

            // Werte Regions von rechts nach links
            val regionsReversed = player.regionPile.reversed()
            for (region in regionsReversed) {
                // Aktualisiere collectionArray
                updateCollectionArray(player, evaluatedRegions)

                // Prüfe ob Requirements erfüllt sind
                if (checkRequirements(region, player)) {
                    totalScore = totalScore + region.questScore
                }
                // Füge Region zu evaluatedRegions hinzu
                evaluatedRegions.add(region)
            }
            // Aktualisiere collectionArray mit ALLEN Regionen für Sanctuary-Wertung
            updateCollectionArray(player,player.regionPile)

            // Werte alle Sanctuaries
            for (sanctuary in player.sanctuaryPile) {
                totalScore = totalScore + sanctuary.questScore
            }

            player.score = totalScore
        }
    }

    /**
     * Updates a player's collectionArray based on the regions already scored and all Sanctuaries.
     */
    private fun updateCollectionArray(player: Player, evaluatedRegions: List<RegionCard>) {
        player.collectionArray.clear()

        var mineralCount = 0
        var animalCount = 0
        var plantCount = 0
        var nightCount = 0
        var clueCount = 0
        var blueCount = 0
        var redCount = 0
        var yellowCount = 0
        var greenCount = 0

        // Zähle von evaluierten Regions
        for (region in evaluatedRegions) {

            when (region.wonder) {
                Wonder.MINERAL -> mineralCount++
                Wonder.ANIMAL -> animalCount++
                Wonder.PLANT -> plantCount++
                Wonder.NONE -> {}
            }

            if (region.night) nightCount++
            if (region.clue) clueCount++

            when (region.color) {
                Color.BLUE -> blueCount++
                Color.RED -> redCount++
                Color.YELLOW -> yellowCount++
                Color.GREEN -> greenCount++
                else -> {}
            }
        }

        // Zähle von Sanctuaries
        for (sanctuary in player.sanctuaryPile) {
            when (sanctuary.wonder) {
                Wonder.MINERAL -> mineralCount++
                Wonder.ANIMAL -> animalCount++
                Wonder.PLANT -> plantCount++
                Wonder.NONE -> {}
            }

            if (sanctuary.night) nightCount++
            if (sanctuary.clue) clueCount++

            when (sanctuary.color) {
                Color.BLUE -> blueCount++
                Color.RED -> redCount++
                Color.YELLOW -> yellowCount++
                Color.GREEN -> greenCount++
                else -> {}
            }
        }

        // Speichere im collectionArray
        player.collectionArray[TaskRequirement.MINERAL] = mineralCount
        player.collectionArray[TaskRequirement.ANIMAL] = animalCount
        player.collectionArray[TaskRequirement.PLANT] = plantCount
        player.collectionArray[TaskRequirement.NIGHT] = nightCount
        player.collectionArray[TaskRequirement.CLUE] = clueCount
        player.collectionArray[TaskRequirement.BLUE] = blueCount
        player.collectionArray[TaskRequirement.RED] = redCount
        player.collectionArray[TaskRequirement.YELLOW] = yellowCount
        player.collectionArray[TaskRequirement.GREEN] = greenCount
    }

    /**
     * Checks if the requirements of a card are met.
     */
    private fun checkRequirements(card: RegionCard, player: Player): Boolean {
        // Wenn keine Requirements, gib Punkte
        if (card.requirementsWonder.isEmpty() &&
            card.requirementsColor.isEmpty() &&
            !card.requirementsNight &&
            !card.requirementsClue &&
            !card.requirementsQuartet) {
            return true
        }

        // Prüfe Wonder-Requirements
        for (requiredWonder in card.requirementsWonder) {
            when (requiredWonder) {
                Wonder.MINERAL -> {
                    val mineralCount = player.collectionArray[TaskRequirement.MINERAL]
                    if (mineralCount == 0) {
                        return false
                    }
                }
                Wonder.ANIMAL -> {
                    val animalCount = player.collectionArray[TaskRequirement.ANIMAL]
                    if (animalCount == 0) {
                        return false
                    }
                }
                Wonder.PLANT -> {
                    val plantCount = player.collectionArray[TaskRequirement.PLANT]
                    if (plantCount == 0) {
                        return false
                    }
                }
                Wonder.NONE -> {}
            }
        }

        // Prüfe Color-Requirements
        for (requiredColor in card.requirementsColor) {
            val requirement = when (requiredColor) {
                Color.BLUE -> TaskRequirement.BLUE
                Color.RED -> TaskRequirement.RED
                Color.YELLOW -> TaskRequirement.YELLOW
                Color.GREEN -> TaskRequirement.GREEN
                else -> continue
            }

            val colorCount = player.collectionArray[requirement]
            if (colorCount == 0) {
                return false
            }
        }

        // Prüfe Night-Requirement
        if (card.requirementsNight) {
            val nightCount = player.collectionArray[TaskRequirement.NIGHT]
            if (nightCount == 0) {
                return false
            }
        }

        // Prüfe Clue-Requirement
        if (card.requirementsClue) {
            val clueCount = player.collectionArray[TaskRequirement.CLUE]
            if (clueCount == 0) {
                return false
            }
        }

        // Prüfe Quartet-Requirement
        if (card.requirementsQuartet) {
            val blueCount = player.collectionArray[TaskRequirement.BLUE]
            val redCount = player.collectionArray[TaskRequirement.RED]
            val yellowCount = player.collectionArray[TaskRequirement.YELLOW]
            val greenCount = player.collectionArray[TaskRequirement.GREEN]

            if (blueCount == 0 || redCount == 0 || yellowCount == 0 || greenCount == 0) {
                return false
            }
        }
        return true
    }
    /**
     * Endet das laufende Spiel, wenn die 8. Runde am Ende ist.
     *
     * Vorbedingungen:
     * - Es ist die 8. Runde des Spiels: currentGame.roundCounter == 8
     * - Jeder Spieler hat (wenn möglich) eine Sanctuary nachgezogen und gewählt: chosenSanctuary == true.
     * - Das Spiel ist initialisiert: currentGame ist nicht null.
     *
     * Nachbedingungen:
     * - currentGame ist null.
     * - Die refresh-Methoden werden aufgerufen.
     *
     * @return Diese Methode hat keinen Rückgabewert (`Unit`).
     *
     * @throws IllegalStateException Wenn currentGame null ist, es keine 8. Runde ist
     *                               oder es ein Spieler gibt, der keine Sanctuary
     *                               nachgezogen und gewählt hat (wenn möglich).
     */
    fun endGame() {
        val game = checkNotNull(rootService.currentGame) {
            "Cannot end game: currentGame is null"
        }
        require(game.roundCounter == 8) {
            "Cannot end game: Current round is ${game.roundCounter}"
        }
        for (player in game.players) {
            require(player.chosenSanctuary) {
                "Cannot end game: Player ${player.name} has not chosen a Sanctuary"
            }
        }
        calculatePoints()
        onAllRefreshables {
            refreshAfterGameEnd(game.players)
        }
        rootService.currentGame = null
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
    /**
     * Füllt Auslage der regions wieder auf mit Anzahl Spieler + 1 Karten
     *
     * Vorbedingung:
     * Spiel muss laufen
     *
     * Nachbedingung:
     */
    fun refillRegionTable() {

        val game = checkNotNull(rootService.currentGame) { "Kein aktives Spiel" }

        // Anzahl Spieler + 1
        val CardQuantity = game.players.size + 1

        val missingQuantity = CardQuantity - game.regionChoice.size

        if (missingQuantity > 0) {
            repeat(missingQuantity) {
                if (game.regionDrawPile.isNotEmpty()) {
                    val card = game.regionDrawPile.removeFirst()
                    game.regionChoice.add(card)
                }
            }
        //refresg oder macht das der runden wechsel automatisch?
        }
    }

    private fun createBoard() {

    }

    fun saveUndo() {

    }
}