package gui

import service.Refreshable
import service.RootService
import tools.aqua.bgw.components.uicomponents.Button
import tools.aqua.bgw.core.BoardGameScene
import tools.aqua.bgw.style.BorderRadius
import tools.aqua.bgw.util.Font
import tools.aqua.bgw.visual.ColorVisual

class GameScene(private val rootService: RootService) : BoardGameScene(1920,1080), Refreshable {

    private val saveButton= Button(
        posX = 1750,
        posY = 10,
        width = 120,
        height = 40,
        text= "save",
        font = Font(size = 20),
        visual= ColorVisual.YELLOW.apply { style.borderRadius= BorderRadius(18.0) }
    )
    init {
        addComponents(saveButton)
    }
}