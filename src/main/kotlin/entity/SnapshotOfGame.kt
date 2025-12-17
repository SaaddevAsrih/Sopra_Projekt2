

package entity

open class SnapshotOfGame(val players : List<Player>,
                          val hotSeat : Boolean,
                          val advancedMode : Boolean,
                          val randomOrder : Boolean) {
}