package service.bot

import entity.Game

/**
 * Strategy interface for bot decision-making.
 * Implementations define how a bot selects cards during its turn.
 */
interface BotStrategy {

    /**
     * Chooses 2 hand indices from the bot's hand if the game is advanced.
     *
     * @param game The current game
     * @return the 2 indices of the cards
     */
    fun calculateDiscardStartingHandCards(game: Game): List<Int>

    /**
     * Chooses an index of a region card from the bot's hand.
     *
     * @param game The current Game
     * @return The card's index
     */
    fun calculateChoiceRegionFromHand(game: Game): Int

    /**
     * Chooses an index of a sanctuary card from the available sanctuary choices.
     *
     * @param game The current Game
     * @return The card's index
     */
    fun calculateChoiceSanctuary(game: Game): Int

    /**
     * Chooses an index of a region card from the region choices on the table.
     *
     * @param game The current Game
     * @return The card's index
     */
    fun calculateChoiceRegionFromTable(game: Game): Int
}
