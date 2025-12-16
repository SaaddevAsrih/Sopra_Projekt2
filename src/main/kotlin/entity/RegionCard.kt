package entity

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
                     requirementsWonder, requirementsColor) {
}