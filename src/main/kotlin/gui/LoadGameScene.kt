package gui

import service.Refreshable
import service.RootService
import tools.aqua.bgw.components.uicomponents.Button
import tools.aqua.bgw.components.uicomponents.Label
import tools.aqua.bgw.core.Alignment
import tools.aqua.bgw.core.Color
import tools.aqua.bgw.core.MenuScene
import tools.aqua.bgw.util.Font
import tools.aqua.bgw.visual.ColorVisual
import tools.aqua.bgw.visual.ImageVisual

/**
 * scene displayed when a player want to load an existing game.
 *
 * @param rootService The central service.
 */
class LoadGameScene(val rootService: RootService) : MenuScene(1920,1080), Refreshable {
    val titleFont = Font(size = 80, color = Color(0x430354), family = "Arial")
    val titleLabel = Label(
        posX = 0, posY = 0,
        width = 1920, height = 100,
        text = "Existing Games",
        font = titleFont,
        alignment = Alignment.CENTER
    )

    val closeButton = Button(
        posX = 1800, posY = 50,
        width = 60, height = 60,
        text = "X",
        font = Font(size = 30)
    ).apply {
        visual = ColorVisual.WHITE
    }

    val loadButton = Button(
        posX = 810, posY = 600,
        width = 300, height = 80,
        text = "Load Game",
        font = Font(size = 30)
    ).apply {
        visual = ColorVisual.WHITE
    }

    val backToMenuSceneButton = Button(
        posX = 810, posY = 700,
        width = 300, height = 80,
        text = "Back To Menu Scene",
        font = Font(size = 30)
    ).apply {
        visual = ColorVisual.WHITE
    }
    init {
        background = ImageVisual("GameBackground.png")
        opacity = 1.0
        addComponents(backToMenuSceneButton,closeButton,loadButton,titleLabel)}
}