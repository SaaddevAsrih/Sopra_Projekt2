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
        val game = checkNotNull(rootService.currentGame) { "The game should not be null" }
        val currentPlayer = game.players[game.currentPlayer]

        val strategy : BotStrategy = when (currentPlayer.playerType){
            PlayerType.HARD_BOT -> HardBotStrategy
            PlayerType.EASY_BOT -> EasyBotStrategy
            else -> error("makeBotMove called for non-bot player")
        }

        when {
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