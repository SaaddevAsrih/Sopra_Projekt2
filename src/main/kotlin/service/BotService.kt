package service

class BotService(rootService: RootService): AbstractRefreshingService() {
    val testBotService = TestBotService(rootService)
    val tournamentBotService = TournamentBotService(rootService)

    fun determineNextMove(){

    }
}