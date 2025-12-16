package entity

open class SanctuaryCard(val night : Boolean,
                         val questScore : Int,
                         val clue : Boolean,
                         val color : Color,
                         val wonder : Wonder,
                         val requirementsNight : Boolean,
                         val requirementsClue : Boolean,
                         val requirementsQuartet : Boolean,
                         val requirementsWonder : List<Wonder>,
                         val requirementsColor : List<Color>)
{
}