package gui

import entity.Player
import entity.RegionCard
import service.Refreshable
import service.RootService
import tools.aqua.bgw.components.container.LinearLayout
import tools.aqua.bgw.components.gamecomponentviews.CardView
import tools.aqua.bgw.components.uicomponents.Button
import tools.aqua.bgw.components.uicomponents.Label
import tools.aqua.bgw.core.Alignment
import tools.aqua.bgw.core.BoardGameScene
import tools.aqua.bgw.event.WheelDirection
import tools.aqua.bgw.util.Font
import tools.aqua.bgw.visual.ColorVisual
import tools.aqua.bgw.visual.ImageVisual
import tools.aqua.bgw.animation.DelayAnimation
import entity.PlayerType

/**
 * Scene to show the cards
 */
class CardsScene(private val rootService: RootService) : BoardGameScene(1920, 1080), Refreshable {

    private val cardImageLoader = CardImageLoader()
    
    // Scroll offsets
    private var regionScrollOffset = 0
    private var sanctuaryScrollOffset = 0


    val backButton = Button(
        posX = 1880, posY = 0,
        width = 40, height = 40,
        text = "X",
        font = Font(size = 40)
    ).apply {
        visual = ColorVisual.WHITE.apply { transparency = 0.0 }}

    // Region Card Stacks
    val regionCardsStack1 = LinearLayout<CardView>(
        posX = 1200, posY = 250, width = 700, height = 150, spacing = -15.0,
        visual = ColorVisual.TRANSPARENT, alignment = Alignment.CENTER
    )


    // Sanctuary Card Stacks
    val sanctuaryCards2 = LinearLayout<CardView>(
        posX = 1200, posY = 700, width = 700, height = 150, spacing = -15.0,
        visual = ColorVisual.TRANSPARENT, alignment = Alignment.CENTER
    )



    // Player 1
    val p1CollectedCards = LinearLayout<CardView>(
        posX = 280, posY = 270, width = 180, height = 150,
        visual = ColorVisual.TRANSPARENT, alignment = Alignment.CENTER
    )


    val p1PlayedCards = LinearLayout<CardView>(
        posX = 10, posY = 190, width = 500, height = 70, spacing = 0,
        visual = ColorVisual.TRANSPARENT, alignment = Alignment.CENTER_LEFT
    )
    val p1HandLayout = LinearLayout<CardView>(
        posX = 40, posY = 330, width = 200, height = 55,
        visual = ColorVisual.TRANSPARENT, alignment = Alignment.CENTER
    )
    val p1NameLabel = Label(
        posX = 40, posY = 420, width = 200, height = 30, text = "",
        visual = ColorVisual.TRANSPARENT, alignment = Alignment.CENTER
    )
    // Player 2
    val p2CollectedCards = LinearLayout<CardView>(
        posX = 820, posY = 270, width = 180, height = 150,
        visual = ColorVisual.TRANSPARENT, alignment = Alignment.CENTER
    )
    val p2PlayedCards = LinearLayout<CardView>(
        posX = 580, posY = 190, width = 500, height = 70, spacing = 0,
        visual = ColorVisual.TRANSPARENT, alignment = Alignment.CENTER_LEFT
    )
    val p2HandLayout = LinearLayout<CardView>(
        posX = 580, posY = 330, width = 200, height = 55,
        visual = ColorVisual.TRANSPARENT, alignment = Alignment.CENTER
    )
    val p2NameLabel = Label(
        posX = 580, posY = 420, width = 200, height = 30, text = "",
        visual = ColorVisual.TRANSPARENT, alignment = Alignment.CENTER
    )

    // Player 3
    val p3CollectedCards = LinearLayout<CardView>(
        posX = 280, posY = 560, width = 180, height = 150,
        visual = ColorVisual.TRANSPARENT, alignment = Alignment.CENTER
    )
    val p3PlayedCards = LinearLayout<CardView>(
        posX = 10, posY = 480, width = 500, height = 70, spacing = 0,
        visual = ColorVisual.TRANSPARENT, alignment = Alignment.CENTER_LEFT
    )
    val p3HandLayout = LinearLayout<CardView>(
        posX = 40, posY = 620, width = 200, height = 55,
        visual = ColorVisual.TRANSPARENT, alignment = Alignment.CENTER
    )
    val p3NameLabel = Label(
        posX = 40, posY = 720, width = 200, height = 30, text = "",
        visual = ColorVisual.TRANSPARENT, alignment = Alignment.CENTER
    )

    // Player 4
    val p4CollectedCards = LinearLayout<CardView>(
        posX = 820, posY = 560, width = 180, height = 150,
        visual = ColorVisual.TRANSPARENT, alignment = Alignment.CENTER
    )
    val p4PlayedCards = LinearLayout<CardView>(
        posX = 580, posY = 480, width = 500, height = 70, spacing = 0,
        visual = ColorVisual.TRANSPARENT, alignment = Alignment.CENTER_LEFT
    )
    val p4HandLayout = LinearLayout<CardView>(
        posX = 580, posY = 620, width = 200, height = 55,
        visual = ColorVisual.TRANSPARENT, alignment = Alignment.CENTER
    )
    val p4NameLabel = Label(
        posX = 580, posY = 720, width = 200, height = 30, text = "",
        visual = ColorVisual.TRANSPARENT, alignment = Alignment.CENTER
    )

    // Player 5
    val p5CollectedCards = LinearLayout<CardView>(
        posX = 280, posY = 900, width = 180, height = 150,
        visual = ColorVisual.TRANSPARENT, alignment = Alignment.CENTER
    )
    val p5PlayedCards = LinearLayout<CardView>(
        posX = 10, posY = 820, width = 500, height = 70, spacing = 0,
        visual = ColorVisual.TRANSPARENT, alignment = Alignment.CENTER_LEFT
    )
    val p5HandLayout = LinearLayout<CardView>(
        posX = 40, posY = 960, width = 200, height = 55,
        visual = ColorVisual.TRANSPARENT, alignment = Alignment.CENTER
    )
    val p5NameLabel = Label(
        posX = 40, posY = 1050, width = 200, height = 30, text = "",
        visual = ColorVisual.TRANSPARENT, alignment = Alignment.CENTER
    )

    // Player 6
    val p6CollectedCards = LinearLayout<CardView>(
        posX = 820, posY = 900, width = 180, height = 150,
        visual = ColorVisual.TRANSPARENT, alignment = Alignment.CENTER
    )
    val p6PlayedCards = LinearLayout<CardView>(
        posX = 580, posY = 820, width = 500, height = 70, spacing = 0,
        visual = ColorVisual.TRANSPARENT, alignment = Alignment.CENTER_LEFT
    )
    val p6HandLayout = LinearLayout<CardView>(
        posX = 580, posY = 960, width = 200, height = 55,
        visual = ColorVisual.TRANSPARENT, alignment = Alignment.CENTER
    )
    val p6NameLabel = Label(
        posX = 580, posY = 1050, width = 200, height = 30, text = "",
        visual = ColorVisual.TRANSPARENT, alignment = Alignment.CENTER
    )

    init {
        background = ImageVisual("cardsScenebckg.png")
        opacity = 1.0
        addComponents(
            backButton,
            regionCardsStack1,
            sanctuaryCards2,

            p1CollectedCards, p1PlayedCards, p1HandLayout, p1NameLabel,
            p2CollectedCards, p2PlayedCards, p2HandLayout, p2NameLabel,
            p3CollectedCards, p3PlayedCards, p3HandLayout, p3NameLabel,
            p4CollectedCards, p4PlayedCards, p4HandLayout, p4NameLabel,
            p5CollectedCards, p5PlayedCards, p5HandLayout, p5NameLabel,
            p6CollectedCards, p6PlayedCards, p6HandLayout, p6NameLabel
        )

        // Add Scroll Listeners
        regionCardsStack1.onMouseWheel = {
            val game = rootService.currentGame
            if (game != null) {
                if (it.direction == WheelDirection.DOWN) { // Scroll Down -> Show Next
                     if (regionScrollOffset + 5 < game.regionDrawPile.size) {
                         regionScrollOffset++
                         updateRegionStack()
                     }
                } else if (it.direction == WheelDirection.UP) { // Scroll Up -> Show Previous
                    if (regionScrollOffset > 0) {
                        regionScrollOffset--
                        updateRegionStack()
                    }
                }
            }
        }

        sanctuaryCards2.onMouseWheel = {
            val game = rootService.currentGame
            if (game != null) {
                if (it.direction == WheelDirection.DOWN) {
                     if (sanctuaryScrollOffset + 5 < game.sanctuaryDrawPile.size) {
                         sanctuaryScrollOffset++
                         updateSanctuaryStack()
                     }
                } else if (it.direction == WheelDirection.UP) {
                    if (sanctuaryScrollOffset > 0) {
                        sanctuaryScrollOffset--
                        updateSanctuaryStack()
                    }
                }
            }
        }
    }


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
        
        val playerPlayedGrids = listOf(
            p1PlayedCards, p2PlayedCards, p3PlayedCards, p4PlayedCards, p5PlayedCards, p6PlayedCards
        )
        
        val playerCollectedCards = listOf(
            p1CollectedCards, p2CollectedCards, p3CollectedCards, p4CollectedCards, p5CollectedCards, p6CollectedCards
        )

        // Clear previous state
        playerHandLayouts.forEach { it.clear() }
        playerNameLabels.forEach { it.text = "" }
        playerPlayedGrids.forEach { it.clear() }
        playerCollectedCards.forEach { it.clear() }

        players.forEachIndexed { index, player ->
            if (index < playerNameLabels.size) {
                playerNameLabels[index].text = player.name
                
                // Repopulate Hand
                for (card in player.playerHand) {
                    val cardView = createCardView(card)
                    cardView.showFront()
                    playerHandLayouts[index].add(cardView)
                }

                // Repopulate Played Cards (RegionPile)
                for (card in player.regionPile) {
                    val cardView = createSmallCardView(card)
                    cardView.showFront()
                    playerPlayedGrids[index].add(cardView)
                }

                // Repopulate Collected Sanctuaries
                for (card in player.sanctuaryPile) {
                    val cardView = createSmallSanctuaryCardView(card)
                    cardView.showFront()
                    playerCollectedCards[index].add(cardView)
                }
            }
        }

        // Setup Region Draw Pile (show top 5 cards)
        regionScrollOffset = 0
        updateRegionStack()

        // Setup Sanctuary Draw Pile (show top 5 cards)
        sanctuaryScrollOffset = 0
        updateSanctuaryStack()
        checkAndTriggerBotMove()
    }

    private fun updateRegionStack() {
        val game = rootService.currentGame ?: return
        regionCardsStack1.clear()
        
        val pile = game.regionDrawPile
        val limit = minOf(pile.size, regionScrollOffset + 5)
        
        for (i in regionScrollOffset until limit) {
             val card = pile[i]
             val cardView = createCardView(card)
             cardView.showFront()
             regionCardsStack1.add(cardView)
        }
    }

    private fun updateSanctuaryStack() {
        val game = rootService.currentGame ?: return
        sanctuaryCards2.clear()

        val pile = game.sanctuaryDrawPile
        val limit = minOf(pile.size, sanctuaryScrollOffset + 5)

        for (i in sanctuaryScrollOffset until limit) {
             val card = pile[i]
             val cardView = createCardView(card)
             cardView.showFront()
             sanctuaryCards2.add(cardView)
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

        if (playerIndex >= playerHandLayouts.size) return

        val handLayout = playerHandLayouts[playerIndex]
        val playedLayout = playerPlayedGrids[playerIndex]

        // Rebuild Hand Layout to ensure it matches model
        handLayout.clear()
        for (handCard in player.playerHand) {
            val cardView = createCardView(handCard)
            cardView.showBack()
            handLayout.add(cardView)
        }

        // Add played card to layout (Face Down)
        val playedCardView = createSmallCardView(card)
        playedCardView.showBack()
        playedLayout.add(playedCardView)
        checkAndTriggerBotMove()
    }

    override fun refreshAfterSanctuaryPlaced(card: entity.SanctuaryCard, player: Player) {
        val game = rootService.currentGame
        checkNotNull(game) { "No active game found." }

        val playerIndex = game.players.indexOf(player)
        if (playerIndex != -1) {
            val playerCollectedLayouts = listOf(
                p1CollectedCards, p2CollectedCards, p3CollectedCards, p4CollectedCards, p5CollectedCards,
                p6CollectedCards)
            
            if (playerIndex < playerCollectedLayouts.size) {
                val cardView = createSmallSanctuaryCardView(card)
                cardView.showFront()
                playerCollectedLayouts[playerIndex].add(cardView)
            }
        }
        checkAndTriggerBotMove()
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
        checkAndTriggerBotMove()
    }

    override fun refreshAfterSanctuaryDrawn() {

        val game = rootService.currentGame
        checkNotNull(game) { "No active game found." }

        updateSanctuaryStack()
        checkAndTriggerBotMove()
    }

    override fun refreshAfterRegionCardRevealed() {
        val game = rootService.currentGame
        checkNotNull(game) { "No active game found." }

        val playerPlayedGrids = listOf(
            p1PlayedCards, p2PlayedCards, p3PlayedCards, p4PlayedCards, p5PlayedCards, p6PlayedCards
        )

        // The cards for the current round are at index = roundCounter - 1
        val roundIndex = game.roundCounter - 1
        
        if (roundIndex >= 0) {
            for (layout in playerPlayedGrids) {
                // Check bounds just in case
                if (roundIndex < layout.components.size) {
                    val cardView = layout.components[roundIndex]
                    cardView.showFront()
                }
            }
        }

        // Reveal all hands
        val playerHandLayouts = listOf(
            p1HandLayout, p2HandLayout, p3HandLayout, p4HandLayout, p5HandLayout, p6HandLayout
        )
        for (layout in playerHandLayouts) {
            for (component in layout.components) {
                    component.showFront()
            }
        }
    }

    override fun refreshAfterRoundStart() {
        val game = rootService.currentGame
        checkNotNull(game) { "No active game found." }

        updateRegionStack()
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

    private fun createCardView(card: entity.SanctuaryCard): CardView {
        val id = card.id
        val front = cardImageLoader.getCardImage(id)
        val isSanctuary = cardImageLoader.isSanctuary(id)
        val back = cardImageLoader.getBackside(isSanctuary)
        return CardView(height = 145, width = 95, front = front, back = back)
    }

    private fun createSmallSanctuaryCardView(card: entity.SanctuaryCard): CardView {
        val id = card.id
        val front = cardImageLoader.getCardImage(id)
        val isSanctuary = cardImageLoader.isSanctuary(id)
        val back = cardImageLoader.getBackside(isSanctuary)
        return CardView(height = 70, width = 50, front = front, back = back)
    }

    private fun createCardView(card: RegionCard): CardView {
        val id = card.explorationTime - 1
        val front = cardImageLoader.getCardImage(id)
        val isSanctuary = cardImageLoader.isSanctuary(id)
        val back = cardImageLoader.getBackside(isSanctuary)
        return CardView(height = 130, width = 130, front = front, back = back)
    }

    private fun createSmallCardView(card: RegionCard): CardView {
        val id = card.explorationTime - 1
        val front = cardImageLoader.getCardImage(id)
        val isSanctuary = cardImageLoader.isSanctuary(id)
        val back = cardImageLoader.getBackside(isSanctuary)
        return CardView(height = 70, width = 70, front = front, back = back)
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
}