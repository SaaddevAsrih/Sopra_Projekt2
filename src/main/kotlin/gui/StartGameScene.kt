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
import tools.aqua.bgw.util.Font
import tools.aqua.bgw.visual.ColorVisual

/**
 * scene displayed when the program starts.
 *
 * @param rootService The central service.
 */
class StartGameScene (private val rootService: RootService): MenuScene(1920,1080), Refreshable {

    val titleFont = Font(size = 80, color = Color(0xDC143C), family = "Arial") // Red
    val labelFont = Font(size = 20, color = Color(0x000000))
    val buttonFont = Font(size = 20)


    val titleLabel = Label(
        posX = 0, posY = 50,
        width = 1920, height = 100,
        text = "Faraway",
        font = titleFont,
        alignment = Alignment.CENTER
    )


    val p1Input = TextField(
        posX = 710, posY = 250,
        width = 400, height = 50,
        prompt = "Enter player name here"
    )

    val botToggle = ToggleButton(
        posX = 1130, posY = 250,
        width = 80, height = 50,
        text = "bot"
    )

    val addPlayerButton = Button(
        posX = 860, posY = 315,
        width = 200, height = 50,
        text = "+ Add player",
        font = buttonFont
    ).apply {
        visual = ColorVisual.TRANSPARENT
    }


    val startButton = Button(
        posX = 810, posY = 800,
        width = 300, height = 80,
        text = "Start Game",
        font = Font(size = 30)
    ).apply {
        visual = ColorVisual.WHITE
    }

    val loadButton = Button(
        posX = 810, posY = 900,
        width = 300, height = 80,
        text = "Load Game",
        font = Font(size = 30)
    ).apply {
        visual = ColorVisual.WHITE
    }


    val networkLabel = Label(
        posX = 1450, posY = 800,
        width = 280, height = 40,
        text = "network mode",
        alignment = Alignment.CENTER_RIGHT,
        font = labelFont
    )
    val networkToggle = ToggleButton(
        posX = 1800, posY = 800,
        width = 60, height = 40,
        text = ""
    )

    val randomOrderLabel = Label(
        posX = 1450, posY = 860,
        width = 280, height = 40,
        text = "Randomized start order",
        alignment = Alignment.CENTER_RIGHT,
        font = labelFont
    )
    val randomOrderToggle = ToggleButton(
        posX = 1800, posY = 860,
        width = 60, height = 40,
        text = ""
    )
    val advancedLabel = Label(
        posX = 1400, posY = 920,
        width = 330, height = 60,
        text = "Advanced variant\n(5 startcards)",
        alignment = Alignment.CENTER_RIGHT,
        font = labelFont
    )
    val advancedToggle = ToggleButton(
        posX = 1800, posY = 920,
        width = 60, height = 40,
        text = ""
    )


    val closeButton = Button(
        posX = 1800, posY = 50,
        width = 60, height = 60,
        text = "X",
        font = Font(size = 30)
    ).apply {
        visual = ColorVisual.WHITE
    }



    private val playerInputs = mutableListOf<Pair<TextField, ToggleButton>>()
    private val maxPlayers= 6
    private val inputYSTART = 250
    private val inputYOffset = 65

    init {
        background = ColorVisual(255, 255, 255)
        opacity = 1.0


        playerInputs.add(p1Input to botToggle)

        addComponents(
            titleLabel,
            p1Input, botToggle, addPlayerButton,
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
            for ((input, toggle) in playerInputs) {
                val name = input.text.trim()
                if (name.isNotEmpty()) {
                    val type = if (toggle.isSelected) PlayerType.EASY_BOT else PlayerType.HOTSEAT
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
            posX = 1130, posY = newY,
            width = 80, height = 50,
            text = "bot"
        )

        addComponents(nameInput, botToggle)
        playerInputs.add(nameInput to botToggle)


        addPlayerButton.posY = (newY + inputYOffset).toDouble()
    }
}