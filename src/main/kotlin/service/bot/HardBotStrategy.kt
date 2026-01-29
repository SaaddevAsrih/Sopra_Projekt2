package service.bot

import entity.Color
import entity.Game
import entity.Player
import entity.RegionCard
import entity.SanctuaryCard
import entity.Wonder

/**
 * A tournament bot implementation
 */
object HardBotStrategy : BotStrategy {

    /**
     * Calculates 2 cards that should be discarded in advanced mode.
     *
     * It calculates the score for each card in the player hand and chooses the worst 2.
     *
     *      * Score is influenced by:
     *      * - the amount of clues;
     *      * - the chances that the card that is played will have its requirements fulfilled.
     *
     * @param game The current Game
     * @return The chosen card's indices
     *
     */
    override fun calculateDiscardStartingHandCards(game: Game): List<Int> {
        val player = game.players[game.currentPlayer]
        val hand = player.playerHand

        var worstCardIndex1 = 0
        var worstCardIndex2 = 0
        var worstScore = Double.MAX_VALUE

        //decide how much weight the card would get and choose the min one
        for (firstIndex in hand.indices) {
                val card = hand[firstIndex]
                var currentScore = 0.0

                // weight for clue without sanctuary discovery ()
                if (card.clue && game.roundCounter < 8) currentScore += 2.0

                val handSymbols = countSymbolsInHand(hand)

                val roundWeight = 1.0

                //calculate if hand will be able to fulfill the card that is about to be played
                val futureCollection = SimCollection()

                addWeightedSymbols(futureCollection, handSymbols, roundWeight)

                if (checkPrerequisitesSimulated(card, futureCollection)) {
                    currentScore += checkRequirementsSimulated(card, futureCollection) * card.questScore.toDouble()
                } else {
                    currentScore += (card.questScore * 0.1)
                }
                // bestrafung
                currentScore -= (card.explorationTime * 0.4)

                if (currentScore < worstScore) {
                    worstScore = currentScore
                    worstCardIndex1 = firstIndex
                }
        }

        //decide how much weight the card would get and choose the min one
        for (secondIndex in hand.indices) {
            if(secondIndex == worstCardIndex1) {continue}
            val card = hand[secondIndex]
            var currentScore = 0.0

            // weight for clue without sanctuary discovery ()
            if (card.clue && game.roundCounter < 8) currentScore += 2.0

            val handWithoutFirstCard = hand.toMutableList()
            handWithoutFirstCard.removeAt(worstCardIndex1)

            val handSymbols = countSymbolsInHand(handWithoutFirstCard)

            val roundWeight = 1.0

            //calculate if hand will be able to fulfill the card that is about to be played
            val futureCollection = SimCollection()

            addWeightedSymbols(futureCollection, handSymbols, roundWeight)

            if (checkPrerequisitesSimulated(card, futureCollection)) {
                currentScore += checkRequirementsSimulated(card, futureCollection) * card.questScore.toDouble()
            } else {
                currentScore += (card.questScore * 0.1)
            }
            // bestrafung
            currentScore -= (card.explorationTime * 0.4)

            if (currentScore < worstScore) {
                worstScore = currentScore
                worstCardIndex2 = secondIndex
            }
        }



        val worstCardsList = mutableListOf<Int>(worstCardIndex1, worstCardIndex2)
        return worstCardsList
    }

    /**
     * Calculates the best [entity.SanctuaryCard] from the player's [entity.Player.sanctuaryChoice]
     *
     * It calculates the score for each card in the player hand and chooses the best one.
     *
     * Score is influenced by:
     * - the amount of clues;
     * - how many new cards' prerequisites and requirements are fulfilled
     * - the chances that the card that is played will have its requirements fulfilled
     *
     * @param game The current Game
     * @return The chosen card's index
     */
    override fun calculateChoiceSanctuary(game: Game): Int {
        val player = game.players[game.currentPlayer]
        val hand = player.playerHand
        val choiceSanctuary = player.sanctuaryChoice

        var bestCardIndex = 0
        var bestScore = -Double.MAX_VALUE

        //decide how much weight the card would get and choose the max one
        for (i in choiceSanctuary.indices) {
            val card = choiceSanctuary[i]
            var currentScore = 0.0

            // weights for triggering sanctuary
            var sancVal = 0.0
            val existingClues = countClues(player)
            sancVal += (existingClues * 0.5)

            currentScore += sancVal

            // weight for clue
            if (card.clue && game.roundCounter < 8) currentScore += 1.0


            // weight for fulfilling the prerequisites and requirements for cards from region pile
            currentScore += pointsForOldTasks(game, card)

            val secureCollection = countCollectionOnlySanctuaries(player)
            val handSymbols = countSymbolsInHand(hand) // dont exclude

            val roundWeight = when(game.roundCounter) {
                in 1..6 -> 1.0
                7 -> 0.5
                8 -> 0.0
                else -> 0.0
            }

            //calculate if sanctuaries and hand will be able to fulfill the card that is about to be played
            val futureCollection = secureCollection.copy()
            if (roundWeight > 0) {
                addWeightedSymbols(futureCollection, handSymbols, roundWeight)
            }

            val checkRequirements = checkRequirementsSimulated(card, futureCollection)
            if (checkRequirements > 0) {
                currentScore += checkRequirements * card.questScore.toDouble()
            } else {
                currentScore += (card.questScore * 0.1)
            }

            if (currentScore > bestScore) {
                bestScore = currentScore
                bestCardIndex = i
            }
        }

        return bestCardIndex
    }

    /**
     * Calculates the best [entity.RegionCard] from the games's [Game.regionChoice]
     *
     * It calculates the score for each card on the table and chooses the best one.
     *
     * Score is influenced by:
     * - the amount of clues;
     * - whether the card triggers a sanctuary card;
     * - how many new cards' prerequisites and requirements are fulfilled
     * - the chances that the card that is played will have its prerequisites and requirements fulfilled
     *
     * @param game The current Game
     * @return The index of best card
     */
    override fun calculateChoiceRegionFromTable(game: Game): Int {
        val currentPlayer = game.players[game.currentPlayer]
        val table = game.regionChoice

        var bestIndex = 0
        var bestScore = -Double.MAX_VALUE

        val sanctuaryThreshold = currentPlayer.oldDiscoveryTime


        for(i in table.indices){
            val card = table[i]
            var currentScore = 0.0

            val triggersSanctuary = card.explorationTime > sanctuaryThreshold

            // weights for triggering sanctuary
            if (triggersSanctuary) {
                var sancVal = 3.0
                if (card.clue) {
                    sancVal += 1.0
                }

                val existingClues = countClues(currentPlayer)
                sancVal += (existingClues * 0.3)

                currentScore += sancVal
            } else {
                // weight for clue without sanctuary discovery ()
                if (card.clue && game.roundCounter < 8) currentScore += 0.4
            }

            // weight for fulfilling the prerequisites and requirements for cards from region pile
            currentScore += pointsForOldTasks(card, currentPlayer)


            val currentPlayOrder = game.playOrder
            val currentPlayerId = game.currentPlayer
            val currentIndexInPlayOrder = currentPlayOrder.indexOf(currentPlayerId)
            val nextIndexInPlayOrder = (currentIndexInPlayOrder + 1) % currentPlayOrder.size

            // weight for how good the card is for the next player
            if(nextIndexInPlayOrder != 0){
                val nextPlayer = game.players[nextIndexInPlayOrder]
                currentScore += 0.2 * pointsForOldTasks(card, nextPlayer)
            }


            val secureCollection = countCollectionOnlySanctuaries(currentPlayer)
            val handSymbols = countSymbolsInHand(currentPlayer.playerHand)

            val handWeight = when(game.roundCounter) {
                in 1..6 -> 1.0
                7 -> 0.5
                8 -> 0.0
                else -> 0.0
            }

            //calculate if sanctuaries and hand will be able to fulfill the card that is about to be chosen
            val futureCollection = secureCollection.copy()
            if (handWeight > 0) {
                addWeightedSymbols(futureCollection, handSymbols, handWeight)
            }

            if (checkPrerequisitesSimulated(card, futureCollection)) {
                currentScore += card.questScore.toDouble() * 0.5
            } else {
                currentScore += (card.questScore * 0.05)
            }

            // weniger bestrafung, weil nicht direkt gespielt wird
            currentScore -= (card.explorationTime * 0.05)

            if (currentScore > bestScore) {
                bestScore = currentScore
                bestIndex = i
            }
        }
        return bestIndex

    }

    /**
     * Calculates the best [entity.RegionCard] from the players' [entity.Player.playerHand].
     *
     * It calculates the score for each card in the player hand and chooses the best one.
     *
     *  Score is influenced by:
     *     - the amount of clues;
     *     - whether the card triggers a sanctuary card;
     *     - how many new cards' prerequisites and requirements are fulfilled
     *     - the chances that the card that is played will have its prerequisites and requirements fulfilled
     *
     * @param game The current Game
     * @return The chosen card's index
     *
     * @param game The current Game
     * @return The random card's index
     */
    override fun calculateChoiceRegionFromHand(game: Game): Int {
        val player = game.players[game.currentPlayer]
        val hand = player.playerHand

        var bestCardIndex = 0
        var bestScore = -Double.MAX_VALUE

        val sanctuaryThreshold = player.oldDiscoveryTime

        //decide how much weight the card would get and choose the max one
        for (i in hand.indices) {
            val card = hand[i]
            var currentScore = 0.0

            val triggersSanctuary = card.explorationTime > sanctuaryThreshold

            // weights for triggering sanctuary
            if (triggersSanctuary) {
                var sancVal = 5.0
                if (card.clue) {
                    sancVal += 2.0
                }

                val existingClues = countClues(player)
                sancVal += (existingClues * 0.5)

                currentScore += sancVal
            } else {
                // weight for clue without sanctuary discovery ()
                if (card.clue && game.roundCounter < 8) currentScore += 1.0
            }

            // weight for fulfilling the prerequisites and requirements for cards from region pile
            val currentPlayer = game.players[game.currentPlayer]
            currentScore += pointsForOldTasks(card, currentPlayer)

            val secureCollection = countCollectionOnlySanctuaries(player)
            val handSymbols = countSymbolsInHand(hand)

            val roundWeight = when(game.roundCounter) {
                in 1..6 -> 1.0
                7 -> 0.5
                8 -> 0.0
                else -> 0.0
            }

            //calculate if sanctuaries and hand will be able to fulfill the card that is about to be played
            val futureCollection = secureCollection.copy()
            if (roundWeight > 0) {
                addWeightedSymbols(futureCollection, handSymbols, roundWeight)
            }

            if (checkPrerequisitesSimulated(card, futureCollection)) {
                currentScore += checkRequirementsSimulated(card, futureCollection) * card.questScore.toDouble()
            } else {
                currentScore += (card.questScore * 0.1)
            }
            // bestrafung
            currentScore -= (card.explorationTime * 0.3)

            if (currentScore > bestScore) {
                bestScore = currentScore
                bestCardIndex = i
            }
        }

        return bestCardIndex
    }

    private fun pointsForOldTasks(card : RegionCard, player : Player) : Double {
        var currentScore = 0.0

        val newSymbols = getSymbolsFromCard(card)

        // weight for fulfilling the prerequisites and requirements for cards from region pile
        for (ind in  player.regionPile.size - 1 downTo 0) {
            val oldCard = player.regionPile[ind]
            val simulatedCollection = countCollection(player, ind)

            currentScore += pointsForOldRegionTasks(oldCard, simulatedCollection, newSymbols)
        }

        // weight for fulfilling the requirements for cards from sanctuary pile
        for(sanctuaryCard in player.sanctuaryPile) {
            val simulatedCollection = countCollection(player, 0) // all region cards
            currentScore += pointsForOldSanctuaryTasks(sanctuaryCard, simulatedCollection, newSymbols)
        }
        return currentScore
    }

    private fun pointsForOldTasks(game: Game, card : SanctuaryCard) : Double {
        val player = game.players[game.currentPlayer]
        var currentScore = 0.0

        val newSymbols = getSymbolsFromCard(card)

        // weight for fulfilling the prerequisites and requirements for cards from region pile
        for (ind in  player.regionPile.size - 1 downTo 0) {
            val oldCard = player.regionPile[ind]
            val simulatedCollection = countCollection(player, ind)
            currentScore += pointsForOldRegionTasks(oldCard, simulatedCollection, newSymbols)
        }

        // weight for fulfilling the requirements for cards from sanctuary pile
        for(sanctuaryCard in player.sanctuaryPile) {
            val simulatedCollection = countCollection(player, 0) // all region cards
            currentScore += pointsForOldSanctuaryTasks(sanctuaryCard, simulatedCollection, newSymbols)
        }

        return currentScore
    }

    private fun pointsForOldRegionTasks(oldCard: RegionCard, simulatedCollection: SimCollection,
                                        newSymbols: SimCollection) : Double{

        val metRequirements = checkRequirementsSimulated(oldCard, simulatedCollection)

        addSymbolsToCollection(simulatedCollection, newSymbols)

        val wouldBeMetPrerequisites = checkPrerequisitesSimulated(oldCard, simulatedCollection)
        val wouldBeMetRequirements = checkRequirementsSimulated(oldCard, simulatedCollection)
        var currentScore = 0.0

        if (wouldBeMetPrerequisites && wouldBeMetRequirements > metRequirements) {
            currentScore += (wouldBeMetRequirements - metRequirements)* oldCard.questScore.toDouble()
        }
        else if (!wouldBeMetPrerequisites) {
            val helpForPrerequisites = doesCardHelpForPrerequisites(oldCard, newSymbols)
            val helpForRequirements = doesCardHelpForRequirements(oldCard, newSymbols)

            if (helpForPrerequisites || helpForRequirements) {
                val partialBonus = oldCard.questScore * 0.20
                currentScore += maxOf(1.0, partialBonus)
            }
        }
        else {
            val helpForRequirements = doesCardHelpForRequirements(oldCard, newSymbols)

            if ( helpForRequirements) {
                val partialBonus = oldCard.questScore * 0.20
                currentScore += maxOf(3.0, partialBonus)
            }
        }
        return currentScore
    }

    private fun pointsForOldSanctuaryTasks(oldCard: SanctuaryCard, simulatedCollection: SimCollection,
                                        newSymbols: SimCollection) : Double{

        val metRequirements = checkRequirementsSimulated(oldCard, simulatedCollection)

        addSymbolsToCollection(simulatedCollection, newSymbols)

        val wouldBeMetRequirements = checkRequirementsSimulated(oldCard, simulatedCollection)
        var currentScore = 0.0

        if (wouldBeMetRequirements > metRequirements) {
            currentScore += (wouldBeMetRequirements-metRequirements) * oldCard.questScore.toDouble()
        } else {
            val helpForRequirements = doesCardHelpForRequirements(oldCard, newSymbols)

            if (helpForRequirements) {
                val partialBonus = oldCard.questScore * 0.20
                currentScore += maxOf(1.0, partialBonus)
            }
        }
        return currentScore
    }




    /**
     * A data class that stores the general info about the resources a player has.
     *
     * @property mineral amount of minerals
     * @param mineral amount of minerals
     *
     * @property plant amount of plants
     * @param plant amount of plants
     *
     * @property animal amount of animals
     * @param animal amount of animals
     *
     * @property red amount of reds
     * @param red amount of reds
     *
     * @property blue amount of blues
     * @param blue amount of blues
     *
     * @property yellow amount of yellows
     * @param yellow amount of yellows
     *
     * @property night amount of nights
     * @param night amount of nights
     *
     * @property clue amount of clues
     * @param clue amount of clues
     */

    data class SimCollection(
        var mineral: Int = 0, var animal: Int = 0, var plant: Int = 0,
        var red: Int = 0, var blue: Int = 0, var yellow: Int = 0, var green: Int = 0,
        var night: Int = 0, var clue: Int = 0
    )

    private fun getSymbolsFromCard(card: RegionCard): SimCollection {
        val simCollection = SimCollection()
        when (card.wonder) {
            Wonder.MINERAL -> simCollection.mineral = 1
            Wonder.ANIMAL -> simCollection.animal = 1
            Wonder.PLANT -> simCollection.plant = 1
            else -> {}
        }
        when (card.color) {
            Color.RED -> simCollection.red = 1
            Color.BLUE -> simCollection.blue = 1
            Color.YELLOW -> simCollection.yellow = 1
            Color.GREEN -> simCollection.green = 1
            else -> {}
        }
        if (card.night) simCollection.night = 1
        if (card.clue) simCollection.clue = 1

        return simCollection
    }

    private fun getSymbolsFromCard(card: SanctuaryCard): SimCollection {
        val simCollection = SimCollection()
        when (card.wonder) {
            Wonder.MINERAL -> simCollection.mineral = 1
            Wonder.ANIMAL -> simCollection.animal = 1
            Wonder.PLANT -> simCollection.plant = 1
            else -> {}
        }
        when (card.color) {
            Color.RED -> simCollection.red = 1
            Color.BLUE -> simCollection.blue = 1
            Color.YELLOW -> simCollection.yellow = 1
            Color.GREEN -> simCollection.green = 1
            else -> {}
        }
        if (card.night) simCollection.night = 1
        if (card.clue) simCollection.clue = 1

        return simCollection
    }

    private fun countCollection(player: Player, indexOfRegionCard: Int): SimCollection {
        val simCollection = SimCollection()
        val regionPile = player.regionPile
        // in scoring only the last cards matter
        for (index in  regionPile.size - 1 downTo indexOfRegionCard) {

            addSymbolsToCollection(simCollection, getSymbolsFromCard(regionPile[index]))

            val sanctuaryCollection = countCollectionOnlySanctuaries(player)
            addSymbolsToCollection(simCollection, sanctuaryCollection)
        }
        return simCollection
    }

    private fun countCollectionOnlySanctuaries(player: Player): SimCollection {
        val simCollection = SimCollection()
        for (sanctuaryCard in player.sanctuaryPile) {

            when(sanctuaryCard.wonder) {
                Wonder.MINERAL->simCollection.mineral++
                Wonder.ANIMAL->simCollection.animal++
                Wonder.PLANT->simCollection.plant++
                else->{} }

            when(sanctuaryCard.color) { Color.RED->simCollection.red++
                Color.BLUE->simCollection.blue++
                Color.YELLOW->simCollection.yellow++
                Color.GREEN->simCollection.green++
                else->{} }

            if(sanctuaryCard.night) simCollection.night++
            if(sanctuaryCard.clue) simCollection.clue++
        }
        return simCollection
    }

    private fun countSymbolsInHand(hand: List<RegionCard>): SimCollection {
        val simCollection = SimCollection()
        for (i in hand.indices) {
            addSymbolsToCollection(simCollection, getSymbolsFromCard(hand[i]))
        }
        return simCollection
    }

    private fun addSymbolsToCollection(target: SimCollection, source: SimCollection) {
        target.mineral += source.mineral
        target.animal += source.animal
        target.plant += source.plant
        target.red += source.red
        target.blue += source.blue
        target.yellow += source.yellow
        target.green += source.green
        target.night += source.night
        target.clue += source.clue
    }

    private fun addWeightedSymbols(target: SimCollection, source: SimCollection, weight: Double) {
        target.mineral += (source.mineral * weight).toInt()
        target.animal += (source.animal * weight).toInt()
        target.plant += (source.plant * weight).toInt()
        target.red += (source.red * weight).toInt()
        target.blue += (source.blue * weight).toInt()
        target.yellow += (source.yellow * weight).toInt()
        target.green += (source.green * weight).toInt()
        target.night += (source.night * weight).toInt()
        target.clue += (source.clue * weight).toInt()
    }

    private fun countClues(player: Player): Int {
        var count = 0
        player.regionPile.forEach { if(it.clue) count++ }
        player.sanctuaryPile.forEach { if(it.clue) count++ }
        return count
    }

    private fun checkPrerequisitesSimulated(card: RegionCard, pool: SimCollection): Boolean {

        val neededMineral = card.prerequisite.count { it == Wonder.MINERAL }
        val neededAnimal = card.prerequisite.count { it == Wonder.ANIMAL }
        val neededPlant = card.prerequisite.count { it == Wonder.PLANT }

        if (pool.mineral < neededMineral) return false
        if (pool.animal < neededAnimal) return false
        if (pool.plant < neededPlant) return false

        return true
    }

    private fun checkRequirementsSimulated(card: RegionCard, pool: SimCollection): Int {
        val pool = pool.copy()
        val iterations = 10
        return checkWonderAndSymbolRequirements(card, pool, iterations) +
                checkColorRequirements(card, pool, iterations)
    }

    private fun checkWonderAndSymbolRequirements(card: RegionCard, pool: SimCollection, iterations : Int): Int {

        if (iterations <= 0) return 0

        val neededMineral = card.requirementsWonder.count { it == Wonder.MINERAL }
        val neededAnimal = card.requirementsWonder.count { it == Wonder.ANIMAL }
        val neededPlant = card.requirementsWonder.count { it == Wonder.PLANT }

        if (pool.mineral >= neededMineral && neededMineral > 0) {
            pool.mineral -= 1
            return 1 + checkWonderAndSymbolRequirements(card, pool, iterations - 1)
        }

        if (pool.animal >= neededAnimal && neededAnimal > 0) {
            pool.animal -= 1
            return 1 + checkWonderAndSymbolRequirements(card, pool, iterations - 1)
        }

        if (pool.plant >= neededPlant && neededPlant > 0) {
            pool.plant -= 1
            return 1 + checkWonderAndSymbolRequirements(card, pool, iterations - 1)
        }

        if (card.requirementsNight && pool.night >= 1) {
            pool.night -= 1
            return 1 + checkWonderAndSymbolRequirements(card, pool, iterations - 1)
        }

        if (card.requirementsClue && pool.clue >= 1) {
            pool.clue -= 1
            return 1 + checkWonderAndSymbolRequirements(card, pool, iterations - 1)
        }

        return 0
    }

    private fun checkColorRequirements(card: RegionCard, pool: SimCollection, iterations: Int): Int {
        return checkColorRecursiveQuartet(card, pool, iterations) + checkColorRecursiveNoQuartet(card, pool,iterations)


    }

    private fun checkColorRecursiveNoQuartet(card: RegionCard, pool: SimCollection, iterations: Int) : Int{

        if (iterations <= 0) return 0

        val neededRed = card.requirementsColor.count { it == Color.RED }
        val neededBlue = card.requirementsColor.count { it == Color.BLUE }
        val neededYellow = card.requirementsColor.count { it == Color.YELLOW }
        val neededGreen = card.requirementsColor.count { it == Color.GREEN }

        if(card.requirementsQuartet == false) {
            if (pool.red >= neededRed && neededRed > 0) {
                pool.red -= 1
                return 1 + checkColorRecursiveNoQuartet(card, pool, iterations - 1)
            }
            if (pool.blue >= neededBlue && neededBlue > 0) {
                pool.blue -= 1
                return 1 + checkColorRecursiveNoQuartet(card, pool, iterations - 1)
            }
            if (pool.yellow >= neededYellow && neededYellow > 0) {
                pool.yellow -= 1
                return 1 + checkColorRecursiveNoQuartet(card, pool, iterations - 1)
            }
            if (pool.green >= neededGreen && neededGreen > 0) {
                pool.green -= 1
                return 1 + checkColorRecursiveNoQuartet(card, pool, iterations - 1)
            }
        }
        return 0

    }

    private fun checkColorRecursiveQuartet(card: RegionCard, pool: SimCollection, iterations: Int) : Int{

        if (iterations <= 0) return 0

        val neededRed = card.requirementsColor.count { it == Color.RED }
        val neededBlue = card.requirementsColor.count { it == Color.BLUE }
        val neededYellow = card.requirementsColor.count { it == Color.YELLOW }
        val neededGreen = card.requirementsColor.count { it == Color.GREEN }

        if (card.requirementsQuartet && neededGreen > 0 && neededRed > 0) {
            if(pool.red >= neededRed && pool.blue >= neededBlue && neededBlue > 0) {
                if(pool.yellow >= neededYellow && pool.green >= neededGreen && neededYellow > 0) {
                    pool.red -= 1
                    pool.blue -= 1
                    pool.yellow -= 1
                    pool.green -= 1

                    return 1 + checkColorRecursiveQuartet(card, pool, iterations - 1)
                }
            }
        }
        return 0
    }


    private fun checkRequirementsSimulated(card: SanctuaryCard, pool: SimCollection): Int {
        val pool = pool.copy()
        val iterations = 10
        return checkWonderAndSymbolRequirements(card, pool, iterations) +
                checkColorRequirements(card, pool, iterations)
    }

    private fun checkWonderAndSymbolRequirements(card: SanctuaryCard, pool: SimCollection, iterations: Int): Int {


        if (iterations <= 0) return 0

        val neededMineral = card.requirementsWonder.count { it == Wonder.MINERAL }
        val neededAnimal = card.requirementsWonder.count { it == Wonder.ANIMAL }
        val neededPlant = card.requirementsWonder.count { it == Wonder.PLANT }

        if (pool.mineral >= neededMineral && neededMineral > 0) {
            pool.mineral -= 1
            return 1 + checkWonderAndSymbolRequirements(card, pool, iterations - 1)
        }

        if (pool.animal >= neededAnimal && neededAnimal > 0) {
            pool.animal -= 1
            return 1 + checkWonderAndSymbolRequirements(card, pool, iterations - 1)
        }

        if (pool.plant >= neededPlant && neededPlant > 0) {
            pool.plant -= 1
            return 1 + checkWonderAndSymbolRequirements(card, pool, iterations - 1)
        }

        if (card.requirementsNight && pool.night >= 1) {
            pool.night -= 1
            return 1 + checkWonderAndSymbolRequirements(card, pool, iterations - 1)
        }

        if (card.requirementsClue && pool.clue >= 1) {
            pool.clue -= 1
            return 1 + checkWonderAndSymbolRequirements(card, pool, iterations - 1)
        }

        return 0
    }

    private fun checkColorRequirements(card: SanctuaryCard, pool: SimCollection, iterations: Int): Int {
        return checkColorRecursiveQuartet(card, pool, iterations) + checkColorRecursiveNoQuartet(card, pool,iterations)


    }

    private fun checkColorRecursiveNoQuartet(card: SanctuaryCard, pool: SimCollection, iterations: Int) : Int{

        if (iterations <= 0) return 0

        val neededRed = card.requirementsColor.count { it == Color.RED }
        val neededBlue = card.requirementsColor.count { it == Color.BLUE }
        val neededYellow = card.requirementsColor.count { it == Color.YELLOW }
        val neededGreen = card.requirementsColor.count { it == Color.GREEN }

        if(card.requirementsQuartet == false) {
            if (pool.red >= neededRed && neededRed > 0) {
                pool.red -= 1
                return 1 + checkColorRecursiveNoQuartet(card, pool, iterations - 1)
            }
            if (pool.blue >= neededBlue && neededBlue > 0) {
                pool.blue -= 1
                return 1 + checkColorRecursiveNoQuartet(card, pool, iterations - 1)
            }
            if (pool.yellow >= neededYellow && neededYellow > 0) {
                pool.yellow -= 1
                return 1 + checkColorRecursiveNoQuartet(card, pool, iterations - 1)
            }
            if (pool.green >= neededGreen && neededGreen > 0) {
                pool.green -= 1
                return 1 + checkColorRecursiveNoQuartet(card, pool, iterations - 1)
            }
        }
        return 0

    }

    private fun checkColorRecursiveQuartet(card: SanctuaryCard, pool: SimCollection, iterations: Int) : Int{

        if (iterations <= 0) return 0

        val neededRed = card.requirementsColor.count { it == Color.RED }
        val neededBlue = card.requirementsColor.count { it == Color.BLUE }
        val neededYellow = card.requirementsColor.count { it == Color.YELLOW }
        val neededGreen = card.requirementsColor.count { it == Color.GREEN }

        if (card.requirementsQuartet && neededGreen > 0 && neededRed > 0) {
            if(pool.red >= neededRed && pool.blue >= neededBlue && neededBlue > 0) {
                if(pool.yellow >= neededYellow && pool.green >= neededGreen && neededYellow > 0) {
                    pool.red -= 1
                    pool.blue -= 1
                    pool.yellow -= 1
                    pool.green -= 1

                    return 1 + checkColorRecursiveQuartet(card, pool, iterations - 1)
                }
            }
        }
        return 0
    }

    private fun doesCardHelpForPrerequisites(card: RegionCard, newSym: SimCollection): Boolean {

        if (card.prerequisite.contains(Wonder.MINERAL) && newSym.mineral > 0) return true
        if (card.requirementsWonder.contains(Wonder.ANIMAL) && newSym.animal > 0) return true
        if (card.requirementsWonder.contains(Wonder.PLANT) && newSym.plant > 0) return true


        return false
    }

    private fun doesCardHelpForRequirements(card: SanctuaryCard, newSym: SimCollection): Boolean {
        return doesCardHelpWithWondersAndSymbols(card, newSym) || doesCardHelpWithColors(card, newSym)
    }

    private fun doesCardHelpWithWondersAndSymbols(card: SanctuaryCard, newSym: SimCollection): Boolean {
        if (card.requirementsNight && newSym.night > 0) return true
        if (card.requirementsClue && newSym.clue > 0) return true

        if (card.requirementsWonder.contains(Wonder.MINERAL) && newSym.mineral > 0) return true
        if (card.requirementsWonder.contains(Wonder.ANIMAL) && newSym.animal > 0) return true
        if (card.requirementsWonder.contains(Wonder.PLANT) && newSym.plant > 0) return true

        return false
    }

    private fun doesCardHelpWithColors(card: SanctuaryCard, newSym: SimCollection): Boolean {


        if (card.requirementsQuartet) {
            if (newSym.red > 0) return true
            if (newSym.blue > 0) return true
            if (newSym.yellow > 0) return true
            if (newSym.green > 0) return true
        }
        if (card.requirementsColor.contains(Color.RED) && newSym.red > 0) return true
        if (card.requirementsColor.contains(Color.BLUE) && newSym.blue > 0) return true
        if (card.requirementsColor.contains(Color.YELLOW) && newSym.yellow > 0) return true
        if (card.requirementsColor.contains(Color.GREEN) && newSym.green > 0) return true
        return false
    }

    private fun doesCardHelpForRequirements(card: RegionCard, newSym: SimCollection): Boolean {
        return doesCardHelpWithWondersAndSymbols(card, newSym) || doesCardHelpWithColors(card, newSym)
    }

    private fun doesCardHelpWithWondersAndSymbols(card: RegionCard, newSym: SimCollection): Boolean {
        if (card.requirementsNight && newSym.night > 0) return true
        if (card.requirementsClue && newSym.clue > 0) return true

        if (card.requirementsWonder.contains(Wonder.MINERAL) && newSym.mineral > 0) return true
        if (card.requirementsWonder.contains(Wonder.ANIMAL) && newSym.animal > 0) return true
        if (card.requirementsWonder.contains(Wonder.PLANT) && newSym.plant > 0) return true

        return false
    }

    private fun doesCardHelpWithColors(card: RegionCard, newSym: SimCollection): Boolean {


        if (card.requirementsQuartet) {
            if (newSym.red > 0) return true
            if (newSym.blue > 0) return true
            if (newSym.yellow > 0) return true
            if (newSym.green > 0) return true
        }
        if (card.requirementsColor.contains(Color.RED) && newSym.red > 0) return true
        if (card.requirementsColor.contains(Color.BLUE) && newSym.blue > 0) return true
        if (card.requirementsColor.contains(Color.YELLOW) && newSym.yellow > 0) return true
        if (card.requirementsColor.contains(Color.GREEN) && newSym.green > 0) return true
        return false
    }

}