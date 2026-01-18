package service.bot

import entity.Game
import kotlinx.serialization.json.Json

/**
 * object for the bot with good choices
 */
object HardBotStrategy : BotStrategy {


    /**
     * Creates a deep copy of the game, where we can simulate games.
     *
     * @param game to copy.
     * @param format configuration for json.
     * @return the copied game.
     */
    private fun createCopyOfGame(game: Game, format: Json) : Game{
        val toCopy = format.encodeToString(Game.serializer(), game)

        return format.decodeFromString(Game.serializer(), toCopy)
    }

    /**
     * Calculates the best [entity.SanctuaryCard] from the player's [entity.Player.sanctuaryChoice]
     * and uses it to invoke [service.PlayerActionService.chooseSanctuary].
     *
     * @param game The current Game
     * @param format configuration for json.
     * @return The random card's index
     */
    override fun calculateChoiceSanctuary(game: Game,format: Json): Int {
        val currentPlayer = game.players[game.currentPlayer]
        val sanctuaryIndices = currentPlayer.sanctuaryChoice.indices

        var bestScore = 0
        var bestIndex = 0

        for(index in sanctuaryIndices){
            var score = 0

            repeat(100){
                val copy = createCopyOfGame(game, format)
                // needs to be implemented...
            }

            val avg = score/100

            if(avg > bestScore){
                bestScore = avg
                bestIndex = index
            }

        }
        return bestIndex
    }

    /**
     * Calculates the best [entity.RegionCard] from the games's [Game.regionChoice]
     * and uses it to invoke [service.PlayerActionService.chooseRegionFromTable].
     *
     * @param game The current Game
     * @param format configuration for json.
     * @return The random card's index
     */
    override fun calculateChoiceRegionFromTable(game: Game,format: Json): Int {
        val regionIndices = game.regionChoice.indices

        var bestScore = 0
        var bestIndex = 0

        for(index in regionIndices){
            var score = 0

            repeat(100){
                val copy = createCopyOfGame(game, format)
                // needs to be implemented...
            }

            val avg = score/100

            if(avg > bestScore){
                bestScore = avg
                bestIndex = index
            }

        }
        return bestIndex
    }


    /**
     * Calculates the best [entity.RegionCard] from the players's [entity.Player.playerHand]
     * and uses it to invoke [service.PlayerActionService.playRegionFromHand].
     *
     * @param game The current Game
     * @param format configuration for json.
     * @return The random card's index
     */
    override fun calculateChoiceRegionFromHand(game: Game, format: Json): Int {
        val currentPlayer = game.players[game.currentPlayer]
        val handIndices = currentPlayer.playerHand.indices

        var bestScore = 0
        var bestIndex = 0

        for(index in handIndices){
            var score = 0

            repeat(100){
                val copy = createCopyOfGame(game, format)
                // needs to be implemented...
            }

            val avg = score/100

            if(avg > bestScore){
                bestScore = avg
                bestIndex = index
            }

        }

        return bestIndex
    }
}