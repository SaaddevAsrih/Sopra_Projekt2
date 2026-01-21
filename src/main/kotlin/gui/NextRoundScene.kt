package gui

import service.Refreshable
import service.RootService
import tools.aqua.bgw.components.uicomponents.*
import tools.aqua.bgw.core.Color
import tools.aqua.bgw.core.MenuScene
import tools.aqua.bgw.util.*
import tools.aqua.bgw.visual.ColorVisual

/**
 * scene displayed when a round ends.
 *
 * @param rootService The central service.
 */
class NextRoundScene(private val rootService: RootService) : MenuScene(1920, 1080), Refreshable {

        private val infoLabel = Label(
            posX = 0,
            posY = 400,
            width = 1920,
            height = 100, // Full width to center text easily if alignment is supported, otherwise manual centering
            text = "Next Round is the 3rd:",
            font = Font(size = 40, fontWeight = Font.FontWeight.BOLD, color = Color.RED)
        )

        val promptButton = Button(
            posX = 0, posY = 0,
            width = 1920, height = 1080,
            text = "( Click anywhere to continue )",
            font = Font(size = 25, color = Color.BLACK, fontStyle = Font.FontStyle.ITALIC)
        ).apply { visual= ColorVisual.TRANSPARENT }

        init {
            addComponents(infoLabel, promptButton)
            }

        /**
        * function to update the round number
        */
        fun updateRound(round: Int) {
            val suffix = when (round) {
                1 -> "st"
                2 -> "nd"
                3 -> "rd"
                else -> "th"
            }
            infoLabel.text = "Next Round is the $round$suffix:"
        }
}