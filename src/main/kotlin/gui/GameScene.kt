package gui

import entity.Player
import entity.RegionCard
import entity.CardLoaderNew
import entity.SanctuaryCard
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
     * Visualization of the player's sanctuary cards
     */
    /**
     * Visualization of the player's sanctuary cards
     */
    val sanctuaryGrid = LinearLayout<CardView>(
        posX = 1500,
        posY = 650,
        height = 145,
        width = 400,
        spacing = 5,
        alignment = Alignment.CENTER_LEFT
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

    private val cardImageLoader = CardImageLoader()



    init {
        addComponents(saveButton, seeAllTableButton, playerHand, grid, sanctuaryGrid, regionCardsStack,
            sanctuaryCardsStack, tableCards, undoButton, redoButton)
    }

    override fun refreshAfterGameStart() {
        val game = rootService.currentGame
        checkNotNull(game) { "No active game found." }

        val player = game.players[game.currentPlayer]

        // Clear all components
        playerHand.clear()
        clearGrid(grid)
        sanctuaryGrid.clear()
        clearGrid(tableCards)
        regionCardsStack.clear()
        sanctuaryCardsStack.clear()

        // Populate Player Hand
        player.playerHand.forEach { card ->
            val cardView = createCardView(card)
            cardView.showFront()
            playerHand.add(cardView)
        }

        // Populate Player Region Grid (Played Cards)
        player.regionPile.forEachIndexed { index, card ->
            val cardView = createCardView(card)
            cardView.showFront()

            // Played cards are eventually revealed
            val col = index % 4
            val row = index / 4
             if (row < 2) {
                grid[col, row] = cardView
            }
        }

        // Populate Sanctuary Grid
        player.sanctuaryPile.forEach { card ->
            val cardView = createCardView(card)
            cardView.showFront()
            sanctuaryGrid.add(cardView)
        }

        // Populate Draw Stacks
        game.regionDrawPile.forEach { card ->
            val cardView = createCardView(card)
            cardView.showFront()

            regionCardsStack.add(cardView)
        }

        game.sanctuaryDrawPile.forEach { card ->
            val cardView = createCardView(card)
            cardView.showFront()
            sanctuaryCardsStack.add(cardView)
        }

        // Populate Table (Region Choice / River)
        game.regionChoice.forEachIndexed { index, card ->
            val cardView = createCardView(card)
            cardView.showFront()
            // TableCards is 4x2 grid.
            val col = index % 4
            val row = index / 4
            tableCards[col, row] = cardView
        }
    }



    override fun refreshAfterRoundStart() {
        refreshAfterGameStart()
    }

    override fun refreshAfterNextTurn() {
        refreshAfterGameStart()
    }

    override fun refreshAfterRegionCardPlayed(card: RegionCard, player: Player) {
        val game = rootService.currentGame
        checkNotNull(game) { "No active game found." }

        // Only update if it is the current player's turn/view
        if (player != game.players[game.currentPlayer]) return

        val cardId = card.explorationTime - 1
        val targetFrontVisual = cardImageLoader.getCardImage(cardId)

        // Find existing card view in hand
        var foundCardView: CardView? = null
        for (component in playerHand.components) {
            if (component.frontVisual == targetFrontVisual) {
                foundCardView = component
                break
            }
        }

        if (foundCardView != null) {
            playerHand.remove(foundCardView)
            
            // Show back (Face down until revealed)
            foundCardView.showBack()
            
            val roundIndex = game.roundCounter - 1
            if (roundIndex in 0..7) {
                val col = roundIndex % 4
                val row = roundIndex / 4
                grid[col, row] = foundCardView
            }
        }
    }

    override fun refreshAfterSanctuaryPlaced(card: SanctuaryCard, player: Player) {
        val game = rootService.currentGame
        checkNotNull(game) { "No active game found." }
        
        if (player != game.players[game.currentPlayer]) return

        val cardView = createCardView(card)
        cardView.showFront()
        
        // Find next empty spot or append
        sanctuaryGrid.add(cardView)
    }

    override fun refreshAfterRegionCardDrawn(card: RegionCard, player: Player) {
         val game = rootService.currentGame
        checkNotNull(game) { "No active game found." }
        
        if (player != game.players[game.currentPlayer]) return

        val cardView = createCardView(card)
        cardView.showFront()
        playerHand.add(cardView)

        val cardId = card.explorationTime - 1
        val targetVisual = cardImageLoader.getCardImage(cardId)
        
        var foundInTable: CardView? = null

        for (r in 0..tableCards.rows - 1) {
            for (c in 0..tableCards.columns - 1) {
                if (grid[c, r] == targetVisual) {
                    foundInTable = grid[c, r]
                }
            }
        }
        foundInTable?.removeFromParent()
    }

    override fun refreshAfterRegionCardRevealed() {
        val game = rootService.currentGame
        checkNotNull(game) { "No active game found." }

        val roundIndex = game.roundCounter - 1
        if (roundIndex in 0..7) {
            val col = roundIndex % 4
            val row = roundIndex / 4
            val cardView = grid[col, row]
            cardView?.showFront()
        }
    }



    private fun createCardView(card: SanctuaryCard): CardView {
        val id = card.id
        val front = cardImageLoader.getCardImage(id)
        val isSanctuary = cardImageLoader.isSanctuary(id)
        val back = cardImageLoader.getBackside(isSanctuary)
        return CardView(height = 145, width = 95, front = front, back = back)
    }

    private fun createCardView(card: RegionCard): CardView {
        val id = card.explorationTime - 1
        val front = cardImageLoader.getCardImage(id)
        val isSanctuary = cardImageLoader.isSanctuary(id)
        val back = cardImageLoader.getBackside(isSanctuary)
        return CardView(height = 150, width = 150, front = front, back = back)
    }

    private fun clearGrid(grid: GridPane<CardView>) {
        for (col in 0 until grid.columns) {
            for (row in 0 until grid.rows) {
                grid[col, row] = null
            }
        }
    }
}