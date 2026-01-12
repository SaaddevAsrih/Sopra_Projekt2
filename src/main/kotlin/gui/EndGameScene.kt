package gui

import service.Refreshable
import service.RootService
import tools.aqua.bgw.components.uicomponents.Button
import tools.aqua.bgw.components.uicomponents.Label
import tools.aqua.bgw.core.Alignment
import tools.aqua.bgw.core.Color
import tools.aqua.bgw.core.MenuScene
import tools.aqua.bgw.util.Font
import tools.aqua.bgw.visual.ColorVisual

/**
 * scene displayed when the game has finished.
 *
 * @param rootService The central service.
 */
class EndGameScene(private val rootService: RootService) : MenuScene(1920, 1080), Refreshable {
    val backToStartGameButton = Button(
        posX = 750,
        posY = 900,
        width = 400,
        height = 100,
        text = "Back to Start Game",
        font = Font(
            size = 40,
            color = Color(0x000000),
            family = "Arial",
            fontWeight = Font.FontWeight.NORMAL,
            fontStyle = Font.FontStyle.NORMAL
        ),
        alignment = Alignment.CENTER,
        isWrapText = false,
        visual = ColorVisual(
            color = Color(0xFFFFFF)
        )
    )
    val titleFont = Font(size = 80, color = Color(0xDC143C), family = "Arial")
    val titleLabel = Label(
        posX = 0, posY = 100,
        width = 1920, height = 100,
        text = "Game Over !",
        font = titleFont,
        alignment = Alignment.CENTER
    )

    val closeButton = Button(
        posX = 1800, posY = 50,
        width = 60, height = 60,
        text = "X",
        font = Font(size = 30)
    ).apply {
        visual = ColorVisual.WHITE
    }
    private val winnerLabel = Label(
        posX = 0, posY = 200,
        width = 1920, height = 60,
        text = "",
        font = Font(size = 40, color = Color.BLACK, family = "Arial"),
        alignment = Alignment.CENTER
    )
    init {
        background = ColorVisual(255, 255, 255)
        opacity = 1.0
        addComponents(titleLabel, winnerLabel, backToStartGameButton, closeButton)
    }

}