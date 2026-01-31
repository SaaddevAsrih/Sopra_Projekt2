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

class ScoreSheetScene(private val rootService: RootService) : MenuScene(1920, 1080), Refreshable {

    private val displayedLabels = mutableListOf<Label>()

    val backEndSceneButton = Button(
        posX = 1580,
        posY = 1000,
        width = 300,
        height = 80,
        text = "Back",
        font = Font(
            size = 40,
            color = Color(0x6D5D8E),
            family = "Arial",
            fontWeight = Font.FontWeight.BOLD,
            fontStyle = Font.FontStyle.NORMAL
        ),
        alignment = Alignment.CENTER,
        isWrapText = false,
        visual = ColorVisual.WHITE.apply { style.borderRadius = BorderRadius(18.0) }
    )

    init {
        background = ImageVisual("scoreSheet.png")
        addComponents(backEndSceneButton)
    }

    private fun updateScoreSheet(players: List<Player>) {
        // Remove previously added dynamic labels
        displayedLabels.clear()

        val startX = 600
        val startY = 200
        val xSpacing = 80
        val cardYSpacing = 70
        val headerHeight = 80

        val nameFont = Font(size = 30, color = Color.BLACK, fontWeight = Font.FontWeight.BOLD)
        val scoreFont = Font(size = 25, color = Color.BLACK)

        players.forEachIndexed { i, player ->
            val playerX = startX + (i * xSpacing)
            
            // 1. Player Name Label
            val nameLabel = Label(
                posX = playerX,
                posY = startY,
                width = 65,
                height = 60,
                text = player.name,
                font = nameFont,
                visual = ColorVisual(255, 255, 255, 150).apply
                                                                    { style.borderRadius = BorderRadius(10.0) },
                alignment = Alignment.CENTER
            )
            addComponents(nameLabel)
            displayedLabels.add(nameLabel)

            // 2. Region Card Scores Labels
            player.regionPile.forEachIndexed { j, card ->
                val scoreY = startY + headerHeight + (j * cardYSpacing)
                
                val scoreLabel = Label(
                    posX = playerX,
                    posY = scoreY,
                    width = 250,
                    height = 50,
                    text = "${card.collectedPoints}",
                    font = scoreFont,
                    visual = ColorVisual(255, 255, 255, 150).apply { style.borderRadius = BorderRadius(10.0) },
                    alignment = Alignment.CENTER
                )
                addComponents(scoreLabel)
                displayedLabels.add(scoreLabel)
            }
        }
    }

    override fun refreshAfterGameEnd(playerList: List<Player>) {
        updateScoreSheet(playerList)
    }

    override fun refreshAfterGameStart() {
        val game = rootService.currentGame
        if (game != null) {
            updateScoreSheet(game.players)
        }
    }
}