package entity


/**
 * [TaskRequirement] is an enum class that has all possible task requirements (colors, wonders, night clue).
 * It is used in [Player.collectionArray] for the calculation of points.
 */

enum class TaskRequirement {
    BLUE,
    GREEN,
    RED,
    YELLOW,
    GREY,
    NONE_COLOR,

    MINERAL,
    ANIMAL,
    PLANT,
    NONE_WONDER,

    NIGHT,
    CLUE,

    NONE
}

