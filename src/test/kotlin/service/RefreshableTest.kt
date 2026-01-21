package service

import entity.*

/**
 * [Refreshable] implementation that refreshes nothing, but tests if a refresh method has been called
 */
class RefreshableTest: Refreshable {

    var refreshAfterGameStartCalled: Boolean = false
        private set

    var refreshAfterRoundStart: Boolean = false
        private set

    var refreshAfterRegionCardPlayed: Boolean = false
        private set

    var refreshAfterRegionCardRevealed: Boolean = false
        private set

    var refreshAfterRegionCardDrawn: Boolean = false
        private set

    var refreshAfterSanctuaryDrawn: Boolean = false
        private set

    var refreshAfterSanctuaryPlaced: Boolean = false
        private set

    var refreshAfterGameEnd: Boolean = false
        private set

    var refreshAfterRedo: Boolean = false
        private set

    var refreshAfterUndo: Boolean = false
        private set

    var refreshAfterGameSaved: Boolean = false
        private set

    var refreshAfterGameLoad: Boolean = false
        private set

    var refreshAfterNextTurn: Boolean = false
        private set

    var refreshConnectionState: Boolean = false
        private set

    var refreshAfterPlayerJoined: Boolean = false
        private set

    /**
     * resets all *Called properties to false
     */
    fun reset() {
        refreshConnectionState = false
        refreshAfterPlayerJoined= false
        refreshAfterGameStartCalled= false
        refreshAfterRedo= false
        refreshAfterUndo= false
        refreshAfterGameEnd= false
        refreshAfterGameLoad= false
        refreshAfterGameSaved= false
        refreshAfterNextTurn= false
        refreshAfterRoundStart= false
        refreshAfterRegionCardPlayed= false
        refreshAfterRegionCardRevealed= false
        refreshAfterRegionCardDrawn= false
        refreshAfterSanctuaryDrawn= false
        refreshAfterSanctuaryPlaced= false
    }

    override fun refreshAfterGameStart(){
        refreshAfterGameStartCalled = true
    }

    override fun refreshAfterRoundStart(){
        refreshAfterRoundStart = true
    }

    override fun refreshAfterRegionCardPlayed(card: RegionCard, player: Player) {
        refreshAfterRegionCardPlayed = true
    }

    override fun refreshAfterRegionCardRevealed(){
        refreshAfterRegionCardRevealed = true
    }

    override fun refreshAfterRegionCardDrawn(card: RegionCard, player: Player) {
        refreshAfterRegionCardDrawn = true
    }

    override fun refreshAfterSanctuaryDrawn(){
        refreshAfterSanctuaryDrawn = true
    }

    override fun refreshAfterSanctuaryPlaced(card: SanctuaryCard, player: Player) {
        refreshAfterSanctuaryPlaced = true
    }

    override fun refreshAfterGameEnd(playerList: List<Player>){
        refreshAfterGameEnd = true
    }

    override fun refreshAfterRedo(){
        refreshAfterRedo = true
    }

    override fun refreshAfterUndo(){
        refreshAfterUndo = true
    }

    override fun refreshAfterGameSaved(){
        refreshAfterGameSaved = true
    }

    override fun refreshAfterGameLoad(){
        refreshAfterGameLoad = true
    }

    override fun refreshAfterNextTurn(){
        refreshAfterNextTurn = true
    }

    override fun refreshConnectionState(newState: ConnectionState){
        refreshConnectionState = true
    }

    override fun refreshAfterPlayerJoined(sender: String){
        refreshAfterPlayerJoined = true
    }
}