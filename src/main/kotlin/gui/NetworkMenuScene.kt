package gui

import service.ConnectionState
import service.Refreshable
import service.RootService
import tools.aqua.bgw.components.uicomponents.*
import tools.aqua.bgw.core.Alignment
import tools.aqua.bgw.core.Color
import tools.aqua.bgw.core.MenuScene
import tools.aqua.bgw.style.BorderRadius

import tools.aqua.bgw.style.Cursor
import tools.aqua.bgw.util.*
import tools.aqua.bgw.visual.ColorVisual
import tools.aqua.bgw.visual.ImageVisual
import entity.PlayerType

/**
 * scene displayed before the online game starts.
 *
 * @param rootService The central service.
 */
class NetworkMenuScene(private val rootService: RootService) : MenuScene(1920,1080), Refreshable {

    private val sessionIdLabel = Label(
        posX = 600, posY = 130,
        width = 400, height = 50,
        text = "Your Session ID",
        font = Font(size = 20, fontWeight = Font.FontWeight.BOLD),
        alignment = Alignment.CENTER_LEFT
    )

    private val hostGameButton = Button(
        posX = 1020, posY = 130,
        width = 150, height = 50,
        text = "Host Game",
        font = Font(size = 20, fontWeight = Font.FontWeight.BOLD),
        visual = ColorVisual.WHITE.apply {  style.borderRadius = BorderRadius(18.0)}
    )

    private val sessionIdInput = TextField(
        posX = 600, posY = 200,
        width = 400, height = 50,
        text = "",
        prompt = "Enter Session ID"
    )

    private val joinButton = Button(
        posX = 1020, posY = 200,
        width = 150, height = 50,
        text = "Join Room",
        font = Font(size = 20, fontWeight = Font.FontWeight.BOLD),
        visual = ColorVisual.WHITE.apply {  style.borderRadius = BorderRadius(18.0)
            style.cursor = Cursor.POINTER}
    )

    val startGameButton = Button(
        posX = 835, posY = 700,
        width = 250, height = 60,
        text = "Start game",
        font = Font(size = 20, fontWeight = Font.FontWeight.BOLD),
        visual = ColorVisual.WHITE.apply {  style.borderRadius = BorderRadius(18.0)
            style.cursor = Cursor.POINTER}
    ).apply {
        isDisabled = true
    }

    val backButton = Button(
        posX = 835, posY = 780,
        width = 250, height = 60,
        text = "Back",
        font = Font(size = 20, fontWeight = Font.FontWeight.BOLD),
        visual = ColorVisual.WHITE.apply {  style.borderRadius = BorderRadius(18.0)
            style.cursor = Cursor.POINTER}

    )

    private val randomOrderToggle = ToggleButton(
        posX = 1700, posY = 860,
        width = 50, height = 30
    )
    private val randomOrderLabel = Label(
        posX = 1400, posY = 860,
        width =300, height = 30,
        text = "Randomized start order",
        font = Font(size = 14)
    )

    private val advancedVariantToggle = ToggleButton(
        posX = 1700, posY = 915,
        width = 50, height = 30
    )
    private val advancedVariantLabel = Label(
        posX = 1400, posY = 900,
        width = 300, height = 60,
        text = "Advanced variant (5 starting cards)",
        font = Font(size = 14)
    )

    private val easyBotLabel = Label(
        posX = 1180, posY = 60,
        width = 80, height = 50,
        visual = ImageVisual("easy.png")
    )

    private val hardBotLabel = Label(
        posX = 1280, posY = 60,
        width = 80, height = 50,
        visual = ImageVisual("hard.png")
    )

    private val hostEasyToggle = ToggleButton(
        posX = 1200, posY = 130,
        width = 80, height = 50
    )

    private val hostHardToggle = ToggleButton(
        posX = 1300, posY = 130,
        width = 80, height = 50
    )

    private val joinEasyToggle = ToggleButton(
        posX = 1200, posY = 200,
        width = 80, height = 50
    )

    private val joinHardToggle = ToggleButton(
        posX = 1300, posY = 200,
        width = 80, height = 50
    )
    private val nameInput = TextField(
        posX = 850, posY = 270,
        width = 400, height = 50,
        text = "",
        prompt = "Enter your name"
    )


    private val joinedPlayersLabel = Label(
        posX = 600, posY = 450,
        width = 400, height = 50,
        text = "Joined Players: \n",
        font = Font(size = 20),
        alignment = Alignment.TOP_LEFT
    )

    private val joinedRoomLabel = Label(
        posX = 650, posY = 330, width = 800, height = 50,
        text = "",
        font = Font(size = 35, color = Color(0x362E47), fontWeight = Font.FontWeight.BOLD),
        alignment = Alignment.CENTER
    )

    init {
        joinedPlayersLabel.isVisible = false
        joinedRoomLabel.isVisible = false
        background = ImageVisual("GameBackground.png")

        opacity = 1.0

        hostEasyToggle.onSelectionChanged = { isSelected ->
            if (isSelected) hostHardToggle.isSelected = false
        }
        hostHardToggle.onSelectionChanged = { isSelected ->
            if (isSelected) hostEasyToggle.isSelected = false
        }
        joinEasyToggle.onSelectionChanged = { isSelected ->
            if (isSelected) joinHardToggle.isSelected = false
        }
        joinHardToggle.onSelectionChanged = { isSelected ->
            if (isSelected) joinEasyToggle.isSelected = false
        }

        advancedVariantToggle.onSelectionChanged = { isSelected ->
            rootService.networkService.hostAdvancedMode = isSelected
        }
        randomOrderToggle.onSelectionChanged = { isSelected ->
            rootService.networkService.hostRandomOrder = isSelected
        }

        addComponents(
            sessionIdLabel, hostGameButton,
            sessionIdInput, joinButton,nameInput,
            easyBotLabel, hardBotLabel,
            hostEasyToggle, hostHardToggle,
            joinEasyToggle, joinHardToggle,
            startGameButton, backButton,
            randomOrderToggle, randomOrderLabel,
            advancedVariantToggle, advancedVariantLabel,
            joinedPlayersLabel, joinedRoomLabel
        )

        hostGameButton.onMouseClicked = {
            generateNewCode()
            joinedPlayersLabel.isVisible = true
            joinedPlayersLabel.text = "Joined Players: \n"
            
            val type = when {
                hostEasyToggle.isSelected -> PlayerType.EASY_BOT
                hostHardToggle.isSelected -> PlayerType.HARD_BOT
                else -> PlayerType.HOTSEAT
            }
            rootService.networkService.localPlayerType = type
            
            rootService.networkService.hostGame("SoFarAway", nameInput.text,
                sessionIdLabel.text)
        }

        joinButton.onMouseClicked = {
            if (sessionIdInput.text.trim().isEmpty()) {
                throw IllegalArgumentException("you must enter a valid session Id")
            }
            
            val type = when {
                joinEasyToggle.isSelected -> PlayerType.EASY_BOT
                joinHardToggle.isSelected -> PlayerType.HARD_BOT
                else -> PlayerType.HOTSEAT
            }
            rootService.networkService.localPlayerType = type
            
            rootService.networkService.joinGame("SoFarAway", nameInput.text,
                sessionIdInput.text.uppercase())
        }

        startGameButton.onMouseClicked = {
            println("Click on StartGameButton")
            val networkService = rootService.networkService
            val client = networkService.client
            println("Client: $client")
            if (client != null) {
                println("Connection State: ${networkService.connectionState}")
            }
            if (client != null && networkService.connectionState == ConnectionState.WAITING_FOR_GUEST) {
                println("Sending Init Message...")
                val hostName = client.playerName
                val guestNames = client.otherPlayersNames ?: emptyList()
                networkService.sendInitMessage(hostName, guestNames)
            }
        }
    }

    override fun refreshConnectionState(newState: ConnectionState) {
        val client = rootService.networkService.client
        
        // Reset/Cleanup if disconnected or client is null
        if (client == null || newState == ConnectionState.DISCONNECTED) {
             joinedRoomLabel.isVisible = false
             startGameButton.isDisabled = true
             return
        }

        // Logic for active connection
        val sessionID = client.sessionID
        if (sessionID != null) {
            sessionIdLabel.text = "Session ID: $sessionID"
            sessionIdInput.text = sessionID
        }
        
        if (newState == ConnectionState.WAITING_FOR_INIT) {
            val hostName = client.otherPlayersNames?.firstOrNull() ?: "Unknown"
            joinedRoomLabel.text = "You have joined the room of $hostName"
            joinedRoomLabel.isVisible = true
            startGameButton.isDisabled = true
        } else if (newState == ConnectionState.WAITING_FOR_GUEST) {
            joinedRoomLabel.isVisible = false
            startGameButton.isDisabled = false
        } else {
            joinedRoomLabel.isVisible = false
            startGameButton.isDisabled = true
        }
    }

    override fun refreshAfterPlayerJoined(sender: String) {
            joinedPlayersLabel.text += "$sender\n"
    }

    /**
     * function to generate new code for the scene
     */
    fun generateNewCode() {
        val chars = (('0'..'9') + ('a'..'z')).filter { it !in setOf('i', 'l', '0', 'o', 's', '5') }
        val code = (1..4).map { chars.random() }.joinToString("")
        sessionIdLabel.text = code.uppercase()
    }
}