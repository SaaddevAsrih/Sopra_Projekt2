package service.message

import tools.aqua.bgw.net.common.GameAction
import tools.aqua.bgw.net.common.annotations.GameActionClass

/**
 * Binding for the game-initiating network message, as defined in `initMessage.json`.
 *
 * @property players List of players and their starting hand card IDs.
 * @property drawStack List of RegionCard IDs in the draw pile.
 * @property sanctuaryStack List of SanctuaryCard IDs in the sanctuary pile.
 * @property isAdvanced Whether advanced mode is active.
 */
@GameActionClass
data class InitMessage(
    val players: List<Pair<String, List<Int>>>,
    val drawStack: List<Int>,
    val sanctuaryStack: List<Int>,
    val isAdvanced: Boolean
) : GameAction() {
    override fun formatMessage(): String = "InitMessage: $players"
}
