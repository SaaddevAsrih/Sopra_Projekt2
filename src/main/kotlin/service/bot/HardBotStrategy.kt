package service.bot

import entity.Color
import entity.Game
import entity.Player
import entity.RegionCard
import entity.TaskRequirement
import entity.Wonder
import kotlinx.serialization.json.Json
import kotlin.collections.set

/**
 * object for the bot with good choices
 */
object HardBotStrategy : BotStrategy {


    /**
     * Creates a deep copy of the game, where we can simulate games.
     *
     * @param game to copy.
     * @param format configuration for json.
     * @return the copied game.
     */
    private fun createCopyOfGame(game: Game, format: Json) : Game{
        val toCopy = format.encodeToString(Game.serializer(), game)

        return format.decodeFromString(Game.serializer(), toCopy)
    }

    /**
     * Calculates the best [entity.SanctuaryCard] from the player's [entity.Player.sanctuaryChoice]
     * and uses it to invoke [service.PlayerActionService.chooseSanctuary].
     *
     * @param game The current Game
     * @param format configuration for json.
     * @return The random card's index
     */
    override fun calculateChoiceSanctuary(game: Game,format: Json): Int {
        val currentPlayer = game.players[game.currentPlayer]
        val sanctuaryIndices = currentPlayer.sanctuaryChoice.indices
        val playerIndex = game.currentPlayer

        var bestScore = 0
        var bestIndex = 0

        for(index in sanctuaryIndices){
            var score = 0

            repeat(100){
                val copy = createCopyOfGame(game, format)

                chooseSanctuarySim(copy, index, format)

                simulateWithEasyBot(copy,format)

                score += copy.players[playerIndex].score
            }

            val avg = score/100

            if(avg > bestScore){
                bestScore = avg
                bestIndex = index
            }

        }
        return bestIndex
    }

    /**
     * Calculates the best [entity.RegionCard] from the games's [Game.regionChoice]
     * and uses it to invoke [service.PlayerActionService.chooseRegionFromTable].
     *
     * @param game The current Game
     * @param format configuration for json.
     * @return The random card's index
     */
    override fun calculateChoiceRegionFromTable(game: Game,format: Json): Int {
        val regionIndices = game.regionChoice.indices
        val playerIndex = game.currentPlayer

        var bestScore = 0
        var bestIndex = 0

        for(index in regionIndices){
            var score = 0

            repeat(100){
                val copy = createCopyOfGame(game, format)

                chooseRegionTableSim(copy, index, format)

                simulateWithEasyBot(copy,format)

                score += copy.players[playerIndex].score
            }

            val avg = score/100

            if(avg > bestScore){
                bestScore = avg
                bestIndex = index
            }

        }
        return bestIndex
    }


    /**
     * Calculates the best [entity.RegionCard] from the players's [entity.Player.playerHand]
     * and uses it to invoke [service.PlayerActionService.playRegionFromHand].
     *
     * @param game The current Game
     * @param format configuration for json.
     * @return The random card's index
     */
    override fun calculateChoiceRegionFromHand(game: Game, format: Json): Int {
        val currentPlayer = game.players[game.currentPlayer]
        val handIndices = currentPlayer.playerHand.indices
        val playerIndex = game.currentPlayer

        var bestScore = 0
        var bestIndex = 0

        for(index in handIndices){
            var score = 0

            repeat(100){
                val copy = createCopyOfGame(game, format)

                chooseRegionHandSim(copy, index, format)

                simulateWithEasyBot(copy,format)

                score += copy.players[playerIndex].score
            }

            val avg = score/100

            if(avg > bestScore){
                bestScore = avg
                bestIndex = index
            }

        }

        return bestIndex
    }

    private fun simulateWithEasyBot(game: Game, format: Json){

        while (game.roundCounter < 8){
            val sanctuaryIndex = EasyBotStrategy.calculateChoiceSanctuary(game, format)
            val regionFromHandIndex = EasyBotStrategy.calculateChoiceRegionFromHand(game, format)
            val regionFromTable = EasyBotStrategy.calculateChoiceRegionFromTable(game,format)


        }
    }

    private fun chooseSanctuarySim(game: Game, index: Int, format: Json ){
        val currentPlayer = game.players[game.currentPlayer]
        val cardToPlay = currentPlayer.sanctuaryChoice[index]

        currentPlayer.sanctuaryPile.add(cardToPlay)

        currentPlayer.sanctuaryChoice.removeAt(index)
        game.sanctuaryDrawPile.addAll(currentPlayer.sanctuaryChoice)
        currentPlayer.sanctuaryChoice.clear()

        currentPlayer.chosenSanctuary = true

        if(currentPlayer == game.players.last()){
            nextRoundSim(game)
        }
        else {
            nextPlayerSim(game)
            drawSanctuarySim(game,format)
        }
    }

    private fun chooseRegionHandSim(game: Game, index: Int, format: Json ){
        val currentPlayer = game.players[game.currentPlayer]

        val cardToPlay = currentPlayer.playerHand[index]
        currentPlayer.playerHand.removeAt(index)
        currentPlayer.regionPile.add(cardToPlay)

        currentPlayer.playedRegionCard = true
        currentPlayer.playedDiscoveryTime = cardToPlay.explorationTime

        var everyPlayerPlayed = true
        for (player in game.players) {
            if (!player.playedRegionCard) {
                everyPlayerPlayed = false
            }
        }

        if (everyPlayerPlayed) {
            determinePlayerOrderSim(game)
            nextPlayerSim(game)
            drawSanctuarySim(game, format)
        }
        else{
            nextPlayerSim(game)
        }

    }

    private fun chooseRegionTableSim(game: Game, index: Int, format: Json ){
        val currentPlayer = game.players[game.currentPlayer]

        val cardToChoose = game.regionChoice.removeAt(index)
        currentPlayer.playerHand.add(cardToChoose)
        currentPlayer.chosenRegionCard = true

        if (game.players.last() == currentPlayer) {
            nextRoundSim(game)
        }

        else {
            nextPlayerSim(game)
            drawSanctuarySim(game,format)
        }

    }

    private fun nextPlayerSim(game: Game){
        game.currentPlayer = (game.currentPlayer + 1) % game.players.size
    }

    private fun nextRoundSim(game: Game){

        if (game.roundCounter >= 8) {
            endGameSim(game)
            return
        }

        game.roundCounter++

        for (player in game.players) {
            player.chosenRegionCard = false
            player.chosenSanctuary = false
            player.playedRegionCard = false
        }

        refillRegionTableSim(game)

        game.currentPlayer = 0
    }

    private fun drawSanctuarySim(game: Game,format: Json){
        val currentPlayer = game.players[game.currentPlayer]

        if (currentPlayer.playedDiscoveryTime > currentPlayer.oldDiscoveryTime) {

            var cardsToDraw = 1

            cardsToDraw += currentPlayer.regionPile.count { it.clue }
            cardsToDraw += currentPlayer.sanctuaryPile.count { it.clue }

            repeat(cardsToDraw) {
                if (game.sanctuaryDrawPile.isNotEmpty()) {
                    val card = game.sanctuaryDrawPile.removeFirst()
                    currentPlayer.sanctuaryChoice.add(card)
                }
            }
        }

        //  if the player is a bot:
        // if sanctuary choice not empty
        if (!currentPlayer.sanctuaryChoice.isEmpty()) {
            val sanctuaryIndex = EasyBotStrategy.calculateChoiceSanctuary(game,format)
            chooseSanctuarySim(game, sanctuaryIndex, format)
        }
        // if sanctuary choice empty and not last round
        else if (game.roundCounter < 8) {
            val regionFromTable = EasyBotStrategy.calculateChoiceRegionFromTable(game,format)
            chooseRegionTableSim(game, regionFromTable, format)
        }
        // if the last round
        else {
            if (game.players.last() == currentPlayer) {
                nextRoundSim(game)
            } else {
                nextPlayerSim(game)
                drawSanctuarySim(game, format)
            }
        }
    }

    private fun endGameSim(game: Game){
        calculatePointsSim(game)
    }

    private fun determinePlayerOrderSim(game: Game){

        val playOrder = game.playOrder
        playOrder.clear()

        if (game.roundCounter > 1) {

            playOrder.addAll(
                game.players.withIndex()
                    .sortedByDescending { it.value.playedDiscoveryTime }
                    .map { it.index }
            )
        } else {
            playOrder.addAll(0 until game.players.size)
            if (game.randomOrder) {
                playOrder.shuffle()
            }
        }
    }

    private fun refillRegionTableSim(game: Game){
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

    private fun calculatePointsSim(game: Game){

        for (player in game.players) {
            var totalScore = 0

            //create list of already evaluated regions
            val evaluatedRegions = mutableListOf<RegionCard>()

            // score regions right to left
            val regionsReversed = player.regionPile.reversed()
            for (region in regionsReversed) {
                // update collectionArray
                updateCollectionArraySim(player, evaluatedRegions)

                // check if requirements are met
                if (checkRequirementsSim(region, player)) {
                    totalScore += region.questScore
                }
                // add region to evaluatedRegions
                evaluatedRegions.add(region)
            }
            // update collectionArray with ALL regions for sanctuary scoring
            updateCollectionArraySim(player, player.regionPile)

            // score all sanctuaries
            for (sanctuary in player.sanctuaryPile) {
                totalScore += sanctuary.questScore
            }

            player.score = totalScore
        }
    }

    private fun updateCollectionArraySim(player: Player, evaluatedRegions: List<RegionCard>){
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

        // count evaluated regions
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

        // count sanctuaries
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

    private fun checkRequirementsSim(card: RegionCard, player: Player): Boolean{
        // no requirements -> return points
        if (card.requirementsWonder.isEmpty() &&
            card.requirementsColor.isEmpty() &&
            !card.requirementsNight &&
            !card.requirementsClue &&
            !card.requirementsQuartet
        ) {
            return true
        }

        // check for Wonder-Requirements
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

        // check Color-Requirements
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

        // check Night-Requirement
        if (card.requirementsNight) {
            val nightCount = player.collectionArray[TaskRequirement.NIGHT]
            if (nightCount == 0) {
                return false
            }
        }

        // check Clue-Requirement
        if (card.requirementsClue) {
            val clueCount = player.collectionArray[TaskRequirement.CLUE]
            if (clueCount == 0) {
                return false
            }
        }

        // check Quartet-Requirement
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
}