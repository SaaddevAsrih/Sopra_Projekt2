package service

import org.junit.jupiter.api.assertThrows
import tools.aqua.bgw.net.common.response.Errors
import tools.aqua.bgw.net.common.response.GameActionResponse
import tools.aqua.bgw.net.common.response.GameActionResponseStatus
import kotlin.test.*

/**
 * test class for the OnGameActionResponse of the NetworkClient
 */
class OnGameActionResponseTest  {

    // all needed Services
    private lateinit var rootService: RootService
    private lateinit var networkService: NetworkService
    private lateinit var client: NetworkClient

    /**
     * set all services before every test
     */
    @BeforeTest
    fun setup() {
        rootService = RootService()
        networkService = NetworkService(rootService)
        client = NetworkClient(playerName = "Alice", host = "localhost", secret = "secret",
            networkService = networkService)
    }

    /**
     * test if onGameActionResponse fails in a wrong state
     */
    @Test
    fun testGameActionResponseInvalidState() {
        networkService.updateConnectionState(ConnectionState.WAITING_FOR_INIT)

        assertThrows<IllegalStateException> {
            client.onGameActionResponse(
                GameActionResponse(GameActionResponseStatus.SUCCESS,
                    errorMessages = Errors(emptyMap()))
            )
        }
    }

    /**
     * test if the state does not change if OnGameActionResponse works
     */
    @Test
    fun testGameActionResponseSuccess() {
        networkService.updateConnectionState(ConnectionState.PLAYING_SELECT_REGION_CARD)

        client.onGameActionResponse(GameActionResponse(GameActionResponseStatus.SUCCESS,
            errorMessages = Errors(emptyMap()))
        )

        assertEquals(ConnectionState.PLAYING_SELECT_REGION_CARD, networkService.connectionState)
    }

    /**
     * test if it fails when we get a server error
     */
    @Test
    fun testGameActionResponseErrorDisconnects() {
        networkService.updateConnectionState(ConnectionState.PLAYING_WAITING_FOR_OPPONENT)

        assertThrows<IllegalStateException> {
            client.onGameActionResponse(
            GameActionResponse(GameActionResponseStatus.SERVER_ERROR, errorMessages = Errors(
                mapOf("Server" to listOf("Internal server error"))))
            )
        }

        assertEquals(ConnectionState.DISCONNECTED, networkService.connectionState)
    }
}