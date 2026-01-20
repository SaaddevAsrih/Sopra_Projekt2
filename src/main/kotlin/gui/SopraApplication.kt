package gui

import service.Refreshable
import tools.aqua.bgw.core.BoardGameApplication
import service.RootService
import tools.aqua.bgw.core.BoardGameScene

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
        this@SopraApplication.showGameScene(cardsScene)
    } }
    private val startGameScene: StartGameScene= StartGameScene(rootService).apply {
        loadButton.onMouseClicked={
            this@SopraApplication.showMenuScene(loadGameScene)
        }
        networkToggle.onSelectionChanged = { isSelected ->
            if (isSelected) {
                this@SopraApplication.showMenuScene(networkMenuScene)
                networkToggle.isSelected = false // Reset toggle for next time
            }
        }
    }
    private val loadGameScene: LoadGameScene= LoadGameScene(rootService).apply {
        closeButton.onMouseClicked={
            exit()
        }
        backToMenuSceneButton.onMouseClicked={
            this@SopraApplication.showMenuScene(startGameScene)
        }
    }
    private val endGameScene= EndGameScene(rootService).apply {
        closeButton.onMouseClicked={
            exit()
        }
        backToStartGameButton.onMouseClicked={
            this@SopraApplication.showMenuScene(startGameScene)
        }
    }
    private val networkMenuScene= NetworkMenuScene(rootService).apply {
        startGameButton.onMouseClicked={
            this@SopraApplication.hideMenuScene()
            this@SopraApplication.showGameScene(gameScene)
        }
        exitButton.onMouseClicked={
            exit()
        }

    }

    private val cardsScene = CardsScene(rootService).apply {
        backButton.onMouseClicked={
            this@SopraApplication.showGameScene(gameScene)
        }
    }

    /**
     * Initializes the application by displaying the [HelloScene].
     */
    init {
        rootService.addRefreshables(gameScene, cardsScene, this)
        this.showMenuScene(startGameScene)
    }

    override fun refreshAfterGameStart() {
        this.hideMenuScene()
        this.showGameScene(gameScene)
    }

}