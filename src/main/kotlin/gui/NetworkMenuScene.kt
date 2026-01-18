package gui

import service.Refreshable
import service.RootService
import tools.aqua.bgw.components.uicomponents.*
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

        private val hostGameButton = Button(
            posX = 860, posY = 350,
            width = 200, height = 50,
            text = "Host Game",
            font = Font(size = 20, fontWeight = Font.FontWeight.BOLD),
            visual = ColorVisual.WHITE.apply {  style.borderRadius = BorderRadius(18.0)}

        )

        private val playerListLabel = Label(
            posX = 810, posY = 350,
            width = 300, height = 200,
            text = "Bob has joined the game",
            font = Font(size = 18)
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
            posX = 1700, posY = 860,
            width = 50, height = 30
        )
        private val randomOrderLabel = Label(
            posX = 1500, posY = 860,
            width = 200, height = 30,
            text = "Randomized start order",
            font = Font(size = 14)
        )

        private val advancedVariantToggle = ToggleButton(
            posX = 1700, posY = 915,
            width = 50, height = 30
        )
        private val advancedVariantLabel = Label(
            posX = 1500, posY = 900,
            width = 200, height = 60,
            text = "Advanced variant (5 starting cards)",
            font = Font(size = 14)
        )

        init {
            background = ImageVisual("GameBackground.png")
            opacity = 1.0
            addComponents(
                sessionIdInput, joinButton,
                hostGameButton, playerListLabel,
                startGameButton, exitButton,
                randomOrderToggle, randomOrderLabel,
                advancedVariantToggle, advancedVariantLabel
            )
        }
    }
