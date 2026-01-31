package entity

import kotlinx.serialization.Serializable

/**
 * represents a region card in Faraway.
 *
 * @param night Indicates whether this region card has a Night symbol.
 * @param questScore The point value that this region's quest provides.
 * @param clue Indicates whether this region has a Clue symbol.
 * @param color The color which this region have.
 * @param wonder The Wonder symbols that this region has.
 * @param requirementsNight Indicates whether this region's quest has Night cards as a requirement.
 * @param requirementsClue Indicates whether this region's quest has Clue symbols as a requirement.
 * @param requirementsQuartet Indicates whether the quest requires a quartet.
 * @param requirementsWonder The required Wonder symbols for this quest's requirement.
 * @param requirementsColor The required color  for this quest's requirement.
 *
 * @param explorationTime time needed to explore the region.
 * @property explorationTime time needed to explore the region.
 * @param prerequisite
 * @property prerequisite
 *
 * @param collectedPoints tells how many points this card has brought at the end of the game.
 * @property collectedPoints tells how many points this card has brought at the end of the game.
 */

@Serializable
data class RegionCard(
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
                val explorationTime: Int,
                val prerequisite: List<Wonder>,
                var collectedPoints : Int = 0
)