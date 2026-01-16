package service

import entity.Game
import service.bot.BotService

/**
 * The root service class is responsible for managing services and the entity layer reference.
 * This class acts as a central hub for every other service within the application.
 * The root service has the following current services:
 * @property gameService
 * @property playerActionService
 * @property testBotService
 */
class RootService {
    val gameService = GameService(this)
    val playerActionService = PlayerActionService(this)
    val testBotService = BotService(this)
    val tournamentBotService = TournamentBotService(this)

    /**
     * The current game can be null, if no game ist aktiv.
     */
    var currentGame : Game? = null

    /**
     * Adds the provided [newRefreshable] to all services connected
     * to this root service
     */
    fun addRefreshable(newRefreshable: Refreshable) {
        gameService.addRefreshable(newRefreshable)
        playerActionService.addRefreshable(newRefreshable)
        testBotService.addRefreshable(newRefreshable)
        tournamentBotService.addRefreshable(newRefreshable)
    }

    /**
     * Adds each of the provided [newRefreshables] to all services
     * connected to this root service
     */
    fun addRefreshables(vararg newRefreshables: Refreshable) {
        newRefreshables.forEach { addRefreshable(it) }
    }
}