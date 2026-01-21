package gui

import entity.PlayerType
import service.ConnectionState
import service.Refreshable
import service.RootService
import tools.aqua.bgw.components.uicomponents.*
import tools.aqua.bgw.core.Alignment
import tools.aqua.bgw.core.MenuScene
import tools.aqua.bgw.style.BorderRadius
import tools.aqua.bgw.util.*
import tools.aqua.bgw.visual.ColorVisual
import tools.aqua.bgw.visual.ImageVisual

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
        visual = ColorVisual.WHITE.apply {  style.borderRadius = BorderRadius(18.0)}
    )

    val startGameButton = Button(
        posX = 835, posY = 700,
        width = 250, height = 60,
        text = "Start game",
        font = Font(size = 20, fontWeight = Font.FontWeight.BOLD),
        visual = ColorVisual.WHITE.apply {  style.borderRadius = BorderRadius(18.0)}

    )

    val exitButton = Button(
        posX = 835, posY = 780,
        width = 250, height = 60,
        text = "Exit",
        font = Font(size = 20, fontWeight = Font.FontWeight.BOLD),
        visual = ColorVisual.WHITE.apply {  style.borderRadius = BorderRadius(18.0)}

    )

    private val randomOrderToggle = ToggleButton(
        posX = 1800, posY = 860,
        width = 50, height = 30
    )
    private val randomOrderLabel = Label(
        posX = 1500, posY = 860,
        width = 350, height = 30,
        text = "Randomized start order",
        font = Font(size = 14)
    )

    private val advancedVariantToggle = ToggleButton(
        posX = 1800, posY = 915,
        width = 50, height = 30
    )
    private val advancedVariantLabel = Label(
        posX = 1500, posY = 900,
        width = 350, height = 60,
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
        width = 400, height = 300,
        text = "Joined Players: \n",
        font = Font(size = 20),
        alignment = Alignment.TOP_LEFT
    )

    init {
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

        joinButton.onMouseClicked = {
            val name = nameInput.text.trim()
            val sessionID = sessionIdInput.text.trim()
            if (name.isNotEmpty() && sessionID.isNotEmpty()) {
                val botType = when {
                    joinEasyToggle.isSelected -> PlayerType.EASY_BOT
                    joinHardToggle.isSelected -> PlayerType.HARD_BOT
                    else -> PlayerType.HOTSEAT
                }
                rootService.networkService.localPlayerType = botType
                rootService.networkService.joinGame("sopra25", name, sessionID)
            }
        }

        startGameButton.onMouseClicked = {
            val networkService = rootService.networkService
            val client = networkService.client
            if (client != null && networkService.connectionState == ConnectionState.WAITING_FOR_GUEST) {
                val hostName = client.playerName
                val guestNames = client.otherPlayersNames ?: emptyList()
                networkService.sendInitMessage(hostName, guestNames)
            }
        }

        exitButton.onMouseClicked = {
            rootService.networkService.disconnect()
        }

        addComponents(
            sessionIdLabel, hostGameButton,
            sessionIdInput, joinButton,nameInput,
            easyBotLabel, hardBotLabel,
            hostEasyToggle, hostHardToggle,
            joinEasyToggle, joinHardToggle,
            startGameButton, exitButton,
            randomOrderToggle, randomOrderLabel,
            advancedVariantToggle, advancedVariantLabel,
            joinedPlayersLabel
        )

        hostGameButton.onMouseClicked = {
            generateNewCode()
            joinedPlayersLabel.text = "Joined Players: \n"
            rootService.networkService.hostGame("SoFarAway", nameInput.text,
                sessionIdLabel.text)
        }

        joinButton.onMouseClicked = {
            if (sessionIdInput.text.trim().isEmpty()) {
                throw IllegalArgumentException("you must enter a valid session Id")
            }
            rootService.networkService.joinGame("SoFarAway", nameInput.text,
                sessionIdInput.text.uppercase())
        }
    }

    override fun refreshConnectionState(newState: ConnectionState) {
        val client = rootService.networkService.client
        if (client != null) {
            val sessionID = client.sessionID
            if (sessionID != null) {
                sessionIdLabel.text = "Session ID: $sessionID"
                sessionIdInput.text = sessionID
            }
        }
    }

    override fun refreshAfterPlayerJoined(sender: String) {
            joinedPlayersLabel.text += "$sender\n"
    }

    fun generateNewCode() {
        val chars = (('0'..'9') + ('a'..'z')).filter { it !in setOf('i', 'l', '0', 'o', 's', '5') }
        val code = (1..4).map { chars.random() }.joinToString("")
        sessionIdLabel.text = code.uppercase()
    }
}