package entity

import kotlinx.serialization.Serializable
//import kotlinx.serialization.Transient

/**
 * [Game] represents the game, the class inherits from [SnapshotOfGame].
 *
 * @param players is the list of the [Player]s.
 * @param hotSeat if the game is played in hotseat or not.
 * @param randomOrder if the play order is randomized or not.
 * @param advancedMode if five or three region cards are being distributed.
 *
 *
 * @property players is the list of the [Player]s.
 * @property hotSeat if the game is played in hotseat or not.
 * @property randomOrder if the play order is randomized or not.
 * @property advancedMode if five or three region cards are being distributed.
 * @property redoStack is used to restore moves, it is empty at the beginning.
 * @property undoStack is used to reverse moves, it is empty at the beginning.
 */
@Serializable
class Game(override val players : List<Player>,
           override val hotSeat : Boolean,
           override val advancedMode : Boolean,
           override val randomOrder : Boolean,
           val redoStack: MutableList<SnapshotOfGame> = mutableListOf(),
           val undoStack: MutableList<SnapshotOfGame> = mutableListOf()
            ) : SnapshotOfGame()
//    {
    //@Transient
    //val redoStack: MutableList<SnapshotOfGame> = mutableListOf()
    //@Transient
    //val undoStack: MutableList<SnapshotOfGame> = mutableListOf()
//}