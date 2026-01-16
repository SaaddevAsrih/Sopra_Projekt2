package service

import entity.Player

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
     */
    fun refreshAfterRegionCardPlayed(){}

    /**
     * perform refreshes that are necessary after a region card is revealed
     */
    fun refreshAfterRegionCardRevealed(){}

    /**
     * perform refreshes that are necessary after a region card was drawn
     */
    fun refreshAfterRegionCardDrawn(){}

    /**
     * perform refreshes that are necessary after a sanctuary card was drawn
     */
    fun refreshAfterSanctuaryDrawn(){}

    /**
     * perform refreshes that are necessary after a sanctuary card is placed
     */
    fun refreshAfterSanctuaryPlaced(){}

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

    /**
     * refreshes the network connection status with the given information
     *
     * @param state the information to show
     */
    fun refreshConnectionState(state: ConnectionState) {}
}