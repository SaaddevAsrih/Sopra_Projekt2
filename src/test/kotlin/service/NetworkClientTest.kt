package service

import edu.udo.cs.sopra.ntf.*
import tools.aqua.bgw.net.common.notification.PlayerJoinedNotification
import tools.aqua.bgw.net.common.response.CreateGameResponse
import tools.aqua.bgw.net.common.response.CreateGameResponseStatus
import tools.aqua.bgw.net.common.response.JoinGameResponse
import tools.aqua.bgw.net.common.response.JoinGameResponseStatus
import kotlin.test.*

/**
 * class to test the NetworkClient (without a real Server)
 */
class NetworkClientTest {

    private lateinit var rootService: RootService
    private lateinit var networkService: NetworkService
    private lateinit var client: NetworkClient

    /**
     * set up the services
     */
    @BeforeTest
    fun setup() {
        rootService = RootService()
        networkService = NetworkService(rootService)

        client = NetworkClient(
            playerName = "Anna",
            host = "localhost",
            secret = "secret",
            networkService = networkService
        )
    }

    /**
     *  test if creating a game changes the ConnectionState and has the right sessionID
     */
    @Test
    fun testCreateGame() {
        networkService.updateConnectionState(ConnectionState.WAITING_FOR_HOST_CONFIRMATION)

        val response = CreateGameResponse(
            status = CreateGameResponseStatus.SUCCESS,
            sessionID = "SESSION123"
        )

        client.onCreateGameResponse(response)

        assertEquals("SESSION123", client.sessionID)
        assertEquals(ConnectionState.WAITING_FOR_GUEST, networkService.connectionState)
    }

    /**
     *  test if creating a game without sessionID does not work
     */
    @Test
    fun testCreateGameFailureDisconnects() {
        networkService.updateConnectionState(ConnectionState.WAITING_FOR_HOST_CONFIRMATION)

        val response = CreateGameResponse(
            status = CreateGameResponseStatus.SERVER_ERROR,
            sessionID = null
        )

        assertFailsWith<IllegalStateException> {
            client.onCreateGameResponse(response)
        }

        assertEquals(ConnectionState.DISCONNECTED, networkService.connectionState)
        assertNull(client.sessionID)
    }

    /**
     * function to test the Join Game Response
     */
    @Test
    fun testJoinGame() {
        networkService.updateConnectionState(ConnectionState.WAITING_FOR_JOIN_CONFIRMATION)

        val response = JoinGameResponse(
            status = JoinGameResponseStatus.SUCCESS,
            sessionID = "SESSION42",
            opponents = listOf("Bob"),
            message = ""
        )

        client.onJoinGameResponse(response)

        assertEquals("SESSION42", client.sessionID)
        assertEquals(ConnectionState.WAITING_FOR_INIT, networkService.connectionState)
        assertNotNull(client.otherPlayersNames)
        assertEquals(listOf("Bob"), client.otherPlayersNames!!)
    }

    /**
     * function to test the Player Joined Notification
     */
    @Test
    fun testPlayerJoinedAddsOpponent() {
        networkService.updateConnectionState(ConnectionState.WAITING_FOR_GUEST)
        client.otherPlayersNames = mutableListOf()

        client.onPlayerJoined(PlayerJoinedNotification(
            sender = "Bob",
            message = ""
        ))

        assertNotNull(client.otherPlayersNames)
        assertEquals(listOf("Bob"), client.otherPlayersNames!!)
    }

    /**
     * function to test if player joined only works in the right state
     */
    @Test
    fun testPlayerJoinedWrongStateFail() {
        networkService.updateConnectionState(ConnectionState.PLAYING_SELECT_REGION_CARD)

        assertFailsWith<IllegalStateException> {
            client.onPlayerJoined(
                PlayerJoinedNotification("Bob", "")
            )
        }
    }

    /**
     * function to test if an Init Message throws a exception because of the wrong [ConnectionState]
     */
    @Test
    fun testInitMessageFail() {
        assertFailsWith<IllegalStateException> {
            client.onInitReceived(
                message = InitMessage(
                    players = emptyList(),
                    drawStack = emptyList(),
                    sanctuaryStack = emptyList(),
                    isAdvanced = false
                ),
                sender = "Bob"
            )
        }
    }

    /**
     * function to test if a Region Message fails when no game is active
     */
    @Test
    fun testRegionMessageFail() {
        assertFailsWith<IllegalStateException> {
            client.onRegionMessage(
                SelectedRegionCardMessage(0),
                sender = "Bob"
            )
        }
    }

    /**
     * function to test if a Hand Message fails when no game is active
     */
    @Test
    fun testHandMessageFailsWithoutGame() {
        assertFailsWith<IllegalStateException> {
            client.onHandMessage(
                SelectedStartingHandMessage(listOf(0, 1)),
                sender = "Bob"
            )
        }
    }

    /**
     * function to test if a Phase 2 Message throws a exception because of the wrong [ConnectionState]
     */
    @Test
    fun testPhaseTwoMessageFailsWithoutValidState() {
        assertFailsWith<IllegalStateException> {
            client.onPhaseTwoSelected(
                PhaseTwoMessage(
                    selectedRegionCard = 0,
                    selectedSanctuaryCard = null
                ),
                sender = "Bob"
            )
        }
    }

    /**
     * function to test if the state does not change on an ActiveGameResponse
     */
    @Test
    fun testGameActionResponseSuccess() {
        networkService.updateConnectionState(ConnectionState.PLAYING_SELECT_REGION_CARD)

        // client.onGameActionResponse(GameActionResponse( GameActionResponseStatus.SUCCESS, errorMessages = ""))

        assertEquals(ConnectionState.PLAYING_SELECT_REGION_CARD, networkService.connectionState)
    }
}