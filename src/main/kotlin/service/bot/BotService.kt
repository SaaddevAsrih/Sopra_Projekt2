package service.bot

import entity.PlayerType
import service.AbstractRefreshingService
import service.RootService

/**
 * [BotService] picks the next move for the playing bot
 *
 * @property playerActionService The active [service.PlayerActionService]
 * @param rootService is the [service.RootService] to which the class is connected.
 */
class BotService(private val rootService: RootService): AbstractRefreshingService() {
    private val playerActionService = rootService.playerActionService

    /**
     *  Picks the next bot move depending on the flags set in [entity.Player]
     */
    fun makeBotMove() {
        val game = rootService.currentGame ?: return
        val currentPlayer = game.players[game.currentPlayer]

        if (!currentPlayer.playerType.name.contains("BOT")) return
        println("BOT TURN: ${currentPlayer.name} type=${currentPlayer.playerType}")

        val strategy = when (currentPlayer.playerType) {
            PlayerType.EASY_BOT  -> EasyBotStrategy
            PlayerType.HARD_BOT  -> HardBotStrategy


            else -> return
        }

        when {
            game.advancedMode && currentPlayer.playerHand.size == 5 -> {
                    rootService.gameService.discardStartingHandCards(
                    strategy.calculateDiscardStartingHandCards(game))
                    rootService.gameService.nextPlayer()
                    return
                }
            !currentPlayer.playedRegionCard ->
                playerActionService.playRegionFromHand(
                    strategy.calculateChoiceRegionFromHand(game)
                )

            !currentPlayer.chosenSanctuary && currentPlayer.sanctuaryChoice.isNotEmpty() ->
                playerActionService.chooseSanctuary(
                    strategy.calculateChoiceSanctuary(game)
                )

            !currentPlayer.chosenRegionCard && game.roundCounter < 8 ->
                playerActionService.chooseRegionFromTable(
                    strategy.calculateChoiceRegionFromTable(game)
                )
        }
    }
}