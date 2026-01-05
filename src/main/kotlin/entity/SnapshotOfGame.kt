package entity

import kotlinx.serialization.Serializable

/**
 * Class [SnapshotOfGame] represents a snapshot of the game state for Undo/Redo functionality.
 *
 * @property players of type [List]<[Player]> contains the list of players in the game.
 * @param players of type [List]<[Player]> contains the list of players in the game.
 * @property hotSeat of type [Boolean] tells if the game is in hot seat mode.
 * @param hotSeat of type [Boolean] tells if the game is in hot seat mode.
 * @property advancedMode of type [Boolean] tells if the game is in advanced mode.
 * @param advancedMode of type [Boolean] tells if the game is in advanced mode.
 * @property randomOrder of type [Boolean] tells if the turn order is random.
 * @param randomOrder of type [Boolean] tells if the turn order is random.
 *
 * @property currentPlayer of type [Int] is the index of the current player in [players].
 * @property roundCounter of type [Int] tracks the current round number.
 * @property playOrder of type [MutableList]<[Int]> stores the order of player indices for the current round.
 * @property regionDrawPile of type [MutableList]<[RegionCard]> is the pile of region cards available to draw.
 * @property sanctuaryDrawPile of type [MutableList]<[SanctuaryCard]> is the pile of sanctuary cards available to draw.
 * @property regionChoice of type [MutableList]<[RegionCard]> is the current selection of region cards available.
 */

@Serializable
abstract class SnapshotOfGame {
    abstract val players : List<Player>
    abstract val hotSeat : Boolean
    abstract val advancedMode : Boolean
    abstract val randomOrder : Boolean
    var currentPlayer: Int = 0
    var roundCounter: Int = 0
    var playOrder: MutableList<Int> = mutableListOf()
    var regionDrawPile: MutableList<RegionCard> = mutableListOf()
    var sanctuaryDrawPile: MutableList<SanctuaryCard> = mutableListOf()
    var regionChoice: MutableList<RegionCard> = mutableListOf()
}