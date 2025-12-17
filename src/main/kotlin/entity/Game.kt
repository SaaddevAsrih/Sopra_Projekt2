package entity

/**
 * Die Klasse [Game] repräsentiert das Spiel.
 *
 * @param players ist die Liste von Spielern.
 * @param hotSeat ob das Spiel im hotseat gespielt werden soll.
 * @param randomOrder ob die Spielerreihenfolge zufällig sein soll oder nicht.
 * @param advancedMode ob fünf oder drei Karten verteilt werden soll.
 *
 * @property redoStack ist der redo Stapel um Züge wiederherzustellen, er ist am Anfang leer.
 * @property undoStack ist der undo Stapel um Züge rückgängig zu machen, er ist am Anfang leer.
 * @property savedGame ist das gespeicherte Spiel, es ist am Anfang null.
 */
class Game(players : List<Player>,
           hotSeat : Boolean,
           advancedMode : Boolean,
           randomOrder : Boolean) :
           SnapshotOfGame(players, hotSeat, advancedMode, randomOrder)
{
    var redoStack : MutableList<SnapshotOfGame> = mutableListOf()
    var undoStack : MutableList<SnapshotOfGame> = mutableListOf()
    var savedGame : SnapshotOfGame? = null
}