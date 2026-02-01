package gui

import entity.Player
import service.Refreshable
import service.RootService
import tools.aqua.bgw.components.uicomponents.Button
import tools.aqua.bgw.components.uicomponents.Label
import tools.aqua.bgw.core.Alignment
import tools.aqua.bgw.core.Color
import tools.aqua.bgw.core.MenuScene
import tools.aqua.bgw.style.BorderRadius
import tools.aqua.bgw.util.Font
import tools.aqua.bgw.visual.ColorVisual
import tools.aqua.bgw.visual.ImageVisual

/**
 * scene displayed when the game has finished.
 */
class EndGameScene : MenuScene(1920, 1080), Refreshable {

    private val p1Label = Label(
        posX = 750, posY = 215, width = 600, height = 80,
        font = Font(size = 35, color = Color(0x6D5D8E), fontWeight = Font.FontWeight.BOLD),
        alignment = Alignment.CENTER_LEFT
    )
    private val p2Label = Label(
        posX = 750, posY = 350, width = 600, height = 80,
        font = Font(size = 35, color = Color(0x6D5D8E), fontWeight = Font.FontWeight.BOLD),
        alignment = Alignment.CENTER_LEFT
    )
    private val p3Label = Label(
        posX = 750, posY = 465, width = 600, height = 80,
        font = Font(size = 35, color = Color(0x6D5D8E), fontWeight = Font.FontWeight.BOLD),
        alignment = Alignment.CENTER_LEFT
    )
    private val p4Label = Label(
        posX = 750, posY = 610, width = 600, height = 80,
        font = Font(size = 35, color = Color(0x6D5D8E), fontWeight = Font.FontWeight.BOLD),
        alignment = Alignment.CENTER_LEFT
    )
    private val p5Label = Label(
        posX = 750, posY = 725, width = 600, height = 80,
        font = Font(size = 35, color = Color(0x6D5D8E), fontWeight = Font.FontWeight.BOLD),
        alignment = Alignment.CENTER_LEFT
    )
    private val p6Label = Label(
        posX = 750, posY = 840, width = 600, height = 80,
        font = Font(size = 35, color = Color(0x6D5D8E), fontWeight = Font.FontWeight.BOLD),
        alignment = Alignment.CENTER_LEFT
    )

    private val playerLabels = listOf(p1Label, p2Label, p3Label, p4Label, p5Label, p6Label)

    val backToStartGameButton = Button(
        posX = 1580,
        posY = 1000,
        width = 300,
        height = 80,
        text = "Back to Start",
        font = Font(
            size = 40,
            color = Color(0x6D5D8E),
            family = "Arial",
            fontWeight = Font.FontWeight.BOLD,
            fontStyle = Font.FontStyle.NORMAL
        ),
        alignment = Alignment.CENTER,
        isWrapText = false,
        visual = ColorVisual.WHITE.apply { style.borderRadius= BorderRadius(18.0) }
    )

    val resultButton = Button(
        posX = 100,
        posY = 1000,
        width = 300,
        height = 80,
        text = "Score Sheet",
        font = Font(
            size = 40,
            color = Color(0x6D5D8E),
            family = "Arial",
            fontWeight = Font.FontWeight.BOLD,
            fontStyle = Font.FontStyle.NORMAL
        ),
        alignment = Alignment.CENTER,
        isWrapText = false,
        visual = ColorVisual.WHITE.apply { style.borderRadius= BorderRadius(18.0) }
    )


    val closeButton = Button(
        posX = 1850, posY = 20,
        width = 60, height = 60,
        text = "X",
        font = Font(size = 40)
    ).apply {
        visual = ColorVisual.WHITE.apply { transparency = 0.0 }
    }

    init {
        background = ImageVisual("leaderboard.png")
        opacity = 1.0
        addComponents(p1Label, p2Label, p3Label, p4Label, p5Label,
            p6Label, backToStartGameButton, closeButton, resultButton)
    }

    override fun refreshAfterGameEnd(playerList: List<Player>) {
        val sortedPlayers = playerList.sortedWith(
            compareByDescending<Player> { it.score }
                .thenBy { it.regionPile.minOfOrNull { card -> card.explorationTime } ?: Int.MAX_VALUE }
        )
        playerLabels.forEach { it.text = "" }

        sortedPlayers.forEachIndexed { index, player ->
            if (index < playerLabels.size) {
                playerLabels[index].text = "      ${player.name} has scored ${player.score} Points"
            }
        }
    }
}