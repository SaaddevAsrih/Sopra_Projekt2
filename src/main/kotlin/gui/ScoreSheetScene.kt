package gui

import entity.Player
import service.Refreshable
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
 * Scene to show the score of every played region card and collected sanctuary cards
 */

class ScoreSheetScene : MenuScene(1920, 1080), Refreshable {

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

    val startX = 410
    val startY = 140
    val xSpacing = 250
    val cardYSpacing = 75
    val headerHeight = 80

    val nameFont = Font(size = 30, color = Color.BLACK, fontWeight = Font.FontWeight.BOLD)
    val scoreFont = Font(size = 30, color = Color.BLACK)

    init {
        background = ImageVisual("scoreSheet.png")
        addComponents(backEndSceneButton)
    }

    private fun updateScoreSheet(players: List<Player>) {
        // Remove previously added dynamic labels
        displayedLabels.clear()

        players.forEachIndexed { i, player ->

            addNameLabel(i, player)
            addRegionLabel(i, player)
            addSanctuaryScoreLabel(i, player)
            addTotalScoreLabel(i, player)

        }
    }

    private fun addNameLabel(i: Int, player: Player){

        val playerX = startX + (i * xSpacing)

        val nameLabel = Label(
            posX = playerX,
            posY = startY,
            width = 150,
            height = 60,
            text = player.name,
            font = nameFont,
            visual = ColorVisual(255, 255, 255, 150).apply { transparency = 0.0 },
            alignment = Alignment.CENTER
        )
        addComponents(nameLabel)
        displayedLabels.add(nameLabel)
    }

    private fun addRegionLabel(i: Int, player: Player){

        val playerX = startX + (i * xSpacing)

        player.regionPile.asReversed().forEachIndexed { j, card ->
            val scoreY = startY + headerHeight + (j * cardYSpacing)

            val scoreLabel = Label(
                posX = playerX,
                posY = scoreY,
                width = 150,
                height = 60,
                text = "${card.collectedPoints}",
                font = scoreFont,
                visual = ColorVisual(255, 255, 255, 150).apply {
                    transparency = 0.0 },
                alignment = Alignment.CENTER
            )
            addComponents(scoreLabel)
            displayedLabels.add(scoreLabel)
        }
    }

    private fun addSanctuaryScoreLabel(i: Int, player: Player){

        val playerX = startX + (i * xSpacing)

        var scoreSanct = 0

        player.sanctuaryPile.forEach {
            scoreSanct += it.collectedPoints
        }
        val sanctuaryScoreLabel = Label(
            posX = playerX,
            posY = 830,
            width = 150,
            height = 60,
            text = "$scoreSanct",
            font = scoreFont,
            visual = ColorVisual(255, 255, 255, 150).apply {
                transparency = 0.0 },
            alignment = Alignment.CENTER
        )
        addComponents(sanctuaryScoreLabel)
    }

    private fun addTotalScoreLabel(i: Int, player: Player){

        val playerX = startX + (i * xSpacing)

        val totalScoreLabel = Label(
            posX = playerX,
            posY = 915,
            width = 150,
            height = 60,
            text = "${player.score}",
            font = scoreFont,
            visual = ColorVisual(255, 255, 255, 150).apply {
                transparency = 0.0 },
            alignment = Alignment.CENTER
        )
        addComponents(totalScoreLabel)
    }

    override fun refreshAfterGameEnd(playerList: List<Player>) {
        updateScoreSheet(playerList)
    }
}