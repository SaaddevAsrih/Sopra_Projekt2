package gui

import service.Refreshable
import tools.aqua.bgw.core.BoardGameApplication
import service.RootService

/**
 * Represents the main application for the SoPra board game.
 * The application initializes the [RootService] and displays the scenes.
 */
class SopraApplication : BoardGameApplication("SoPra Game"), Refreshable {

    /**
     * The root service instance. This is used to call service methods and access the entity layer.
     */
    val rootService: RootService = RootService()

    /**
     * The main game scene displayed in the application.
     */
    private val gameScene: GameScene = GameScene(rootService).apply { seeAllCardsButton.onMouseClicked={
        val game = rootService.currentGame
        checkNotNull(game) { "No active game found." }

        val hasLocalHuman = game.players.any { it.playerType == entity.PlayerType.HOTSEAT }
        if (hasLocalHuman) {
            this@SopraApplication.showGameScene(cardsScene)
        }
    } }
    private val startGameScene: StartGameScene= StartGameScene(rootService).apply {
        networkToggle.onSelectionChanged = { isSelected ->
            if (isSelected) {
                this@SopraApplication.showMenuScene(networkMenuScene)
                networkToggle.isSelected = false // Reset toggle for next time
            }
        }
    }

    private val endGameScene: EndGameScene = EndGameScene().apply {
        closeButton.onMouseClicked={
            exit()
        }
        backToStartGameButton.onMouseClicked={
            this@SopraApplication.showMenuScene(startGameScene)
        }
        resultButton.onMouseClicked={
            this@SopraApplication.hideMenuScene()
            this@SopraApplication.showMenuScene(scoreSheetScene)
        }
    }

    private val scoreSheetScene = ScoreSheetScene().apply {
        backEndSceneButton.onMouseClicked = {
            this@SopraApplication.hideMenuScene()
            this@SopraApplication.showMenuScene(endGameScene)
        }
    }

    private val nextRoundScene = NextRoundScene().apply {
        promptButton.onMouseClicked={
            this@SopraApplication.hideMenuScene()
            this@SopraApplication.showGameScene(gameScene)
        }
    }
    private val networkMenuScene= NetworkMenuScene(rootService).apply {
        val originalStartGameClick = startGameButton.onMouseClicked
        startGameButton.onMouseClicked={
            originalStartGameClick?.invoke(it)
            this@SopraApplication.hideMenuScene()
            this@SopraApplication.showGameScene(gameScene)
        }
        backButton.onMouseClicked={
            rootService.networkService.disconnect()
            this@SopraApplication.showMenuScene(startGameScene)
        }
    }

    private val cardsScene = CardsScene(rootService).apply {
        backButton.onMouseClicked={
            this@SopraApplication.showGameScene(gameScene)
            gameScene.instructionLabel.opacity = 1.0
        }
    }

    /**
     * Initializes the application by displaying the [HelloScene].
     */
    init {
        rootService.addRefreshables(gameScene, cardsScene, endGameScene, startGameScene,
                                                                                networkMenuScene, scoreSheetScene, this)
        this.showMenuScene(startGameScene)
    }

    override fun refreshAfterGameStart() {
        this.hideMenuScene()
        this.showGameScene(gameScene)
    }

    override fun refreshAfterGameLoad() {
        this.hideMenuScene()
        this.showGameScene(gameScene)
    }

    override fun refreshAfterRoundStart() {
        val game = rootService.currentGame
        checkNotNull(game) { "No active game found." }

        if (game.roundCounter > 1) {
            val hasLocalHuman = game.players.any { it.playerType == entity.PlayerType.HOTSEAT }
            if (hasLocalHuman) {
                nextRoundScene.updateRound(game.roundCounter)
                this.showMenuScene(nextRoundScene)
            }
        }
    }

    override fun refreshAfterGameEnd(playerList: List<entity.Player>) {
        this.showMenuScene(endGameScene)
    }
}