package service

import entity.*

/**
 * This interface provides a mechanism for the service layer classes to communicate
 * (usually to the GUI classes) that certain changes have been made to the entity
 * layer, so that the user interface can be updated accordingly.
 *
 * Default (empty) implementations are provided for all methods, so that implementing
 * GUI classes only need to react to events relevant to them.
 *
 * @see AbstractRefreshingService
 */
interface Refreshable {
    /**
     * perform refreshes that are necessary after a new game started
     */
    fun refreshAfterGameStart(){}

    /**
     * perform refreshes that are necessary after a new round started
     */
    fun refreshAfterRoundStart(){}

    /**
     * perform refreshes that are necessary after a region card is played
     * needed because GUI overrides + PlayerActionService calls with args
    */
    fun refreshAfterRegionCardPlayed(card: RegionCard, player: Player) {}

    /**
     * perform refreshes that are necessary after a region card is revealed
     */
    fun refreshAfterRegionCardRevealed(){}

    /**
     * perform refreshes that are necessary after a region card was drawn
     * needed because GUI overrides + PlayerActionService calls with args
     */

    fun refreshAfterRegionCardDrawn(card: RegionCard, player: Player) {}

    /**
     * perform refreshes that are necessary after a sanctuary card was drawn
     */
    fun refreshAfterSanctuaryDrawn(){}

    /**
     * perform refreshes that are necessary after a sanctuary card is placed
     * needed because GUI overrides + PlayerActionService calls with args
     */

    fun refreshAfterSanctuaryPlaced(card: SanctuaryCard, player: Player) {}

    /**
     * perform refreshes that are necessary after a game ended
     * @param playerList is the list of all players
     */
    fun refreshAfterGameEnd(playerList: List<Player>){}

    /**
     * perform refreshes that are necessary after redo
     */
    fun refreshAfterRedo(){}

    /**
     * perform refreshes that are necessary after undo
     */
    fun refreshAfterUndo(){}

    /**
     * perform refreshes that are necessary after a game was saved
     */
    fun refreshAfterGameSaved(){}

    /**
     * perform refreshes that are necessary after a game was loaded
     */
    fun refreshAfterGameLoad(){}


    /** needed by GameScene/GameService */
    fun refreshAfterNextTurn() {}


    /**
     * perform refreshes when the ConnectionState changes
     */
    fun refreshConnectionState(newState: ConnectionState){}

    /**
     * perform refreshes when a player joined the game
     */
    fun refreshAfterPlayerJoined(sender: String){}
}