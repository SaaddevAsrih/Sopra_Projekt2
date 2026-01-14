package gui

import service.Refreshable
import service.RootService
import tools.aqua.bgw.components.container.LinearLayout
import tools.aqua.bgw.components.gamecomponentviews.CardView
import tools.aqua.bgw.components.layoutviews.GridPane
import tools.aqua.bgw.components.uicomponents.Button
import tools.aqua.bgw.components.uicomponents.Label
import tools.aqua.bgw.core.Alignment
import tools.aqua.bgw.core.BoardGameScene
import tools.aqua.bgw.util.Font
import tools.aqua.bgw.visual.ColorVisual

class CardsScene(private val rootService: RootService) : BoardGameScene(1920, 1080), Refreshable {

    val backButton = Button(
        posX = 1600, posY = 20,
        width = 200, height = 80,
        text = "Back",
        font = Font(size = 30)
    ).apply {
        visual = ColorVisual.WHITE
    }

    // Region Card Stacks
    val regionCardsStack1 = LinearLayout<CardView>(
        posX = 1400, posY = 150, width = 120, height = 180,
        visual = ColorVisual.TRANSPARENT, alignment = Alignment.CENTER
    )
    val regionCardsStack2 = LinearLayout<CardView>(
        posX = 1400, posY = 340, width = 120, height = 180,
        visual = ColorVisual.TRANSPARENT, alignment = Alignment.CENTER
    )
    val regionCardsStack3 = LinearLayout<CardView>(
        posX = 1400, posY = 530, width = 120, height = 180,
        visual = ColorVisual.TRANSPARENT, alignment = Alignment.CENTER
    )
    val regionCardsStackLabel = Label(
        posX = 1360, posY = 720, width = 200, height = 30,
        text = "RegionCardsStack",
        visual = ColorVisual.TRANSPARENT, alignment = Alignment.CENTER
    )

    // Sanctuary Card Stacks
    val sanctuaryCards1 = LinearLayout<CardView>(
        posX = 1600, posY = 250, width = 120, height = 180,
        visual = ColorVisual.TRANSPARENT, alignment = Alignment.CENTER
    )
    val sanctuaryCards2 = LinearLayout<CardView>(
        posX = 1600, posY = 440, width = 120, height = 180,
        visual = ColorVisual.TRANSPARENT, alignment = Alignment.CENTER
    )
    val sanctuaryCardsStackLabel = Label(
        posX = 1560, posY = 630, width = 200, height = 30,
        text = "SanctuaryCardsStack",
        visual = ColorVisual.TRANSPARENT, alignment = Alignment.CENTER
    )


    // Player 1
    val p1CollectedCards = LinearLayout<CardView>(
        posX = 20, posY = 20, width = 100, height = 150,
        visual = ColorVisual.TRANSPARENT, alignment = Alignment.CENTER
    )


    val p1PlayedCards = GridPane<CardView>(
        posX = 140, posY = 20, columns = 4, rows = 2,
        visual = ColorVisual.TRANSPARENT
    )
    val p1HandLayout = LinearLayout<CardView>(
        posX = 40, posY = 200, width = 400, height = 110,
        visual = ColorVisual.TRANSPARENT, alignment = Alignment.CENTER
    )
    val p1NameLabel = Label(
        posX = 40, posY = 315, width = 400, height = 30, text = "",
        visual = ColorVisual.TRANSPARENT, alignment = Alignment.CENTER
    )
    // Player 2
    val p2CollectedCards = LinearLayout<CardView>(
        posX = 500, posY = 20, width = 100, height = 150,
        visual = ColorVisual.TRANSPARENT, alignment = Alignment.CENTER
    )
    val p2PlayedCards = GridPane<CardView>(
        posX = 620, posY = 20, columns = 4, rows = 2,
        visual = ColorVisual.TRANSPARENT
    )
    val p2HandLayout = LinearLayout<CardView>(
        posX = 520, posY = 200, width = 400, height = 110,
        visual = ColorVisual.TRANSPARENT, alignment = Alignment.CENTER
    )
    val p2NameLabel = Label(
        posX = 520, posY = 315, width = 400, height = 30, text = "",
        visual = ColorVisual.TRANSPARENT, alignment = Alignment.CENTER
    )

    // Player 3
    val p3CollectedCards = LinearLayout<CardView>(
        posX = 20, posY = 380, width = 100, height = 150,
        visual = ColorVisual.TRANSPARENT, alignment = Alignment.CENTER
    )
    val p3PlayedCards = GridPane<CardView>(
        posX = 140, posY = 380, columns = 4, rows = 2,
        visual = ColorVisual.TRANSPARENT
    )
    val p3HandLayout = LinearLayout<CardView>(
        posX = 40, posY = 560, width = 400, height = 110,
        visual = ColorVisual.TRANSPARENT, alignment = Alignment.CENTER
    )
    val p3NameLabel = Label(
        posX = 40, posY = 675, width = 400, height = 30, text = "",
        visual = ColorVisual.TRANSPARENT, alignment = Alignment.CENTER
    )

    // Player 4
    val p4CollectedCards = LinearLayout<CardView>(
        posX = 500, posY = 380, width = 100, height = 150,
        visual = ColorVisual.TRANSPARENT, alignment = Alignment.CENTER
    )
    val p4PlayedCards = GridPane<CardView>(
        posX = 620, posY = 380, columns = 4, rows = 2,
        visual = ColorVisual.TRANSPARENT
    )
    val p4HandLayout = LinearLayout<CardView>(
        posX = 520, posY = 560, width = 400, height = 110,
        visual = ColorVisual.TRANSPARENT, alignment = Alignment.CENTER
    )
    val p4NameLabel = Label(
        posX = 520, posY = 675, width = 400, height = 30, text = "",
        visual = ColorVisual.TRANSPARENT, alignment = Alignment.CENTER
    )

    // Player 5
    val p5CollectedCards = LinearLayout<CardView>(
        posX = 20, posY = 740, width = 100, height = 150,
        visual = ColorVisual.TRANSPARENT, alignment = Alignment.CENTER
    )
    val p5PlayedCards = GridPane<CardView>(
        posX = 140, posY = 740, columns = 4, rows = 2,
        visual = ColorVisual.TRANSPARENT
    )
    val p5HandLayout = LinearLayout<CardView>(
        posX = 40, posY = 920, width = 400, height = 110,
        visual = ColorVisual.TRANSPARENT, alignment = Alignment.CENTER
    )
    val p5NameLabel = Label(
        posX = 40, posY = 1035, width = 400, height = 30, text = "",
        visual = ColorVisual.TRANSPARENT, alignment = Alignment.CENTER
    )

    // Player 6
    val p6CollectedCards = LinearLayout<CardView>(
        posX = 500, posY = 740, width = 100, height = 150,
        visual = ColorVisual.TRANSPARENT, alignment = Alignment.CENTER
    )
    val p6PlayedCards = GridPane<CardView>(
        posX = 620, posY = 740, columns = 4, rows = 2,
        visual = ColorVisual.TRANSPARENT
    )
    val p6HandLayout = LinearLayout<CardView>(
        posX = 520, posY = 920, width = 400, height = 110,
        visual = ColorVisual.TRANSPARENT, alignment = Alignment.CENTER
    )
    val p6NameLabel = Label(
        posX = 520, posY = 1035, width = 400, height = 30, text = "",
        visual = ColorVisual.TRANSPARENT, alignment = Alignment.CENTER
    )


    init {
        background = ColorVisual(255, 255, 255)
        addComponents(
            backButton,
            regionCardsStack1, regionCardsStack2, regionCardsStack3, regionCardsStackLabel,
            sanctuaryCards1, sanctuaryCards2, sanctuaryCardsStackLabel,
            p1CollectedCards, p1PlayedCards, p1HandLayout, p1NameLabel,
            p2CollectedCards, p2PlayedCards, p2HandLayout, p2NameLabel,
            p3CollectedCards, p3PlayedCards, p3HandLayout, p3NameLabel,
            p4CollectedCards, p4PlayedCards, p4HandLayout, p4NameLabel,
            p5CollectedCards, p5PlayedCards, p5HandLayout, p5NameLabel,
            p6CollectedCards, p6PlayedCards, p6HandLayout, p6NameLabel
        )
    }
}