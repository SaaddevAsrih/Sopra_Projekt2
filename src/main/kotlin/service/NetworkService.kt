package service

import tools.aqua.bgw.net.common.Message

/**
 * Service layer class that realizes the necessary logic for sending and receiving messages
 * in multiplayer network games. Bridges between the [WarNetworkClient] and the other services.
 *
 * @param rootService The [RootService] instance to access the other service methods and entity layer
 */

class NetworkService(private val rootService: RootService) : AbstractRefreshingService() {

    /**
     * current state of the connection in a network game.
     */
    var connectionState: ConnectionState = ConnectionState.DISCONNECTED
        private set


    /**
     *
     */
    fun hostGame(secret: String, name: String, sessionID: String?) {

    }

    /**
     * Disconnects the [client] from the server, nulls it and updates the
     * [connectionState] to [ConnectionState.DISCONNECTED]. Can safely be called
     * even if no connection is currently active.
     */
    fun disconnect() {

    }

    /**
     * Connects to server and joins a game session as guest player.
     *
     * @param secret Server secret.
     * @param name Player name.
     * @param sessionID identifier of the joined session (as defined by host on create)
     *
     * @throws IllegalStateException if already connected to another game or connection attempt fails
     */
    fun joinGame(secret: String, name: String, sessionID: String) {

    }

    /**
     * Connects to server, sets the [NetworkService.client] if successful and returns `true` on success.
     */
    private fun connect(secret: String, name: String): Boolean {
        return true
    }

    /**
     * set up the game using [GameService.startNewGame] and send the game init message
     * to the guest player. ...
     */
    fun startNewHostedGame(hostPlayerName: String, guestPlayerName: String) {

    }

    /**
     *
     */
    fun startNewJoinedGame(message: Message, playerName: String, otherPlayerName: String) {
    }

    /**
     * Updates the [connectionState] to [newState] and notifies
     * all refreshables via [Refreshable.refreshConnectionState]
     */
    fun updateConnectionState(newState: ConnectionState) {
    }

}