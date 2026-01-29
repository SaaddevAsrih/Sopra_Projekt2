package gui

import entity.Player
import entity.PlayerType
import entity.RegionCard
import entity.SanctuaryCard
import service.Refreshable
import service.RootService
import tools.aqua.bgw.components.container.CardStack
import tools.aqua.bgw.components.container.LinearLayout
import tools.aqua.bgw.components.gamecomponentviews.CardView
import tools.aqua.bgw.components.layoutviews.GridPane
import tools.aqua.bgw.components.uicomponents.Button
import tools.aqua.bgw.components.uicomponents.Label
import tools.aqua.bgw.core.Alignment
import tools.aqua.bgw.core.BoardGameScene
import tools.aqua.bgw.core.Color
import tools.aqua.bgw.animation.DelayAnimation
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

    private var botActionVisualDelayPending = false
    val delay = DelayAnimation(duration = 3000).apply { onFinished = { refreshAfterGameStart() } }

    // Discard Phase State
    private val selectedDiscardIndices = mutableListOf<Int>()

    val discardButton = Button(
        posX = 685,
        posY = 820, // Positioned above the hand
        width = 300,
        height = 60,
        text = "Discard Selected (0/2)",
        font = Font(size = 20, fontWeight = Font.FontWeight.BOLD),
        visual = ColorVisual(139, 0, 0) // Dark Red for visibility
    ).apply {
        isVisible = false
    }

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
        visual= ColorVisual.WHITE.apply { style.borderRadius= BorderRadius(18.0) }
    )

    val seeAllCardsButton = Button(
        posX = 1650,
        posY = 1000,
        width = 250,
        height = 80,
        text = "See All Cards",
        font = Font(size = 30),
        visual = ColorVisual.WHITE.apply { style.borderRadius = BorderRadius(18.0) }
    )
    /**
     * Visualization of the player's region cards
     */
    val grid = GridPane<CardView>(
        posX = 960,
        posY = 690,
        rows = 2,
        columns = 4,
        spacing = 5,
    )

    /**
     * Visualization of the player's sanctuary cards
     */
    /**
     * Visualization of the player's sanctuary cards
     */
    val sanctuaryCards = LinearLayout<CardView>(
        posX = 30,
        posY = 720,
        height = 145,
        width = 400,
        spacing = 5,
        alignment = Alignment.CENTER_LEFT
    )

    /**
     * Visualization of the sanctuary cards to choose from
     */
    val sanctuaryChoice = LinearLayout<CardView>(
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
        posY = 900,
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
        posX = 200,
        posY = 450,
        height = 200,
        width = 130,
        visual = ColorVisual(0, 0, 0, 0)
    )
    /**
     * The stack that contains the sanctuary cards
     */
    val sanctuaryCardsStack: CardStack<CardView> = CardStack(
        posX = 200,
        posY = 200,
        height = 200,
        width = 130,
        visual = ColorVisual(0, 0, 0, 0)
    )

    /**
     * Region cards from where the player will choose a card
     */
    val tableCards = GridPane<CardView>(
        posX = 980,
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
        visual = ImageVisual("leftArrow.png", 241, 182).apply { style.cursor = Cursor.POINTER }
    )

    /**
     * Redo button
     */
    private val redoButton = Button(
        posX = 130,
        posY = 20,
        width = 50,
        height = 40,
        visual = ImageVisual("rightArrow.png", 241, 184).apply { style.cursor = Cursor.POINTER }
    )

    private val currentPlayerLabel = Label(
        posX = 10,
        posY = 110,
        width = 500,
        height = 60,
        text = "",
        font = Font(size = 40, color = Color(0x000000), fontWeight = Font.FontWeight.BOLD)
    )
    private val roundLabel = Label(
        posX = 1500,
        posY = 110,
        width = 500,
        height = 60,
        text = "Round: 1",
        font = Font(size = 40, color = Color(0x000000), fontWeight = Font.FontWeight.BOLD)
    )

     val instructionLabel = Label(
        posX = 660,
        posY = 440,
        width = 700,
        height = 50,
        text = "",
        font = Font(size = 40, color = Color(0xc70212), fontWeight = Font.FontWeight.BOLD), // Red
        alignment = Alignment.CENTER
    )

    private val regionCardViews = mutableMapOf<RegionCard, CardView>()
    private val sanctuaryCardViews = mutableMapOf<SanctuaryCard, CardView>()

    private val cardImageLoader = CardImageLoader()



    init {

        background = ImageVisual("Gameback.png")
        opacity = 1.0
        addComponents(saveButton, seeAllCardsButton, playerHand, grid, sanctuaryCards, regionCardsStack,
            sanctuaryCardsStack, tableCards, undoButton, redoButton, sanctuaryChoice, currentPlayerLabel,
            instructionLabel, roundLabel, discardButton)



        saveButton.onMouseClicked = {
            rootService.playerActionService.save()
        }

        discardButton.onMouseClicked = {
            val game = rootService.currentGame
            if (game != null && selectedDiscardIndices.size == 2) {
                val currentPlayer = game.players[game.currentPlayer]

                // Execute Local Logic
                rootService.gameService.discardStartingHandCards(selectedDiscardIndices)

                // Network Hook
                if (rootService.networkService.client != null && currentPlayer.playerType != PlayerType.ONLINE) {
                    val keptCardIds = currentPlayer.playerHand.map { it.id }
                    rootService.networkService.sendSelectedStartingHandMessage(keptCardIds)
                }

                rootService.gameService.nextPlayer()
                selectedDiscardIndices.clear()
                discardButton.isVisible = true
            }
        }
        
        undoButton.onMouseClicked = {
            rootService.playerActionService.undo()
        }

        redoButton.onMouseClicked = {
            rootService.playerActionService.redo()
        }

        // Drag and Drop Logic
        grid.dropAcceptor = { dragEvent ->
            val game = rootService.currentGame
            if (game != null) {
                val player = game.players[game.currentPlayer]
                !player.playerType.name.contains("BOT") && player.playerType != PlayerType.ONLINE &&
                        dragEvent.draggedComponent is CardView
            } else {
                false
            }
        }

        grid.onDragDropped = { dragEvent ->
            val draggedCard = dragEvent.draggedComponent as CardView
            val index = playerHand.components.indexOf(draggedCard)
            val game = rootService.currentGame

            if (index != -1 && game != null) {
                val player = game.players[game.currentPlayer]
                if (!player.playerType.name.contains("BOT") && player.playerType != PlayerType.ONLINE) {
                    if (player.sanctuaryChoice.isEmpty() && !player.playedRegionCard) {
                        rootService.playerActionService.playRegionFromHand(index)
                    }
                }
            }
        }
    }

    private fun checkAndTriggerBotMove() {
        val game = rootService.currentGame ?: return
        val currentPlayer = game.players[game.currentPlayer]

        if (currentPlayer.playerType.name.contains("BOT")) {
            val delay = DelayAnimation(duration = 1500)
            delay.onFinished = {
                rootService.botService.makeBotMove()
            }
            playAnimation(delay)
        }
    }

    override fun refreshAfterGameStart() {
        val game = rootService.currentGame
        checkNotNull(game) { "No active game found." }

        val player = game.players[game.currentPlayer]

        // Update Label
        currentPlayerLabel.text = "Current Player: ${player.name}"

        roundLabel.text = "Round: ${game.roundCounter}"

        // Update Instructions
        updateInstructionLabel(player)

        // Clear all components
        playerHand.clear()
        clearGrid(grid, true)
        sanctuaryCards.clear()
        sanctuaryChoice.clear()
        clearGrid(tableCards)
        regionCardsStack.clear()
        sanctuaryCardsStack.clear()
        regionCardViews.clear()
        sanctuaryCardViews.clear()

        // Populate Player Hand
        player.playerHand.forEachIndexed { cardIndex, card ->
            val cardView = createCardView(card)
            cardView.showFront()
            
            // Check for Discard Phase (Advanced Mode, Round 1, Hand Size 5)
            if (game.advancedMode && game.roundCounter == 1 &&
                player.playerHand.size == 5 &&
                player == game.players[game.currentPlayer]) {
                if (!player.playerType.name.contains("BOT") &&
                    player.playerType != PlayerType.ONLINE) {
                    cardView.isDraggable = false // selection mode instead of drag

                    cardView.onMouseClicked = {
                        if (selectedDiscardIndices.contains(cardIndex)) {
                            selectedDiscardIndices.remove(cardIndex)
                            cardView.opacity = 1.0
                        } else {
                            if (selectedDiscardIndices.size < 2) {
                                selectedDiscardIndices.add(cardIndex)
                                cardView.opacity = 0.5
                            }
                        }
                        discardButton.text = "Discard Selected (${selectedDiscardIndices.size}/2)"
                        discardButton.isVisible = true // Ensure visible
                    }

                    // Restore visual state if rebuilding view
                    if (selectedDiscardIndices.contains(cardIndex)) {
                        cardView.opacity = 0.5
                    }
                }
            } else {
                // Normal Game Mode Drag/Drop
                cardView.isDraggable = true
                cardView.onDragGestureEnded = { _, success ->
                    if (success) {
                        cardView.isDraggable = false
                    }
                }
                cardView.onMouseEntered = {
                    cardView.scale = 1.2
                }
                cardView.onMouseExited = {
                    cardView.scale = 1.0
                }
            }
            playerHand.add(cardView)
        }
        
        // Show Discard Button if active
         if (game.advancedMode && game.roundCounter == 1 && player.playerHand.size == 5) {
             if (!player.playerType.name.contains("BOT")
                 && player.playerType != PlayerType.ONLINE) {
                 discardButton.isVisible = true
                 discardButton.text = "Discard Selected (${selectedDiscardIndices.size}/2)"
                 instructionLabel.text = "Select 2 cards to discard!"
             }
        } else {
             discardButton.isVisible = false
             selectedDiscardIndices.clear()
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
            sanctuaryCards.add(cardView)
        }

        // Populate Draw Stacks
        game.regionDrawPile.reversed().forEach { card ->
            val cardView = createCardView(card)
            cardView.showFront()
            regionCardsStack.add(cardView)
        }

        game.sanctuaryDrawPile.reversed().forEach { card ->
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

            // Add click listener for drafting
            cardView.onMouseClicked = {
                val currentPlayer = game.players[game.currentPlayer]
                if (!currentPlayer.playerType.name.contains("BOT") && currentPlayer.playerType != PlayerType.ONLINE
                    && currentPlayer.sanctuaryChoice.isEmpty()) {
                    if (currentPlayer.playedRegionCard && !currentPlayer.chosenRegionCard) {
                        rootService.playerActionService.chooseRegionFromTable(index)
                    }
                }
            }
            
            // Hover Effect
            cardView.onMouseEntered = {
                cardView.opacity = 0.7
            }
            cardView.onMouseExited = {
                cardView.opacity = 1.0
            }

            checkAndTriggerBotMove()
        }

        // Repopulate Sanctuary Choice if pending
        if (player.sanctuaryChoice.isNotEmpty()) {
            player.sanctuaryChoice.forEachIndexed { index, card ->
                val cardView = createCardView(card)
                cardView.showFront()
                cardView.onMouseClicked = {
                    if (!player.playerType.name.contains("BOT") && player.playerType != PlayerType.ONLINE &&
                        player.sanctuaryChoice.isNotEmpty()) {
                        rootService.playerActionService.chooseSanctuary(index)
                    }
                }
                sanctuaryChoice.add(cardView)
            }
        }
    }

    private fun updateInstructionLabel(player: Player) {
        if (player.sanctuaryChoice.isNotEmpty()) {
            instructionLabel.text = "Choose a Sanctuary Card!"
        } else if (!player.playedRegionCard) {
            instructionLabel.text = "Play a card from your hand!"
        } else if (!player.chosenRegionCard) {
            instructionLabel.text = "Choose a card from the table!"
        } else {
            instructionLabel.text = ""
        }
    }



    override fun refreshAfterRoundStart() {
        val game = rootService.currentGame
        checkNotNull(game) { "No active game found." }

        val hasLocalHuman = game.players.any { it.playerType == PlayerType.HOTSEAT }

        if (botActionVisualDelayPending || !hasLocalHuman) {
            println("delay running")
            botActionVisualDelayPending = false
            playAnimation(delay)
        } else {
            refreshAfterGameStart()
        }
    }

    override fun refreshAfterSanctuaryDrawn() {
        val game = rootService.currentGame
        checkNotNull(game) { "No active game found." }

        val player = game.players[game.currentPlayer]

        sanctuaryChoice.clear()

        player.sanctuaryChoice.forEachIndexed { index, card ->
            val cardView = createCardView(card)
            cardView.showFront()
            cardView.onMouseClicked = {
                if (!player.playerType.name.contains("BOT") && player.playerType != PlayerType.ONLINE &&
                    player.sanctuaryChoice.isNotEmpty()) {
                    rootService.playerActionService.chooseSanctuary(index)
                }
            }
            if (cardView.parent != null) {
                cardView.removeFromParent()
            }
            sanctuaryChoice.add(cardView)
        }
        updateInstructionLabel(player)
        checkAndTriggerBotMove()
    }

    override fun refreshAfterNextTurn() {
        val game = rootService.currentGame
        checkNotNull(game) { "No active game found." }

        val hasLocalHuman = game.players.any { it.playerType == PlayerType.HOTSEAT }

        if (botActionVisualDelayPending || !hasLocalHuman) {
            println("delay running")
             botActionVisualDelayPending = false
             playAnimation(delay)
        } else {
             refreshAfterGameStart()
        }
    }

    override fun refreshAfterRegionCardPlayed(card: RegionCard, player: Player) {
        val game = rootService.currentGame
        checkNotNull(game) { "No active game found." }

        val cardView = regionCardViews[card] ?: createCardView(card)
        
        // Remove hover effects when played
        cardView.onMouseEntered = null
        cardView.onMouseExited = null
        cardView.scale = 1.0
        cardView.opacity = 1.0
        
        if (playerHand.components.contains(cardView)) {
             playerHand.remove(cardView)
        }
        
        // Show back (Face down until revealed)
        cardView.showBack()

        val roundIndex = game.roundCounter - 1
        if (roundIndex in 0..7) {
            val col = roundIndex % 4
            val row = roundIndex / 4
            grid[col, row] = cardView
        }
        updateInstructionLabel(player)
        
        if (player.playerType.name.contains("BOT")) {
            println("is bot")
            botActionVisualDelayPending = true
        }
    }

    override fun refreshAfterSanctuaryPlaced(card: SanctuaryCard, player: Player) {
        val game = rootService.currentGame
        checkNotNull(game) { "No active game found." }

        if (player != game.players[game.currentPlayer]) return

        val cardView = sanctuaryCardViews[card] ?: createCardView(card)
        cardView.showFront()

        if (cardView.parent != null) {
            cardView.removeFromParent()
        }

        // Find next empty spot or append
        sanctuaryCards.add(cardView)

        // Clear the choice view
        sanctuaryChoice.clear()

        updateInstructionLabel(player)
        checkAndTriggerBotMove()

        if (player.playerType.name.contains("BOT")) {
            println("is bot")
            botActionVisualDelayPending = true
        }
    }

    override fun refreshAfterRegionCardDrawn(card: RegionCard, player: Player) {
        val game = rootService.currentGame
        checkNotNull(game) { "No active game found." }

        if (player != game.players[game.currentPlayer]) return

        val cardView = createCardView(card)
        cardView.showFront()
        cardView.isDraggable = true
        cardView.onDragGestureEnded = { _, success ->
            if (success) {
                cardView.isDraggable = false
            }
        }
        
        // Remove previous listeners (from Table) to prevent bugs
        cardView.onMouseClicked = null
        cardView.opacity = 1.0 // Reset opacity from table effect
        
        // Add Hand Hover Effect
        cardView.onMouseEntered = {
            cardView.scale = 1.2
        }
        cardView.onMouseExited = {
            cardView.scale = 1.0
        }
        cardView.scale = 1.0
        
        // Remove from its previous location (table or stack) logic
        if (cardView.parent != null) {
            cardView.removeFromParent()
        }
        
        playerHand.add(cardView)

        updateInstructionLabel(player)

        if (player.playerType.name.contains("BOT")) {
            println("is bot")
            botActionVisualDelayPending = true
        }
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

    override fun refreshAfterUndo() {
        refreshAfterGameStart()
    }

    override fun refreshAfterRedo() {
        refreshAfterGameStart()
    }

    override fun refreshAfterGameLoad() {
        refreshAfterGameStart()
    }



    private fun createCardView(card: SanctuaryCard): CardView {
        return sanctuaryCardViews.getOrPut(card) {
            val id = card.id
            val front = cardImageLoader.getCardImage(id)
            val isSanctuary = cardImageLoader.isSanctuary(id)
            val back = cardImageLoader.getBackside(isSanctuary)
            CardView(height = 145, width = 95, front = front, back = back)
        }
    }

    private fun createCardView(card: RegionCard): CardView {
        return regionCardViews.getOrPut(card) {
            val id = card.explorationTime - 1
            val front = cardImageLoader.getCardImage(id)
            val isSanctuary = cardImageLoader.isSanctuary(id)
            val back = cardImageLoader.getBackside(isSanctuary)
            CardView(height = 150, width = 150, front = front, back = back)
        }
    }

    private fun createPlaceholderCardView(): CardView {
        return CardView(
            height = 150, width = 150,
            front = ColorVisual.TRANSPARENT,
            back = ColorVisual.TRANSPARENT
        )
    }

    private fun clearGrid(grid: GridPane<CardView>, fill: Boolean = false) {
        for (col in 0 until grid.columns) {
            for (row in 0 until grid.rows) {
                if (fill) {
                    grid[col, row] = createPlaceholderCardView()
                } else {
                    grid[col, row] = null
                }
            }
        }
    }
}