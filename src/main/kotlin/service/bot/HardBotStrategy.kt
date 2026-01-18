package service.bot

import entity.Game

/**
 * object for the bot with good choices
 */
object HardBotStrategy : BotStrategy {

    /**
     * Calculates the best [entity.SanctuaryCard] from the player's [entity.Player.sanctuaryChoice]
     * and uses it to invoke [service.PlayerActionService.chooseSanctuary].
     *
     * @param game The current Game
     * @return The random card's index
     */
    override fun calculateChoiceSanctuary(game: Game): Int {
        return -1
    }

    /**
     * Calculates the best [entity.RegionCard] from the games's [Game.regionChoice]
     * and uses it to invoke [service.PlayerActionService.chooseRegionFromTable].
     *
     * @param game The current Game
     * @return The random card's index
     */
    override fun calculateChoiceRegionFromTable(game: Game): Int {
        return -1
    }

    /**
     * Calculates the best [entity.RegionCard] from the players's [entity.Player.playerHand]
     * and uses it to invoke [service.PlayerActionService.playRegionFromHand].
     *
     * @param game The current Game
     * @return The random card's index
     */
    override fun calculateChoiceRegionFromHand(game: Game): Int {
        return -1
    }
}