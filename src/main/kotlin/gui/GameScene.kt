package gui

import service.Refreshable
import service.RootService
import tools.aqua.bgw.components.container.CardStack
import tools.aqua.bgw.components.container.LinearLayout
import tools.aqua.bgw.components.gamecomponentviews.CardView
import tools.aqua.bgw.components.layoutviews.GridPane
import tools.aqua.bgw.components.uicomponents.Button
import tools.aqua.bgw.core.Alignment
import tools.aqua.bgw.core.BoardGameScene
import tools.aqua.bgw.style.BorderRadius
import tools.aqua.bgw.style.Cursor
import tools.aqua.bgw.util.Font
import tools.aqua.bgw.visual.ColorVisual
import tools.aqua.bgw.visual.ImageVisual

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
        posY = 20,
        width = 130,
        height = 50,
        text= "save",
        font = Font(size = 25,
            fontWeight = Font.FontWeight.BOLD),
        visual= ColorVisual.YELLOW.apply { style.borderRadius= BorderRadius(18.0) }
    )

    val seeAllTableButton = Button(
        posX = 1550,
        posY = 960,
        width = 250,
        height = 80,
        text = "See All Table",
        font = Font(size = 30),
        visual = ColorVisual.CYAN.apply { style.borderRadius = BorderRadius(18.0) }
    )
    /**
     * Visualization of the player's region cards
     */
    val grid = GridPane<CardView>(
        posX = 960,
        posY = 650,
        rows = 2,
        columns = 4,
        spacing = 5
    )
    /**
     * Visualization for Player's hand
     */
    var playerHand: LinearLayout<CardView> = LinearLayout(
        posX = 685,
        posY = 930,
        height = 140,
        width = 550,
        spacing = 5,
        alignment = Alignment.CENTER,
        visual = ColorVisual(0 , 0, 0,0)
    )

    /**
     * The stack that contains the region cards
     */
    val regionCardsStack: CardStack<CardView> = CardStack(
        posX = 400,
        posY = 400,
        height = 200,
        width = 130,
        visual = ColorVisual(0, 0, 0, 0)
    )
    /**
     * The stack that contains the sanctuary cards
     */
    val sanctuaryCardsStack: CardStack<CardView> = CardStack(
        posX = 400,
        posY = 200,
        height = 200,
        width = 130,
        visual = ColorVisual(0, 0, 0, 0)
    )

    /**
     * Region cards from where the player will choose a card
     */
    val tableCards = GridPane<CardView>(
        posX = 960,
        posY = 200,
        layoutFromCenter = true,
        rows = 2,
        columns = 4,
        spacing = 30
    )

    /**
     * Undo button
     */
    private val undoButton = Button(
        posX = 50,
        posY = 20,
        width = 50,
        height = 40,
        visual = ImageVisual("leftArrow.jpg", 241, 182).apply { style.cursor = Cursor.POINTER }
    )

    /**
     * Redo button
     */
    private val redoButton = Button(
        posX = 130,
        posY = 20,
        width = 50,
        height = 40,
        visual = ImageVisual("rightArrow.jpg", 241, 184).apply { style.cursor = Cursor.POINTER }
    )

    init {
        addComponents(saveButton,seeAllTableButton, playerHand,grid,regionCardsStack,
            sanctuaryCardsStack,tableCards, undoButton, redoButton)

        // Add sample cards for visualization
        addSampleCards()
    }

    private fun addSampleCards() {

        val cardImageLoader = CardImageLoader()
        // Region Cards (Ids 0-67) - Add to Stack
        for (i in 0..4) {
            val card = createCard(i, cardImageLoader)
            regionCardsStack.add(card)
        }

        // Sanctuary Cards (Ids 68-112) - Add to Stack
        for (i in 68..72) {
            val card = createCard(i, cardImageLoader)
            sanctuaryCardsStack.add(card)
        }

        // Player Hand - Add some region cards
        for (i in 10..12) {
            val card = createCard(i, cardImageLoader)
            playerHand.add(card)
        }

        // Table Cards - Add some region cards
        for (col in 0 until 4) {
            val card = createCard(20 + col, cardImageLoader)
            tableCards[col, 0] = card.apply { scale = 1.2 }
        }

        // Grid - Add various cards
        var cardId = 30
        for (row in 0 until 1) {
            for (col in 0 until 4) {
                if (cardId <= 112) {
                    val card = createCard(cardId, cardImageLoader)
                    grid[col, row] = card
                    cardId++
                }
            }
        }
    }

    private fun createCard(id: Int, cardImageLoader: CardImageLoader): CardView {
        val front = cardImageLoader.getCardImage(id)
        val isSanctuary = cardImageLoader.isSanctuary(id)
        val back = cardImageLoader.getBackside(isSanctuary)

        return if (id in 0..67) CardView(
            height = 120,
            width = 120,
            front = front,
            back = back
        ).apply { this.showFront()} else CardView(
            height = 145,
            width = 95,
            front = front,
            back = back
        ).apply { this.showFront() }
    }
}