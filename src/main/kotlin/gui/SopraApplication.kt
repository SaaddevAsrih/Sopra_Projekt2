package gui

import tools.aqua.bgw.core.BoardGameApplication
import service.RootService
import tools.aqua.bgw.core.BoardGameScene

/**
 * Represents the main application for the SoPra board game.
 * The application initializes the [RootService] and displays the scenes.
 */
class SopraApplication : BoardGameApplication("SoPra Game") {

    /**
     * The root service instance. This is used to call service methods and access the entity layer.
     */
    val rootService: RootService = RootService()

    /**
     * The main game scene displayed in the application.
     */
    private val gameScene= GameScene(rootService).apply { seeAllTableButton.onMouseClicked={
        this@SopraApplication.showGameScene(cardsScene)
    } }
    private val startGameScene: StartGameScene= StartGameScene(rootService).apply{
        closeButton.onMouseClicked={
            exit()
        }
        startButton.onMouseClicked= {
            if (networkToggle.isSelected) {
                this@SopraApplication.showMenuScene(networkMenuScene)
            } else {
                this@SopraApplication.hideMenuScene()
                this@SopraApplication.showGameScene(gameScene)
            }
        }
        loadButton.onMouseClicked={
            this@SopraApplication.showMenuScene(loadGameScene)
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
        this.showGameScene(gameScene)
    }

}

