package gui

import service.Refreshable
import service.RootService
import tools.aqua.bgw.components.container.CardStack
import tools.aqua.bgw.components.container.LinearLayout
import tools.aqua.bgw.components.gamecomponentviews.CardView
import tools.aqua.bgw.components.layoutviews.GridPane
import tools.aqua.bgw.components.uicomponents.Button
import tools.aqua.bgw.components.uicomponents.Orientation
import tools.aqua.bgw.core.Alignment
import tools.aqua.bgw.core.BoardGameScene
import tools.aqua.bgw.core.Color
import tools.aqua.bgw.style.BorderRadius
import tools.aqua.bgw.util.Font
import tools.aqua.bgw.visual.ColorVisual

/**
 * scene that represents the game table.
 *
 * @param rootService The central service.
 */
class GameScene(private val rootService: RootService) : BoardGameScene(1920,1080), Refreshable {
    /**
     * saveButton to save the current state of the game
     */
    private val saveButton= Button(
        posX = 1750,
        posY = 10,
        width = 120,
        height = 40,
        text= "save",
        font = Font(size = 20),
        visual= ColorVisual.YELLOW.apply { style.borderRadius= BorderRadius(18.0) }
    )
    /**
     * Visualization of the player's region cards
     */
    val grid = GridPane<CardView>(posX = 400, posY =650, layoutFromCenter = true, rows = 2,
        columns = 4, spacing = 0)
    /**
     * Visualization for 1st Player's hand
     */
    var playerHand: LinearLayout<CardView> = LinearLayout(posX = 700, posY = 950, height = 120, width = 550,
        spacing = -50, alignment = Alignment.CENTER, visual = ColorVisual(0 , 0, 0,0)
    )

    /**
     * The stack that contains the region cards
     */
    val regionCardsStack: CardStack<CardView> = CardStack(
        posX = 700,
        posY = 450,
        height = 120,
        width = 80,
        visual = ColorVisual(0, 0, 0, 0)
    )
    /**
     * The stack that contains the sanctuary cards
     */
    val sanctuaryCardsStack: CardStack<CardView> = CardStack(
        posX = 700,
        posY = 300,
        height = 120,
        width = 80,
        visual = ColorVisual(0, 0, 0, 0)
    )

    /**
     * Region cards from where the player will choose a card
     */
    val tableCards = LinearLayout<CardView>(
        posX = 820,
        posY = 350,
        width = 350,
        height = 150,
        spacing = 0,
        visual = ColorVisual(
            color = Color(0xffffff)
        ),
        orientation = Orientation.HORIZONTAL,
        alignment = Alignment.TOP_LEFT
    )
    init {
        addComponents(saveButton,playerHand,grid,regionCardsStack,sanctuaryCardsStack,tableCards)
    }
}