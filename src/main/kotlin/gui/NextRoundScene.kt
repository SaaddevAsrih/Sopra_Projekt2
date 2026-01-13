package gui

import service.Refreshable
import service.RootService
import tools.aqua.bgw.components.uicomponents.*
import tools.aqua.bgw.core.BoardGameScene
import tools.aqua.bgw.core.Color
import tools.aqua.bgw.util.*
import tools.aqua.bgw.visual.ColorVisual

/**
 * scene displayed when a round ends.
 *
 * @param rootService The central service.
 */
class NextRoundScene(private val rootService: RootService) : BoardGameScene(), Refreshable {

        private val infoLabel = Label(
            posX = 0,
            posY = 400,
            width = 1920,
            height = 100, // Full width to center text easily if alignment is supported, otherwise manual centering
            text = "Next Round is the 3rd:",
            font = Font(size = 40, fontWeight = Font.FontWeight.BOLD, color = Color.RED)
        )

        private val promptButton = Button(
            posX = 0, posY = 500,
            width = 1920, height = 1080,
            text = "( Click anywhere to continue )",
            font = Font(size = 20, color = Color.BLACK, fontStyle = Font.FontStyle.ITALIC)
        ).apply { visual= ColorVisual.TRANSPARENT }

        init {
            addComponents(infoLabel, promptButton)
            }
}