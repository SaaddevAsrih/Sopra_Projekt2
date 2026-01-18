package service.bot

import entity.Game
import kotlinx.serialization.json.Json

/**
 * Strategy interface for bot decision-making.
 * Implementations define how a bot selects cards during its turn.
 */
interface BotStrategy {

    /**
     * Chooses an index of a region card from the bot's hand.
     *
     * @param game The current Game
     * @param format configuration for json.
     * @return The random card's index
     */
    fun calculateChoiceRegionFromHand(game: Game, format : Json): Int

    /**
     * Chooses an index of a sanctuary card from the available sanctuary choices.
     *
     * @param game The current Game
     * @param format configuration for json.
     * @return The random card's index
     */
    fun calculateChoiceSanctuary(game: Game, format: Json): Int

    /**
     * Chooses an index of a region card from the region choices on the table.
     *
     * @param format configuration for json.
     * @param game The current Game
     * @return The random card's index
     */
    fun calculateChoiceRegionFromTable(game: Game, format: Json): Int
}
