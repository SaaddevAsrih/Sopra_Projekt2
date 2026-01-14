package gui

import entity.Player
import entity.RegionCard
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


    override fun refreshAfterGameStart() {
        val game = rootService.currentGame
        checkNotNull(game) { "No active game found." }

        // Populate Player Names and Hands
        val players = game.players
        val playerHandLayouts = listOf(
            p1HandLayout, p2HandLayout, p3HandLayout, p4HandLayout, p5HandLayout, p6HandLayout
        )
        val playerNameLabels = listOf(
            p1NameLabel, p2NameLabel, p3NameLabel, p4NameLabel, p5NameLabel, p6NameLabel
        )

        // Clear previous state
        playerHandLayouts.forEach { it.clear() }
        playerNameLabels.forEach { it.text = "" }

        players.forEachIndexed { index, player ->
            if (index < playerNameLabels.size) {
                playerNameLabels[index].text = player.name
                
                for (card in player.playerHand) {
                    val cardView = createCardView(card)
                    cardView.showFront()
                    playerHandLayouts[index].add(cardView)
                }
            }
        }

        // Setup Region Draw Pile (split into 3 stacks)
        val regionStacks = listOf(regionCardsStack1, regionCardsStack2, regionCardsStack3)
        regionStacks.forEach { it.clear() }
        
        var stackIndex = 0
        for (card in game.regionDrawPile) {
            val cardView = createCardView(card)
            cardView.showFront() // Required to be face up
            regionStacks[stackIndex % regionStacks.size].add(cardView)
            stackIndex++
        }

        // Setup Sanctuary Draw Pile (split into 2 stacks)
        val sanctuaryStacks = listOf(sanctuaryCards1, sanctuaryCards2)
        sanctuaryStacks.forEach { it.clear() }

        stackIndex = 0
        for (card in game.sanctuaryDrawPile) {
            val cardView = createCardView(card)
            cardView.showFront() // Required to be face up
            sanctuaryStacks[stackIndex % sanctuaryStacks.size].add(cardView)
            stackIndex++
        }
    }
    
    override fun refreshAfterRegionCardPlayed(card: RegionCard, player: Player) {
        val game = rootService.currentGame
        checkNotNull(game) { "No active game found." }

        val playerIndex = game.players.indexOf(player)
        if (playerIndex == -1) return

        val playerHandLayouts = listOf(
            p1HandLayout, p2HandLayout, p3HandLayout, p4HandLayout, p5HandLayout, p6HandLayout
        )
        val playerPlayedGrids = listOf(
            p1PlayedCards, p2PlayedCards, p3PlayedCards, p4PlayedCards, p5PlayedCards, p6PlayedCards
        )

        // Ensure we handle valid player index relative to our UI slots
        if (playerIndex >= playerHandLayouts.size) return

        val handLayout = playerHandLayouts[playerIndex]
        val playedGrid = playerPlayedGrids[playerIndex]

        val cardId = cardMap[card] ?: return
        val targetFrontVisual = cardImageLoader.getCardImage(cardId)

        // Find the specific card view in this player's hand
        var foundCardView: CardView? = null
        for (component in handLayout.components) {
                if (component.frontVisual == targetFrontVisual) {
                    foundCardView = component
                    break
                }
        }

        if (foundCardView != null) {
            // Remove from hand
            handLayout.remove(foundCardView)
            
            // Flip to back (covered)
            foundCardView.showBack()
            
            // Add to grid
            // Grid is 4x2.
            // Calculate position. Round 1 -> index 0 (0,0). Round 5 -> index 4 (0,1).
            val roundIndex = game.roundCounter - 1
            if (roundIndex in 0..7) {
                val col = roundIndex % 4
                val row = roundIndex / 4
                playedGrid[col, row] = foundCardView
            }
        }
    }

    override fun refreshAfterSanctuaryPlaced(card: entity.SanctuaryCard, player: Player) {
        val game = rootService.currentGame
        checkNotNull(game) { "No active game found." }

        val playerIndex = game.players.indexOf(player)
        if (playerIndex != -1) {
            val playerCollectedLayouts = listOf(
                p1CollectedCards, p2CollectedCards, p3CollectedCards, p4CollectedCards, p5CollectedCards, p6CollectedCards
            )
            
            if (playerIndex < playerCollectedLayouts.size) {
                val cardView = createCardView(card)
                cardView.showFront()
                playerCollectedLayouts[playerIndex].add(cardView)
            }
        }
    }

    override fun refreshAfterRegionCardDrawn(card: RegionCard, player: Player) {
        val game = rootService.currentGame
        checkNotNull(game) { "No active game found." }

        val playerIndex = game.players.indexOf(player)
        if (playerIndex != -1) {
             val playerHandLayouts = listOf(
                p1HandLayout, p2HandLayout, p3HandLayout, p4HandLayout, p5HandLayout, p6HandLayout
            )
            if (playerIndex < playerHandLayouts.size) {
                 val cardView = createCardView(card)
                 cardView.showFront()
                 playerHandLayouts[playerIndex].add(cardView)
            }
        }
    }

    override fun refreshAfterRegionCardRevealed() {
        val game = rootService.currentGame
        checkNotNull(game) { "No active game found." }

        val playerPlayedGrids = listOf(
            p1PlayedCards, p2PlayedCards, p3PlayedCards, p4PlayedCards, p5PlayedCards, p6PlayedCards
        )

        // The cards for the current round are at index = roundCounter - 1
        val roundIndex = game.roundCounter - 1
        
        if (roundIndex in 0..7) {
            val col = roundIndex % 4
            val row = roundIndex / 4

            for (grid in playerPlayedGrids) {
                // Get the cardview at the specific cell (if any)
                val cardView = grid[col, row]
                cardView?.showFront()
            }
        }
    }

    private val cardImageLoader = CardImageLoader()

    private val cardMap: Map<Any, Int> = initializeCardMap()

    private fun initializeCardMap(): Map<Any, Int> {
        val map = mutableMapOf<Any, Int>()
        // Assuming CardLoaderNew is accessible via entity package
        val loaded = entity.CardLoaderNew.loadAllCards() 
        
        loaded.first.forEachIndexed { index, card -> map[card] = index } // IDS 0-67
        loaded.second.forEachIndexed { index, card -> map[card] = 68 + index } // IDS 68-112
        return map
    }

    private fun createCardView(card: entity.SanctuaryCard): CardView {
        val id = cardMap[card] ?: throw IllegalStateException("Card not found in map")
        val front = cardImageLoader.getCardImage(id)
        val isSanctuary = cardImageLoader.isSanctuary(id)
        val back = cardImageLoader.getBackside(isSanctuary)

        // Sanctuary Cards are larger
        return CardView(height = 200, width = 130, front = front, back = back)
    }

    private fun createCardView(card: RegionCard): CardView {
        val id = cardMap[card] ?: throw IllegalStateException("Card not found in map")
        val front = cardImageLoader.getCardImage(id)
        val isSanctuary = cardImageLoader.isSanctuary(id)
        val back = cardImageLoader.getBackside(isSanctuary)

        // Region Cards are standard size
        return CardView(height = 130, width = 130, front = front, back = back)
    }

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