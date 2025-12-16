package entity

class Game(players : List<Player>,
           hotSeat : Boolean,
           advancedMode : Boolean,
           randomOrder : Boolean) :
           SnapshotOfGame(players, hotSeat, advancedMode, randomOrder)
{


}