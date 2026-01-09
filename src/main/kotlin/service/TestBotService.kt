package service

import entity.PlayerType

/**
 * [TestBotService] is the Service class of the Test Bot.
 *
 * @property rootService is the [RootService] to which the class is connected.
 * @param rootService is the [RootService] to which the class is connected.
 */

class TestBotService(private val rootService: RootService): AbstractRefreshingService() {

    private fun calculateChoiceSanctuary() {

    }

    private fun calculateChoiceRegionFromTable() {

    }

    /**
     * Calculates a random RegionCard to play from the hand and plays it
     * by invoking the [service.PlayerActionService.playRegionFromHand].
     */
    private fun calculateChoiceRegionFromHand() {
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