package gui

import entity.Player
import entity.PlayerType
import service.Refreshable
import service.RootService
import tools.aqua.bgw.components.uicomponents.Button
import tools.aqua.bgw.components.uicomponents.Label
import tools.aqua.bgw.components.uicomponents.TextField
import tools.aqua.bgw.components.uicomponents.ToggleButton
import tools.aqua.bgw.core.Alignment
import tools.aqua.bgw.core.Color
import tools.aqua.bgw.core.MenuScene
import tools.aqua.bgw.style.BlurFilter
import tools.aqua.bgw.style.BorderRadius
import tools.aqua.bgw.util.Font
import tools.aqua.bgw.visual.ColorVisual
import tools.aqua.bgw.visual.ImageVisual

/**
 * scene displayed when the program starts.
 *
 * @param rootService The central service.
 */
class StartGameScene (private val rootService: RootService): MenuScene(1920,1080), Refreshable {

    val labelFont = Font(size = 20, color = Color(0x000000))
    val buttonFont = Font(size = 20)


    val p1Input = TextField(
        posX = 710, posY = 250,
        width = 400, height = 50,
        prompt = "Enter player name here"
    )

    val botToggle = ToggleButton(
        posX = 1150, posY = 250,
        width = 80, height = 50
    )

    val hardToggle = ToggleButton(
        posX = 1250, posY = 250,
        width = 80, height = 50
    )

    val easyLabel = Label(
        posX = 1130, posY = 190,
        width = 80, height = 50,
        visual = ImageVisual("easy.png")
    )

    val hardLabel = Label(
        posX = 1230, posY = 190,
        width = 80, height = 50,
        visual = ImageVisual("hard.png")
    )

    val addPlayerButton = Button(
        posX = 860, posY = 315,
        width = 200, height = 50,
        text = "+ Add player",
        font = buttonFont,
        visual = ColorVisual.TRANSPARENT.apply { style.borderRadius= BorderRadius(18.0) }
    )


    val startButton = Button(
        posX = 810, posY = 800,
        width = 300, height = 80,
        text = "Start Game",
        font = Font(size = 30),
        visual = ColorVisual.WHITE.apply { style.borderRadius= BorderRadius(18.0) }
    )

    val loadButton = Button(
        posX = 810, posY = 900,
        width = 300, height = 80,
        text = "Load Game",
        font = Font(size = 30),
        visual = ColorVisual.WHITE.apply { style.borderRadius= BorderRadius(18.0) }
    )


    val networkLabel = Label(
        posX = 1450, posY = 650,
        width = 280, height = 40,
        text = "network mode",
        alignment = Alignment.CENTER_RIGHT,
        font = labelFont
    )
    val networkToggle = ToggleButton(
        posX = 1800, posY = 650,
        width = 60, height = 40,
        text = ""
    )

    val randomOrderLabel = Label(
        posX = 1450, posY = 710,
        width = 280, height = 40,
        text = "Randomized start order",
        alignment = Alignment.CENTER_RIGHT,
        font = labelFont
    )
    val randomOrderToggle = ToggleButton(
        posX = 1800, posY = 710,
        width = 60, height = 40,
        text = ""
    )
    val advancedLabel = Label(
        posX = 1400, posY = 770,
        width = 330, height = 60,
        text = "Advanced variant\n(5 starting cards)",
        alignment = Alignment.CENTER_RIGHT,
        font = labelFont
    )
    val advancedToggle = ToggleButton(
        posX = 1800, posY = 770,
        width = 60, height = 40,
        text = ""
    )


    val closeButton = Button(
        posX = 1850, posY = 20,
        width = 60, height = 60,
        text = "X",
        font = Font(size = 40, Color.WHITE)
    ).apply {
        visual = ColorVisual.WHITE.apply { transparency = 0.0 }
    }


    private val playerInputs = mutableListOf<Triple<TextField, ToggleButton, ToggleButton>>()
    private val maxPlayers= 6
    private val inputYSTART = 250
    private val inputYOffset = 65

    init {
        background = ImageVisual("gameBackground.png").apply { filters.blur = BlurFilter(5.0) }
        opacity = 1.0


        playerInputs.add(Triple(p1Input, botToggle, hardToggle))

        botToggle.onSelectionChanged = { isSelected ->
            if (isSelected) {
                hardToggle.isSelected = false
                hardToggle.isDisabled = true
            } else {
                hardToggle.isDisabled = false
            }
        }
        hardToggle.onSelectionChanged = { isSelected ->
            if (isSelected) {
                botToggle.isSelected = false
                botToggle.isDisabled = true
            } else {
                botToggle.isDisabled = false
            }
        }

        addComponents(
            p1Input, botToggle, hardToggle, hardLabel, easyLabel, addPlayerButton,
            startButton, loadButton,
            networkLabel, networkToggle,
            randomOrderLabel, randomOrderToggle,
            advancedLabel, advancedToggle,
            closeButton
        )

        // Event Listeners
        addPlayerButton.onMouseClicked = {
            addPlayerInput()
        }

        startButton.onMouseClicked = {

            // Collect Players
            val players = mutableListOf<Player>()
            for ((input, easyToggle, hardToggle) in playerInputs) {
                val name = input.text.trim()
                if (name.isNotEmpty()) {
                    val type = when {
                        easyToggle.isSelected -> PlayerType.EASY_BOT
                        hardToggle.isSelected -> PlayerType.HARD_BOT
                        else -> PlayerType.HOTSEAT
                    }
                    players.add(Player(name, type))
                }
            }


            val isHotSeat = !networkToggle.isSelected

            rootService.gameService.startGame(
                playerList = players,
                hotSeat = isHotSeat,
                advancedMode = advancedToggle.isSelected,
                randomOrder = randomOrderToggle.isSelected
            )


        }

        loadButton.onMouseClicked = {
            rootService.playerActionService.load()
        }

    }

    private fun addPlayerInput() {
        if (playerInputs.size >= maxPlayers) return

        val currentCount = playerInputs.size
        val newY = inputYSTART + (currentCount * inputYOffset)

        val nameInput = TextField(
            posX = 710, posY = newY,
            width = 400, height = 50,
            prompt = "Enter player name here"
        )

        val botToggle = ToggleButton(
            posX = 1150, posY = newY,
            width = 80, height = 50
        )
        val hardToggle = ToggleButton(
            posX = 1250, posY = newY,
            width = 80, height = 50
        )

        botToggle.onSelectionChanged = { isSelected ->
            if (isSelected) {
                hardToggle.isSelected = false
                hardToggle.isDisabled = true
            } else {
                hardToggle.isDisabled = false
            }
        }
        hardToggle.onSelectionChanged = { isSelected ->
            if (isSelected) {
                botToggle.isSelected = false
                botToggle.isDisabled = true
            } else {
                botToggle.isDisabled = false
            }
        }

        addComponents(nameInput, botToggle, hardToggle)
        playerInputs.add(Triple(nameInput, botToggle, hardToggle))


        addPlayerButton.posY = (newY + inputYOffset).toDouble()
    }
}