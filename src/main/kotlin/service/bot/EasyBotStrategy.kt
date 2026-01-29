package service.bot

import entity.Game

/**
 * object for the bot with random choices
 */
object EasyBotStrategy : BotStrategy {


    /**
     * Picks 2 random [entity.SanctuaryCard] from the player's [entity.Player.playerHand]
     * and uses it to invoke [service.GameService.discardStartingHandCards].
     *
     * @param game The current Game
     * @return Two random card indices
     */
    override fun calculateDiscardStartingHandCards(game: Game): List<Int> {
        return (0..4).shuffled().take(2)
    }

    /**
     * Picks a random [entity.SanctuaryCard] from the player's [entity.Player.sanctuaryChoice]
     * and uses it to invoke [service.PlayerActionService.chooseSanctuary].
     *
     * @param game The current Game
     * @return The random card's index
     */
    override fun calculateChoiceSanctuary(game: Game): Int {
        val currentPlayer = game.players[game.currentPlayer]
        val sanctuaryIndices = currentPlayer.sanctuaryChoice.indices
        val sanctuaryIndex = sanctuaryIndices.random()

        return sanctuaryIndex
    }

    /**
     * Picks a random [entity.RegionCard] from the games's [Game.regionChoice]
     * and uses it to invoke [service.PlayerActionService.chooseRegionFromTable].
     *
     * @param game The current Game
     * @return The random card's index
     */
    override fun calculateChoiceRegionFromTable(game: Game): Int {
        val regionIndices = game.regionChoice.indices
        val regionIndex = regionIndices.random()

        return regionIndex
    }

    /**
     * Picks a random [entity.RegionCard] from the players's [entity.Player.playerHand]
     * and uses it to invoke [service.PlayerActionService.playRegionFromHand].
     *
     * @param game The current Game
     * @return The random card's index
     */
    override fun calculateChoiceRegionFromHand(game: Game): Int {
        val currentPlayer = game.players[game.currentPlayer]
        val handIndices = currentPlayer.playerHand.indices
        val cardIndex = handIndices.random()

        return cardIndex
    }
}
