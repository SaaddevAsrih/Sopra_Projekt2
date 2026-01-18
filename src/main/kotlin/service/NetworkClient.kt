package service

import edu.udo.cs.sopra.ntf.*
import tools.aqua.bgw.core.BoardGameApplication
import tools.aqua.bgw.net.client.BoardGameClient
import tools.aqua.bgw.net.client.NetworkLogging
import tools.aqua.bgw.net.common.annotations.GameActionReceiver
import tools.aqua.bgw.net.common.notification.PlayerJoinedNotification
import tools.aqua.bgw.net.common.response.*

/**
 * Client implementation for network communication.
 *
 * @param playerName the name of the player using this client.
 * @param host the host to connect to.
 * @param secret the secret to use for the connection.
 * @property networkService the [NetworkService] to potentially forward received messages to.
 */
class NetworkClient(playerName: String, host: String, secret: String, var networkService: NetworkService ):
    BoardGameClient(playerName, host, secret, NetworkLogging.VERBOSE) {

    /** identifier of this game session; null if no game is started. */
    var sessionID: String? = null

    /** the name of the opponent player; can be null if no message from the opponent received yet */
    var otherPlayersNames: List<String>? = null

    /**  */
    override fun onCreateGameResponse(response: CreateGameResponse) {
        BoardGameApplication.runOnGUIThread {
            check(networkService.connectionState == ConnectionState.WAITING_FOR_HOST_CONFIRMATION)
            { "unexpected CreateGameResponse" }

            when (response.status) {
                CreateGameResponseStatus.SUCCESS -> {
                    networkService.updateConnectionState(ConnectionState.WAITING_FOR_GUEST)
                    sessionID = response.sessionID
                }
                else -> disconnectAndError(response.status)
            }
        }
    }

    override fun onJoinGameResponse(response: JoinGameResponse) {
        BoardGameApplication.runOnGUIThread {
            check(networkService.connectionState == ConnectionState.WAITING_FOR_JOIN_CONFIRMATION)
            { "unexpected JoinGameResponse" }

            when (response.status) {
                JoinGameResponseStatus.SUCCESS -> {
                    // Namen übergeben
                    sessionID = response.sessionID
                    networkService.updateConnectionState(ConnectionState.WAITING_FOR_INIT)
                }
                else -> disconnectAndError(response.status)
            }
        }
    }

    override fun onPlayerJoined(notification: PlayerJoinedNotification) {
        BoardGameApplication.runOnGUIThread {
            check(networkService.connectionState == ConnectionState.WAITING_FOR_GUEST )
            { "not awaiting any guests."}

            otherPlayersNames // = notification.sender
            networkService.sendInitMessage(playerName, listOf(notification.sender))
        }
    }

    /**
     * Handle a [GameActionResponse] sent by the server. Does nothing when its
     * status is [GameActionResponseStatus.SUCCESS].
     * @throws IllegalStateException if the game is no network game
     */
    override fun onGameActionResponse(response: GameActionResponse) {
        BoardGameApplication.runOnGUIThread {
            check(networkService.connectionState != ConnectionState.DISCONNECTED &&
                    networkService.connectionState != ConnectionState.WAITING_FOR_HOST_CONFIRMATION &&
                    networkService.connectionState != ConnectionState.WAITING_FOR_JOIN_CONFIRMATION &&
                    networkService.connectionState != ConnectionState.WAITING_FOR_GUEST &&
                    networkService.connectionState != ConnectionState.WAITING_FOR_INIT)
            { "not currently playing in a network game."}

            when (response.status) {
                GameActionResponseStatus.SUCCESS -> {} // do nothing in this case
                else -> disconnectAndError(response.status)
            }
        }
    }

    /**
     * handle a [InitMessage] sent by the server
     */
    @Suppress("UNUSED_PARAMETER", "unused")
    @GameActionReceiver
    fun onInitReceived(message: InitMessage, sender: String) {
        BoardGameApplication.runOnGUIThread {
            networkService.onInitReceived(
                message = message,
                playerName = playerName,
                otherPlayerName = (otherPlayersNames ?: "unknown") as String,
            )
        }
    }

    /**
     * handle a [SelectedRegionCardMessage] sent by the server
     */
    @Suppress("UNUSED_PARAMETER", "unused")
    @GameActionReceiver
    fun onRegionMessage(message: SelectedRegionCardMessage, sender: String) {
        BoardGameApplication.runOnGUIThread {
            networkService.onSelectedRegionCardMessageReceived(message)
        }
    }

    /**
     * handle a [SelectedStartingHandMessage] sent by the server
     */
    @Suppress("UNUSED_PARAMETER", "unused")
    @GameActionReceiver
    fun onHandMessage(message: SelectedStartingHandMessage, sender: String) {
        BoardGameApplication.runOnGUIThread {
            networkService.onSelectedStartingHandMessageReceived(message)
        }
    }

    @Suppress("UNUSED_PARAMETER", "unused")
    @GameActionReceiver
    fun onPhaseTwoSelected(message: PhaseTwoMessage, sender: String) {
        BoardGameApplication.runOnGUIThread {
            networkService.onPhase2MessageReceived(message)
        }
    }

    private fun disconnectAndError(message: Any) {
        networkService.disconnect()
        error(message)
    }
}