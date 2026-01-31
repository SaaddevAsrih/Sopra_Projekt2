package service

import entity.*

/**
 * Service layer class that provides the logic for actions not directly
 * related to a single player.
 *
 * @param rootService The [RootService] instance to access the other service methods and entity layer
 */

class GameService(private val rootService: RootService) : AbstractRefreshingService() {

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
    fun startGame(
        playerList: List<Player>, hotSeat: Boolean = true, advancedMode: Boolean = false,
        randomOrder: Boolean = true
    ) {
        if (playerList.size !in 2..6) {
            throw IllegalArgumentException("There must be 2-6 Players.")
        }
        check(rootService.currentGame == null)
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

        val game = Game(players = list, hotSeat = hotSeat, advancedMode = advancedMode, randomOrder = randomOrder)
        game.roundCounter = 1

        // create GameBoard
        rootService.currentGame = game
        createBoard()

        // distribute hand cards
        var handSize = 3
        if (advancedMode) {
            handSize = 5
        }
        var j = 0
        while (j in 0..<handSize) {
            for (i in 0..<game.players.size) {
                if (game.regionDrawPile.isNotEmpty()) {
                    game.players[i].playerHand.add(game.regionDrawPile.removeFirst())
                }
            }
            j++
        }

        this.determinePlayerOrder()

        onAllRefreshables { refreshAfterGameStart() }

    }

    /**
     * Discards two selected [RegionCard] from the player Hand in the advanced game-mode,
     * puts them back in the [SnapshotOfGame.regionDrawPile] and shuffles it
     *
     * @param indices A list of two indices referring to the current player's hand
     */
    fun discardStartingHandCards(indices: List<Int>) {
        val game = checkNotNull(rootService.currentGame) { "No Game running" }
        require(game.advancedMode) { "advancedMode must be active" }
        require(game.roundCounter == 1) { "Only callable in first Round" }

        val player = game.players[game.currentPlayer]

        require(player.playerHand.size == 5) { "Starting hand must be size 5" }
        require(indices.size == 2) { "2 Cards need to be selected" }

        val distinct = indices.distinct()
        require(distinct.size == 2) { "needs two different cards" }
        require(distinct.all { it in 0 until player.playerHand.size }) { "invalid index" }

        // Hotseat only
        if (game.hotSeat) saveUndo()

        // bigger index first to avoid problems
        val removedCards = distinct.sortedDescending().map { idx ->
            player.playerHand.removeAt(idx)
        }

        game.regionDrawPile.addAll(removedCards)
        game.regionDrawPile.shuffle()

        onAllRefreshables { refreshAfterGameStart() }
    }

    /**
     * Lets the current player draw Sanctuary cards if they're allowed to, otherwise not
     *
     * number of cards drawn is always 1 + number of clues on the cards the player played
     * drawn cards get saved in Player.sanctuaryChoice
     *
     * Precondition:
     * Game must be running
     *
     * Postcondition:
     * Refreshable.refreshAfterSanctuaryDrawn method gets called
     */
    fun drawSanctuary() {

        val game = checkNotNull(rootService.currentGame) { "Kein Spiel aktiv" }
        val currentPlayer = game.players[game.currentPlayer]

        // check conditions
        if (currentPlayer.playedDiscoveryTime > currentPlayer.oldDiscoveryTime) {

            var cardsToDraw = 1

            // Clue check regions
            cardsToDraw += currentPlayer.regionPile.count { it.clue }

            // Clue check sanctuaries
            cardsToDraw += currentPlayer.sanctuaryPile.count { it.clue }

            repeat(cardsToDraw) {
                if (game.sanctuaryDrawPile.isNotEmpty()) {
                    val card = game.sanctuaryDrawPile.removeFirst()
                    currentPlayer.sanctuaryChoice.add(card)
                }
            }
            onAllRefreshables { refreshAfterSanctuaryDrawn() }

        } else {
            currentPlayer.chosenSanctuary = true
            if (game.roundCounter == 8) {
                if (game.playOrder.last() == game.currentPlayer) {
                    println("last player has no card to draw in the last round")
                    nextRound()
                } else {
                    println("player has no card to draw and its the turn of the next player")
                    nextPlayer()
                }
            }
        }
    }

    /**
     * calculates points for all players. basically by revealing collected region cards
     * one by one from right to left and adding task points considering sanctuary cards
     *
     * Precondition:
     *  game has to be running
     *  round 8 is over
     * Postcondition:
     *  scores are saved in [Player.score] for each player
     * @throws IllegalStateException if game isn't running
     */
    fun calculatePoints() {
        val game = checkNotNull(rootService.currentGame) {
            "Current Game should not be null"
        }

        for (player in game.players) {
            var totalScore = 0

            totalScore += scoreRegions(player)
            totalScore += scoreSanctuaries(player)

            player.score = totalScore
        }

        // Debugging
        for (player in game.players) {
            print(player.name + ": ")
            for(ind in player.regionPile.indices) {
                print((ind + 1).toString() + ": " + player.regionPile[ind].collectedPoints)
                println()
            }
            println()
            for(ind in player.sanctuaryPile.indices) {
                print((ind + 1).toString() + ": " + player.sanctuaryPile[ind].collectedPoints)
                println()
            }
            println()
            println()
            println()
        }

    }

    /**
     * help function to calculate the score by Regions
     */
    private fun scoreRegions(player: Player): Int {
        var totalScore = 0
        val evaluatedRegions = mutableListOf<RegionCard>()

        for (region in player.regionPile.asReversed()) {
            evaluatedRegions.add(region)
            updateCollectionArray(player, evaluatedRegions)

            if (region.questScore <= 0 || !checkRequirements(region, player)) {
                continue
            }

            var count = 0
            count += calculateMultiplierWondersAndSymbols(player, region)
            count += calculateMultiplierColors(player, region)

            totalScore += if (count == 0) region.questScore else region.questScore * count
            region.collectedPoints =  if (count == 0) region.questScore else region.questScore * count
        }

        return totalScore
    }

    private fun calculateMultiplierWondersAndSymbols(player: Player, region : RegionCard): Int {
        var multiplier = 0
        for (wonder in region.requirementsWonder) {
            multiplier += when (wonder) {
                Wonder.MINERAL -> player.collectionArray[TaskRequirement.MINERAL] ?: 0
                Wonder.ANIMAL -> player.collectionArray[TaskRequirement.ANIMAL] ?: 0
                Wonder.PLANT -> player.collectionArray[TaskRequirement.PLANT] ?: 0
                Wonder.NONE -> 0
            }
        }

        if (region.requirementsNight) {
            multiplier += player.collectionArray[TaskRequirement.NIGHT] ?: 0
        }

        if (region.requirementsClue) {
            multiplier += player.collectionArray[TaskRequirement.CLUE] ?: 0
        }

        return multiplier
    }

    private fun calculateMultiplierColors(player: Player, region : RegionCard): Int {
        var multiplier = 0

        for (color in region.requirementsColor) {
            multiplier += when (color) {
                Color.BLUE -> player.collectionArray[TaskRequirement.BLUE] ?: 0
                Color.RED -> player.collectionArray[TaskRequirement.RED] ?: 0
                Color.YELLOW -> player.collectionArray[TaskRequirement.YELLOW] ?: 0
                Color.GREEN -> player.collectionArray[TaskRequirement.GREEN] ?: 0
                else -> 0
            }
        }

        multiplier += calculateMultiplierColorsQuartet(player, region)

        return multiplier
    }

    private fun calculateMultiplierColorsQuartet(player: Player, region : RegionCard): Int {
        var multiplier = 0
        if (region.requirementsQuartet) {
            val blue = player.collectionArray[TaskRequirement.BLUE] ?: 0
            val red = player.collectionArray[TaskRequirement.RED] ?: 0
            val yellow = player.collectionArray[TaskRequirement.YELLOW] ?: 0
            val green = player.collectionArray[TaskRequirement.GREEN] ?: 0

            if (blue > 0 && red > 0) {
                if (yellow > 0 && green > 0) {
                    multiplier += minOf(blue, red, yellow, green)
                }
            }
        }
        return multiplier
    }

    private fun calculateMultiplierWondersAndSymbols(player: Player, sanctuary : SanctuaryCard): Int {
        var multiplier = 0
        for (wonder in sanctuary.requirementsWonder) {
            multiplier += when (wonder) {
                Wonder.MINERAL -> player.collectionArray[TaskRequirement.MINERAL] ?: 0
                Wonder.ANIMAL -> player.collectionArray[TaskRequirement.ANIMAL] ?: 0
                Wonder.PLANT -> player.collectionArray[TaskRequirement.PLANT] ?: 0
                Wonder.NONE -> 0
            }
        }

        if (sanctuary.requirementsNight) {
            multiplier += player.collectionArray[TaskRequirement.NIGHT] ?: 0
        }

        if (sanctuary.requirementsClue) {
            multiplier += player.collectionArray[TaskRequirement.CLUE] ?: 0
        }

        return multiplier
    }

    private fun calculateMultiplierColors(player: Player, sanctuary : SanctuaryCard): Int {
        var multiplier = 0

        for (color in sanctuary.requirementsColor) {
            multiplier += when (color) {
                Color.BLUE -> player.collectionArray[TaskRequirement.BLUE] ?: 0
                Color.RED -> player.collectionArray[TaskRequirement.RED] ?: 0
                Color.YELLOW -> player.collectionArray[TaskRequirement.YELLOW] ?: 0
                Color.GREEN -> player.collectionArray[TaskRequirement.GREEN] ?: 0
                else -> 0
            }
        }

        multiplier += calculateMultiplierColorsQuartet(player, sanctuary)

        return multiplier
    }

    private fun calculateMultiplierColorsQuartet(player: Player, region : SanctuaryCard): Int {
        var multiplier = 0
        if (region.requirementsQuartet) {
            val blue = player.collectionArray[TaskRequirement.BLUE] ?: 0
            val red = player.collectionArray[TaskRequirement.RED] ?: 0
            val yellow = player.collectionArray[TaskRequirement.YELLOW] ?: 0
            val green = player.collectionArray[TaskRequirement.GREEN] ?: 0

            if (blue > 0 && red > 0) {
                if (yellow > 0 && green > 0) {
                    multiplier += minOf(blue, red, yellow, green)
                }
            }
        }
        return multiplier
    }


    /**
     * help function to calculate the score by Sanctuaries
     */
    private fun scoreSanctuaries(player: Player): Int {
        var totalScore = 0

        updateCollectionArray(player, player.regionPile)

        for (sanctuary in player.sanctuaryPile) {

            if (sanctuary.questScore <= 0) continue

            var multiplier = 0

            multiplier += calculateMultiplierColors(player, sanctuary)
            multiplier += calculateMultiplierWondersAndSymbols(player, sanctuary)

            val hasNoRequirements =
                sanctuary.requirementsWonder.isEmpty() &&
                        sanctuary.requirementsColor.isEmpty() &&
                        !sanctuary.requirementsNight &&
                        !sanctuary.requirementsClue &&
                        !sanctuary.requirementsQuartet

            totalScore += if (hasNoRequirements) {
                sanctuary.questScore
            } else {
                sanctuary.questScore * multiplier
            }

            sanctuary.collectedPoints = if (hasNoRequirements) {
                sanctuary.questScore
            } else {
                sanctuary.questScore * multiplier
            }

        }

        return totalScore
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

        fun countSymbols(wonder: Wonder, color: Color, night: Boolean, clue: Boolean) {
            when (wonder) {
                Wonder.MINERAL -> mineralCount++
                Wonder.ANIMAL -> animalCount++
                Wonder.PLANT -> plantCount++
                Wonder.NONE -> {}
            }
            when (color) {
                Color.BLUE -> blueCount++
                Color.RED -> redCount++
                Color.YELLOW -> yellowCount++
                Color.GREEN -> greenCount++
                else -> {}
            }
            if (night) nightCount++
            if (clue) clueCount++
        }

        fun countRegions(evaluatedRegions: List<RegionCard>){
            for (region in evaluatedRegions) {
                countSymbols(region.wonder, region.color, region.night, region.clue)
            }
        }

        // count evaluated regions
        countRegions(evaluatedRegions)

        // count sanctuaries
        fun countSanctuaries() {
            for (sanctuary in player.sanctuaryPile) {
                countSymbols(sanctuary.wonder, sanctuary.color, sanctuary.night, sanctuary.clue)
            }
        }

        countSanctuaries()

        // store in collectionArray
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
     * Checks if the prerequisites and requirements of a card are met.
     */
    private fun checkRequirements(card: RegionCard, player: Player): Boolean {
        // Check prerequisites
        val neededMineral = card.prerequisite.count { it == Wonder.MINERAL }
        val neededAnimal = card.prerequisite.count { it == Wonder.ANIMAL }
        val neededPlant = card.prerequisite.count { it == Wonder.PLANT }

        val hasMineral = (player.collectionArray[TaskRequirement.MINERAL] ?: 0) >= neededMineral
        val hasAnimal = (player.collectionArray[TaskRequirement.ANIMAL] ?: 0) >= neededAnimal
        val hasPlant = (player.collectionArray[TaskRequirement.PLANT] ?: 0) >= neededPlant

        if (!hasMineral || !hasAnimal || !hasPlant) {
            return false
        }

        //Check requirements
        if (card.requirementsWonder.isEmpty() &&
            card.requirementsColor.isEmpty() && !card.requirementsNight) {
            if (!card.requirementsClue &&
                !card.requirementsQuartet) {
                return true
            }
        }

        // check for Wonder-Requirements
        var hasAtLeastOne = false

        hasAtLeastOne = checkRequirementsColor(card, player) || checkRequirementsWonderAndSymbols(card, player)

        return hasAtLeastOne
    }

    private fun checkRequirementsWonderAndSymbols(card: RegionCard, player: Player): Boolean {
        var hasAtLeastOne = false

        hasAtLeastOne = checkRequirementsWonders(card, player)

        if (card.requirementsNight && (player.collectionArray[TaskRequirement.NIGHT] ?: 0) > 0) {
            hasAtLeastOne = true
        }

        if (card.requirementsClue && (player.collectionArray[TaskRequirement.CLUE] ?: 0) > 0) {
            hasAtLeastOne = true
        }


        return hasAtLeastOne
    }

    private fun checkRequirementsWonders(card: RegionCard, player: Player): Boolean {
        var hasAtLeastOne = false

        for (requiredWonder in card.requirementsWonder) {
            when (requiredWonder) {
                Wonder.MINERAL -> {
                    if ((player.collectionArray[TaskRequirement.MINERAL] ?: 0) > 0) {
                        hasAtLeastOne = true
                    }
                }
                Wonder.ANIMAL -> {
                    if ((player.collectionArray[TaskRequirement.ANIMAL] ?: 0) > 0) {
                        hasAtLeastOne = true
                    }
                }
                Wonder.PLANT -> {
                    if ((player.collectionArray[TaskRequirement.PLANT] ?: 0) > 0) {
                        hasAtLeastOne = true
                    }
                }
                Wonder.NONE -> {}
            }
        }
        return hasAtLeastOne
    }

    private fun checkRequirementsColor(card: RegionCard, player: Player): Boolean {
        var hasAtLeastOne = false

        hasAtLeastOne = checkRequirementColorNoQuartet(card, player)

        // check Quartet-Requirement
        if (card.requirementsQuartet) {
            val blueCount = player.collectionArray[TaskRequirement.BLUE] ?: 0
            val redCount = player.collectionArray[TaskRequirement.RED] ?: 0
            val yellowCount = player.collectionArray[TaskRequirement.YELLOW] ?: 0
            val greenCount = player.collectionArray[TaskRequirement.GREEN] ?: 0

            if (blueCount > 0 && redCount > 0) {
                if (yellowCount > 0 && greenCount > 0) {
                    hasAtLeastOne = true
                }
            }
        }


        return hasAtLeastOne

    }

    private fun checkRequirementColorNoQuartet(card: RegionCard, player: Player): Boolean {
        var hasAtLeastOne = false

        for (requiredColor in card.requirementsColor) {
            when (requiredColor) {
                Color.BLUE -> {
                    if ((player.collectionArray[TaskRequirement.BLUE] ?: 0) > 0) {
                        hasAtLeastOne = true
                    }
                }
                Color.RED -> {
                    if ((player.collectionArray[TaskRequirement.RED] ?: 0) > 0) {
                        hasAtLeastOne = true
                    }
                }
                Color.YELLOW -> {
                    if ((player.collectionArray[TaskRequirement.YELLOW] ?: 0) > 0) {
                        hasAtLeastOne = true
                    }
                }
                Color.GREEN -> {
                    if ((player.collectionArray[TaskRequirement.GREEN] ?: 0) > 0) {
                        hasAtLeastOne = true
                    }
                }
                else -> {}
            }
        }
        return hasAtLeastOne
    }

    /**
     * ends the running game if round 8 is over
     *
     * Preconditions:
     *  it's round 8: currentGame.roundCounter == 8
     *  every player picked a sanctuary (if possible): chosenSanctuary == true
     *  game is initialized: currentGame isn't null
     *
     * Postconditions:
     *  currentGame is null
     *  refresh methods get called
     *
     * @return returns nothing (`Unit`)
     * @throws IllegalStateException if currentGame is null, it's not round 8
     * or someone didn't pick a sanctuary yet (if possible)
     */
    fun endGame() {
        val game = checkNotNull(rootService.currentGame) {
            "Cannot end game: currentGame is null"
        }
        require(game.roundCounter == 8) {
            "Cannot end game: Current round is ${game.roundCounter}"
        }
        require(game.players[game.currentPlayer].chosenSanctuary)
        {"Last player did not chose a sanctuary card"}

        calculatePoints()
        onAllRefreshables {refreshAfterGameEnd(game.players)}
        rootService.currentGame = null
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
        val game = rootService.currentGame ?: return

        if (game.roundCounter >= 8) {
            endGame()
            return
        }

        game.roundCounter++

        // Reset for new round

        for (player in game.players) {

            player.oldDiscoveryTime = player.playedDiscoveryTime

            player.chosenRegionCard = false
            player.chosenSanctuary = false
            player.playedRegionCard = false
        }

        game.regionChoice.clear()
        refillRegionTable()

        game.currentPlayer = game.playOrder[0]

        onAllRefreshables { refreshAfterRoundStart() }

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
        val currentGame = rootService.currentGame ?: return

        val currentPlayOrder = currentGame.playOrder
        val currentPlayerId = currentGame.currentPlayer
        val currentIndexInPlayOrder = currentPlayOrder.indexOf(currentPlayerId)

        if (currentIndexInPlayOrder < 0) {
            throw IllegalStateException("The currentPlayer is not in currentPlayOrder")
        }
        val nextIndexInPlayOrder = (currentIndexInPlayOrder + 1) % currentPlayOrder.size
        currentGame.currentPlayer = currentPlayOrder[nextIndexInPlayOrder]
        onAllRefreshables { refreshAfterNextTurn() }

        val allPlayed = currentGame.players.all { it.playedRegionCard }
        if (allPlayed) {
            this.drawSanctuary()
        }
    }

    /**
     * Updates the player order `currentGame.playOrder` when:
     * - every player has played a region card (`playedRegionCard == true`), OR
     * - after `startGame` has been called (`roundCounter == 1`).
     *
     * In the first case, the order is ascending based on each player's
     * `playedDiscoveryTime`.
     * In the second case, the order is shuffled if `currentGame.randomOrder == true`,
     * otherwise it follows the predefined order.
     *
     * Preconditions:
     * - The game is initialized: `currentGame` is not null.
     * - Every player has played a region card (`playedRegionCard == true`), OR
     * - `currentGame.roundCounter == 1`.
     *
     * Postconditions:
     * - `currentGame.playOrder` is updated.
     *
     * @return This method has no return value (`Unit`).
     *
     * @throws IllegalStateException if `currentGame` is null, OR
     * if there is at least one player who has not played a region card
     * AND `currentGame.roundCounter != 1`.
     */
    fun determinePlayerOrder() {
        val currentGame = rootService.currentGame
        checkNotNull(currentGame) { "The game must not be null" }

        val playOrder = currentGame.playOrder
        playOrder.clear()

        if (currentGame.roundCounter > 1 || currentGame.players.all { it.playedRegionCard }) {

            playOrder.addAll(
                currentGame.players.withIndex()
                    .sortedBy { it.value.playedDiscoveryTime }
                    .map { it.index }
            )
        } else {
            playOrder.addAll(0 until currentGame.players.size)
            if (currentGame.randomOrder) {
                playOrder.shuffle()
            }
        }
    }

    /**
     * refills region display with player count + 1 cards
     *
     * Precondition:
     * game must be running
     *
     * Postcondition:
     * table is correctly filled. then next round start
     */
    fun refillRegionTable() {

        val game = checkNotNull(rootService.currentGame) { "Kein aktives Spiel" }

        // quantity = players + 1
        val cardQuantity = game.players.size + 1

        val missingQuantity = cardQuantity - game.regionChoice.size

        if (missingQuantity > 0) {
            repeat(missingQuantity) {
                if (game.regionDrawPile.isNotEmpty()) {
                    val card = game.regionDrawPile.removeFirst()
                    game.regionChoice.add(card)
                }
            }
        }
    }

    /**
     * initializes board, loads card piles, shuffles them
     * + fills display initially
     *
     * Precondition
     *  game has to be created and set in currentGame
     *
     * Postcondition
     *  regionDrawPile and sanctuaryDrawPile are filled and shuffled
     *  regionChoice is filled according to player count
     */
    private fun createBoard() {
        val game = checkNotNull(rootService.currentGame) { "No game running" }
        val loadedCards = CardLoaderNew.loadAllCards()
        val regions = loadedCards.first
        val sanctuaries = loadedCards.second

        game.regionDrawPile.addAll(regions)
        game.sanctuaryDrawPile.addAll(sanctuaries)

        game.regionDrawPile.shuffle()
        game.sanctuaryDrawPile.shuffle()

        refillRegionTable()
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
     * - Der aktuelle Spielzustand wurde im Undo-Stack gespeichert.
     * - Der redoStack wurde geleert (da neue Aktion ausgeführt wurde).
     *
     * @throws IllegalStateException wenn kein Spiel läuft.
     * @throws IllegalStateException wenn das Spiel nicht im Hotseat-Modus ist.
     */
    fun saveUndo() {
        val game = checkNotNull(rootService.currentGame) { "Cannot save undo: No game is running" }
        require(game.hotSeat) { "Cannot save undo: Undo is only available in Hotseat mode" }

        val playersCopy = mutableListOf<Player>()
        for (player in game.players) {
            val playerCopy = Player(player.name, player.playerType)

            playerCopy.score = player.score
            playerCopy.oldDiscoveryTime = player.oldDiscoveryTime
            playerCopy.playedDiscoveryTime = player.playedDiscoveryTime
            playerCopy.playedRegionCard = player.playedRegionCard
            playerCopy.chosenSanctuary = player.chosenSanctuary
            playerCopy.chosenRegionCard = player.chosenRegionCard

            for (sanctuary in player.sanctuaryPile) playerCopy.sanctuaryPile.add(sanctuary)
            for (sanctuary in player.sanctuaryChoice) playerCopy.sanctuaryChoice.add(sanctuary)
            for (region in player.regionPile) playerCopy.regionPile.add(region)
            for (card in player.playerHand) playerCopy.playerHand.add(card)
            for ((key, value) in player.collectionArray) playerCopy.collectionArray[key] = value

            playersCopy.add(playerCopy)
        }

        val snapshot = Game(
            players = playersCopy,
            hotSeat = game.hotSeat,
            advancedMode = game.advancedMode,
            randomOrder = game.randomOrder
        )

        snapshot.currentPlayer = game.currentPlayer
        snapshot.roundCounter = game.roundCounter

        for (index in game.playOrder) snapshot.playOrder.add(index)
        for (region in game.regionDrawPile) snapshot.regionDrawPile.add(region)
        for (sanctuary in game.sanctuaryDrawPile) snapshot.sanctuaryDrawPile.add(sanctuary)
        for (region in game.regionChoice) snapshot.regionChoice.add(region)

        game.undoStack.add(snapshot)
        game.redoStack.clear()
    }
}