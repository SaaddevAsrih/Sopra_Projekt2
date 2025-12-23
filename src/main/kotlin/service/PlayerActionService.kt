package service

import entity.Game

class PlayerActionService(private val rootService: RootService): AbstractRefreshingService() {

    fun chooseSanctuary(indexSanctuary: Int) {

    }

    fun chooseRegionFromTable(indexRegion: Int) {

    }

    fun playRegionFromHand(indexRegion: Int) {

    }

    fun save(destination: String) {

    }

    fun load(destination: String) {

    }

    /**
     * Undoes the last move played
     * Preconditions:
     * - At least one move has been played.
     * - It is not a network game.
     * Postconditions:
     * - The snapshot has been removed from the list of moves.
     * - The snapshot has been added to the redo list.
     * - The game state has been reverted to the snapshot.
     * @throws IllegalStateException if there is no move to undo
     * @throws IllegalStateException if it is a network game
     * @returns This method has no return value (`Unit`).
     */
    fun undo() {
        var game: Game = rootService.currentGame ?: throw IllegalStateException("No aktiv game found.")
        if (game.undoStack.isEmpty()) throw IllegalStateException ("No move to undo.")
        if (!game.hotSeat) throw IllegalStateException("In network games undo is forbidden.")
        rootService.currentGame = game.undoStack.last() as Game? // prüfen
        checkNotNull(game)
        game = rootService.currentGame!!
        val state = game.undoStack.removeLast()
        game.redoStack.add(state)

        onAllRefreshables { refreshAfterUndo() }
    }

    /**
     * re-executes the last undone move
     * Preconditions:
     * - The redo list is not empty
     * - The game is not a network game
     * Postconditions:
     * - The snapshot has been removed from the redo list
     * - The snapshot has been added to the list of moves
     * - The snapshot has been restored
     * @throws IllegalStateException if no move has been made previously
     * @throws IllegalStateException if there is no move to undo
     * @throws IllegalStateException if it is a network game
     * @returns This method has no return value (`Unit`).
     */
    fun redo() {
        var game: Game = rootService.currentGame ?: throw IllegalStateException("No aktiv game found.")
        if (game.redoStack.isEmpty()) throw IllegalStateException ("No move to redo.")
        if (!game.hotSeat) throw IllegalStateException("In network games redo is forbidden.")
        rootService.currentGame = game.undoStack.last() as Game?
        checkNotNull(game)
        game = rootService.currentGame!!
        val state = game.redoStack.removeLast()
        game.undoStack.add(state)

        onAllRefreshables { refreshAfterRedo() }
    }
}