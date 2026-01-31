package gui

import service.Refreshable
import tools.aqua.bgw.components.uicomponents.Button
import tools.aqua.bgw.core.Alignment
import tools.aqua.bgw.core.Color
import tools.aqua.bgw.core.MenuScene
import tools.aqua.bgw.style.BorderRadius
import tools.aqua.bgw.util.Font
import tools.aqua.bgw.visual.ColorVisual
import tools.aqua.bgw.visual.ImageVisual

class ScoreSheetScene : MenuScene(1920, 1080), Refreshable{

    val backEndSceneButton = Button(
        posX = 1580,
        posY = 1000,
        width = 300,
        height = 80,
        text = "Back",
        font = Font(
            size = 40,
            color = Color(0x6D5D8E),
            family = "Arial",
            fontWeight = Font.FontWeight.BOLD,
            fontStyle = Font.FontStyle.NORMAL
        ),
        alignment = Alignment.CENTER,
        isWrapText = false,
        visual = ColorVisual.WHITE.apply { style.borderRadius= BorderRadius(18.0) }
    )
    init{
        background = ImageVisual("tabelle.png")
        addComponents(backEndSceneButton)
    }

}