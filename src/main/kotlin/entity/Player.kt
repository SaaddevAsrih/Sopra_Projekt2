package entity

import kotlin.Int.Companion.MAX_VALUE
import kotlinx.serialization.Serializable

/**
 * Class [Player] describes the players and bots that play the game.
 *
 * @param name of type [String] is a name of the player or bot.
 * @property name of type [String] is a name of the player or bot.
 *
 * @param playerType of type [PlayerType] tells if the player plays online or in hot seat mode,
 * or if the bot is complex or simple.
 * @property playerType of type [PlayerType] tells if the player plays online or in hot seat mode,
 * or if the bot is complex or simple.
 *
 * @property score of type [Int] tells how many points the player/bot has scored at the end of the game.
 * Is initialised to 0.
 *
 * @property oldDiscoveryTime of type [Int] tells how much discovery time
 * the region card, that was played in the round BEFORE, had.
 * It is used to determine if the player should draw the card: [oldDiscoveryTime] < [playedDiscoveryTime].
 * It is initialised to the biggest integer value, since in the first round nobody can draw a sanctuary card.
 *
 * @property playedDiscoveryTime of type [Int] tells how much discovery time
 * the region card, that was played in the CURRENT round, had.
 * It is used to determine if the player should draw the card: [oldDiscoveryTime] < [playedDiscoveryTime].
 * It is used to determine the order of [Game.players].
 * It is initialised to 0.
 *
 * @property playedRegionCard tells if the player has already played the region card in the current round.
 * It is used to determine if the player is ready to enter the new phase of the game: Find Sanctuaries.
 * It is initialised to false.
 *
 * @property chosenSanctuary tells if the player has already chosen the sanctuary in the Find Sanctuaries phase.
 * It is used to determine if the player is ready to enter the new phase of the game: Exploration End.
 * It is initialised to false.
 *
 * @property chosenRegionCard tells if the player has already chosen the region card in the Exploration End phase.
 * It is used to determine if the player is ready to enter the new round.
 * It is initialised to false.
 *
 * @property sanctuaryPile is a [MutableList] that contains [SanctuaryCard] that the player has collected
 * throughout the game.
 *
 * @property sanctuaryChoice is a [MutableList] that contains [SanctuaryCard] that the player has collected
 * in the Find Sanctuary phase of the game.
 *
 * @property regionPile is a [MutableList] that contains [RegionCard] that the player has collected throughout the game.
 *
 * @property playerHand is a [MutableList] that contains [RegionCard] that the player has to play from
 * in the Explore Region phase of the game.
 *
 * @property collectionArray is a [MutableMap] that maps [TaskRequirement] to its quantity [Int]
 * that the player has.
 * It is used at the end of the game, at the current calculation step of the player's score.
 */

@Serializable
class Player(val name : String, val playerType : PlayerType) {
    var score = 0
    var oldDiscoveryTime = MAX_VALUE
    var playedDiscoveryTime = 0
    val collectionArray = mutableMapOf<TaskRequirement, Int>()
    var playedRegionCard = false //wichtig für bot
    var chosenSanctuary = false
    var chosenRegionCard = false
    val sanctuaryPile = mutableListOf<SanctuaryCard>()
    val sanctuaryChoice = mutableListOf<SanctuaryCard>()
    val regionPile = mutableListOf<RegionCard>()
    val playerHand = mutableListOf<RegionCard>()

}