package entity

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
 */
class RegionCard(night : Boolean,
                 questScore : Int,
                 clue : Boolean,
                 color : Color,
                 wonder : Wonder,
                 requirementsNight : Boolean,
                 requirementsClue : Boolean,
                 requirementsQuartet : Boolean,
                 requirementsWonder : List<Wonder>,
                 requirementsColor : List<Color>,
                 val explorationTime : Int,
                 val prerequisite : List<Wonder>) :
                 SanctuaryCard(night, questScore, clue, color, wonder,
                     requirementsNight, requirementsClue, requirementsQuartet,
                     requirementsWonder, requirementsColor)