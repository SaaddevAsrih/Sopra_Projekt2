package service.bot

import entity.PlayerType
import service.AbstractRefreshingService
import service.RootService

/**
 * [BotService] picks the next move for the playing bot
 *
 * @property playerActionService The active [service.PlayerActionService]
 * @property format is the configuration for the Json, to create a deep copy of the game.
 * @param rootService is the [service.RootService] to which the class is connected.
 */
class BotService(private val rootService: RootService): AbstractRefreshingService() {
    private val playerActionService = rootService.playerActionService
    private val format = rootService.playerActionService.format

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
                    strategy.calculateChoiceRegionFromHand(game,format)
                )

            !currentPlayer.chosenSanctuary ->
                playerActionService.chooseSanctuary(
                    strategy.calculateChoiceSanctuary(game,format)
                )

            !currentPlayer.chosenRegionCard ->
                playerActionService.chooseRegionFromTable(
                    strategy.calculateChoiceRegionFromTable(game,format)
                )
        }
    }
}