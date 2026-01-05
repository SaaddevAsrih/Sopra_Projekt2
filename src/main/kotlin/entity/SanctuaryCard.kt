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
 */
@Serializable
abstract class SanctuaryCard{
    abstract val night : Boolean
    abstract val questScore : Int
    abstract val clue : Boolean
    abstract val color : Color
    abstract val wonder : Wonder
    abstract val requirementsNight : Boolean
    abstract val requirementsClue : Boolean
    abstract val requirementsQuartet : Boolean
    abstract val requirementsWonder : List<Wonder>
    abstract val requirementsColor : List<Color>
}
