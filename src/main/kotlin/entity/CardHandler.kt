package entity

import kotlinx.serialization.json.Json
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * The parsed Object which is then transformed into our Card Object
 */
@Serializable
data class CardDto(
    val id: Int,
    val sanctuary: Boolean,
    val biome: Biome,
    val time: TimeDto,
    val wonders: Wonders,
    val clue: Boolean,
    val quest: QuestDto?
)

/**
 * Transforms the parsed JSON-Biome-String into our Colors
 */
@Serializable
enum class Biome {
    @SerialName("none") NONE,
    @SerialName("blue") BLUE,
    @SerialName("green") GREEN,
    @SerialName("yellow") YELLOW,
    @SerialName("red") RED
}

/**
 * Represents the time information of a card given in the JSON
 */
@Serializable
data class TimeDto(
    val night: Boolean,
    val duration: Int
)

/**
 * Represents the wonders information of a card given in the JSON
 */
@Serializable
data class Wonders(
    val mineral: Int,
    val animal: Int,
    val plant: Int
)

/**
 * Represents the quest information of a card given in the JSON
 */
@Serializable
data class QuestDto(
    val fame: Int,
    val prerequisites: Wonders,
    val types: List<String>
)

fun main() {
    val text = CardDto::class.java
        .getResource("/faraway_cards.json")
        ?.readText()
        ?: error("Resource /faraway_cards.json not found")
    val cards: List<CardDto> =
        Json.decodeFromString(text)
    println("Cards loaded: ${cards.size}")
    println("First ID: ${cards.first().id}")
    println("Last ID: ${cards.last().id}")

    val playDeck = mutableListOf<RegionCard>()
    for(card in cards) {
        playDeck.add(cardToRegionCard(card))
    }
    println("Region deck: ${playDeck.size}")
    println(cards[14].time.duration)
    println(playDeck[14].explorationTime)
}

/**
 * Transforms a cardObject from the JSON-Structure into our Card-Structure
 *
 * @param card The card in JSON-Structure
 * @return the transformed card
 */
fun cardToRegionCard(card : CardDto) : RegionCard {
    val newCard = RegionCard(
        night = card.time.night,
        questScore = card.quest?.fame ?: 0,
        clue = card.clue,
        color = biomeToColor(card.biome),
        wonder = card.wonders.firstWonder(),
        requirementsNight = card.quest?.types?.contains("night") == true,
        requirementsClue = card.quest?.types?.contains("clue") == true,
        requirementsQuartet = card.quest?.types?.contains("biome_all") == true,
        requirementsWonder = card.quest?.prerequisites?.toWonderList().orEmpty(),
        requirementsColor = requirementsColor(card),
        explorationTime = card.time.duration,
        prerequisite = card.quest?.prerequisites?.toWonderList().orEmpty()
    )
    return newCard
}

/**
 * Transforms a Biome into a Color
 *
 * @param biome The card's biome information
 * @return the biome's color
 */
fun biomeToColor(biome: Biome) : Color {
    return when (biome) {
        Biome.BLUE -> Color.BLUE
        Biome.GREEN -> Color.GREEN
        Biome.RED -> Color.RED
        Biome.YELLOW -> Color.YELLOW
        Biome.NONE -> Color.NONE
    }
}

/**
 * Transforms the requirements from the JSON which are in a String-Format into a List of Colors
 *
 * @param card the Card holding the needed information
 * @return a List of colors
 */
fun requirementsColor(card: CardDto): List<Color> {
    val types = card.quest?.types.orEmpty()

    val colors = buildList {
        if ("biome_blue" in types) add(Color.BLUE)
        if ("biome_yellow" in types) add(Color.YELLOW)
        if ("biome_red" in types) add(Color.RED)
        if ("biome_green" in types) add(Color.GREEN)
    }

    return colors.ifEmpty { listOf(Color.NONE) }
}

/**
 * Transforms the List of Wonders given in a <String,Int> Pair to a List of Wonder
 */
fun Wonders.toWonderList(): List<Wonder> =
    buildList {
        repeat(mineral) { add(Wonder.MINERAL) }
        repeat(animal) { add(Wonder.ANIMAL) }
        repeat(plant) { add(Wonder.PLANT) }
    }.ifEmpty {
        listOf(Wonder.NONE)
    }

/**
 * Takes the first match in Wonders and transforms it into a Wonder
 * This is just for testing, because we did not include the possibility of multiples here
 * our regionCard just has a wonder: Wonder and not a List
 */
fun Wonders.firstWonder(): Wonder =
    when {
        mineral > 0 -> Wonder.MINERAL
        animal > 0 -> Wonder.ANIMAL
        plant > 0 -> Wonder.PLANT
        else -> Wonder.NONE
    }
