package entity

import kotlinx.serialization.Serializable

/**
 * Repräsentiert eine Heiligtum-Karte im Faraway-Spiel.
 *
 *
 *
 * @param night Indicates whether this Sanctuary has a Night symbol.
 * @property questScore The point value that this Sanctuary's quest provides
 * @param clue Indicates whether this Sanctuary has a Clue symbol
 * @param color The color which this Sanctuary have
 * @param wonder The Wonder symbols that this Sanctuary has.
 * @param requirementsNight Indicates whether this Sanctuary's quest has Night cards as a requirement
 * @param requirementsClue Indicates whether this Sanctuary's quest has Clue symbols as a requirement.
 * @param requirementsQuartet Indicates whether the quest requires a quartet
 * @param requirementsWonder The required Wonder symbols for this quest's requirement
 * @property requirementsColor The required color  for this quest's requirement
 * @property collectedPoints tells how many points this card has brought at the end of the game.
 * @param collectedPoints tells how many points this card has brought at the end of the game.
 */
@Serializable
data class SanctuaryCard(
    val id: Int = -1,
    val night: Boolean,
    val questScore: Int,
    val clue: Boolean,
    val color: Color,
    val wonder: Wonder,
    val requirementsNight: Boolean,
    val requirementsClue: Boolean,
    val requirementsQuartet: Boolean,
    val requirementsWonder: List<Wonder>,
    val requirementsColor: List<Color>,
    var collectedPoints : Int = 0
)