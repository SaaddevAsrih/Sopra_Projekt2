package service

import entity.PlayerType

/**
 * [TestBotService] is the Service class of the Test Bot.
 *
 * @property rootService is the [RootService] to which the class is connected.
 * @param rootService is the [RootService] to which the class is connected.
 */

class TestBotService(private val rootService: RootService): AbstractRefreshingService() {

    fun calculateChoiceSanctuary() {

    }

    /**
     *  index für spielen der sanct von hand auswählen + spielen
     *  index für region zum aussuchen vom feld
     */
    fun playSanctuaryAndRegion(){
        val currentGame = rootService.currentGame
        checkNotNull(currentGame){"The game should not be null"}
        val currentPlayer = currentGame.players[currentGame.currentPlayer]

        check(currentPlayer.playerType == PlayerType.TEST_BOT){"The bot should be a test bot"}
        check(currentPlayer.playedRegionCard == true) {"The bot should have a played a region card " +
                "in this round."}

        val sancIndices = currentPlayer.sanctuaryChoice.indices
        val sancIndex = sancIndices.random()
        rootService.playerActionService.chooseSanctuary(sancIndex)

        val regIndices = currentGame.regionChoice.indices
        val regIndex = regIndices.random()
        rootService.playerActionService.chooseRegionFromTable(regIndex)

    }

    fun calculateChoiceRegionFromTable() {

    }

    /**
     * Calculates a random RegionCard to play from the hand and plays it
     * by invoking the [service.PlayerActionService.playRegionFromHand].
     */
     fun calculateChoiceRegionFromHand() {
        val currentGame = rootService.currentGame
        checkNotNull(currentGame){"The game should not be null"}

        val currentPlayer = currentGame.players[currentGame.currentPlayer]
        check(currentPlayer.playerType == PlayerType.TEST_BOT){"The bot should be a test bot"}
        check(currentPlayer.playedRegionCard == false) {"The bot should not have a played a region card " +
                "in this round."}

        val handIndices = currentPlayer.playerHand.indices
        val cardIndex = handIndices.random()

        rootService.playerActionService.playRegionFromHand(cardIndex)
    }

}