package gui

import tools.aqua.bgw.style.BorderRadius
import tools.aqua.bgw.visual.ImageVisual

/**
 * Provides access to the src/main/resources/ that contains all card images.
The files are named fileXXX, where XXX is the CardId+1. The regionCard background is named tile000 and
the sanctuaryCard background is named tile114.
 */
class CardImageLoader {

    private val frontSideCache = mutableMapOf<Int, ImageVisual>()
    private val backSideCache = mutableMapOf<String, ImageVisual>()

    /**
     * Returns ImageVisual for CardId 0-112
     * */
    fun getCardImage(cardId: Int): ImageVisual {
        if (cardId !in 0..112) {
            throw IllegalArgumentException("ID $cardId does not exist in card deck.")}

        return frontSideCache.getOrPut(cardId) {

            val fileName = if (cardId in 0..67) "region%03d.jpg".format(cardId+1)
            else "sanctuary%03d.jpg".format(cardId-67)
            if (cardId in 0..67) ImageVisual(fileName, 300, 300).apply{ style.borderRadius =
                BorderRadius(10.5) }
            else ImageVisual(fileName, 189, 291).apply { style.borderRadius= BorderRadius(10.5) }
        }
    }


    /**
     * Returns backside image:
    isSanctuary = false -> region-back.png (Region)
    isSanctuary = true  -> sanctuary-back.png (Sanctuary)
     */
    fun getBackside(isSanctuary: Boolean): ImageVisual {
        val fileName = if (isSanctuary) "sanctuary-back.jpg" else "region-back.jpg"
        return backSideCache.getOrPut(fileName) {

            if (isSanctuary) ImageVisual(fileName,
                713,
                1103).apply { style.borderRadius= BorderRadius(10.5) } else ImageVisual(fileName,
                1139, 1139).apply { style.borderRadius= BorderRadius(10.5) }}}


    /**
     * Helper func to tell apart regionCards and sanctuaryCards.
     * */
    fun isSanctuary(cardId: Int): Boolean = cardId in 68..112
}
