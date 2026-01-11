package entity

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

/**
 * loads and splits cards into two Lists as a returned pair
 * transforms them into domain objects
 * regions +  sanctuaries
 */
object CardLoader {

    /**
     * loads all card data from json resource + transforms them into domain objects
     * parses + separates them based on type into region or sanctuary
     * @return a Pair containing: RegionCard list (first) + SanctuaryCard list (second)
     * @throws IllegalStateException if resource file is wrong
     */
    fun loadAllCards(): Pair<List<RegionCard>, List<SanctuaryCard>> {
        val jsonString = this::class.java.getResource("/faraway_cards.json")?.readText()
            ?: error("resource not found")

        val cardDtos: List<CardDto> = Json.Default.decodeFromString(jsonString)

        val regionCards = mutableListOf<RegionCard>()
        val sanctuaryCards = mutableListOf<SanctuaryCard>()

        for (dto in cardDtos) {
            if (dto.sanctuary) {
                sanctuaryCards.add(dtoToSanctuaryCard(dto))
            } else {
                regionCards.add(dtoToRegionCard(dto))
            }
        }

        return Pair(regionCards, sanctuaryCards)
    }

    private fun dtoToRegionCard(card: CardDto): RegionCard {
        return RegionCard(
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
    }

    private fun dtoToSanctuaryCard(card: CardDto): SanctuaryCard {
        return SanctuaryCard(
            night = card.time.night,
            questScore = card.quest?.fame ?: 0,
            clue = card.clue,
            color = biomeToColor(card.biome),
            wonder = card.wonders.firstWonder(),
            requirementsNight = card.quest?.types?.contains("night") == true,
            requirementsClue = card.quest?.types?.contains("clue") == true,
            requirementsQuartet = card.quest?.types?.contains("biome_all") == true,
            requirementsWonder = card.quest?.prerequisites?.toWonderList().orEmpty(),
            requirementsColor = requirementsColor(card)
        )
    }

    private fun biomeToColor(biome: Biome): Color {
        return when (biome) {
            Biome.BLUE -> Color.BLUE
            Biome.GREEN -> Color.GREEN
            Biome.RED -> Color.RED
            Biome.YELLOW -> Color.YELLOW
            Biome.NONE -> Color.NONE
        }
    }

    private fun requirementsColor(card: CardDto): List<Color> {
        val types = card.quest?.types.orEmpty()
        val colors = buildList {
            if ("biome_blue" in types) add(Color.BLUE)
            if ("biome_yellow" in types) add(Color.YELLOW)
            if ("biome_red" in types) add(Color.RED)
            if ("biome_green" in types) add(Color.GREEN)
        }
        return colors.ifEmpty { listOf(Color.NONE) }
    }

    private fun WondersDto.toWonderList(): List<Wonder> = buildList {
        repeat(mineral) { add(Wonder.MINERAL) }
        repeat(animal) { add(Wonder.ANIMAL) }
        repeat(plant) { add(Wonder.PLANT) }
    }.ifEmpty { listOf(Wonder.NONE) }

    private fun WondersDto.firstWonder(): Wonder = when {
        mineral > 0 -> Wonder.MINERAL
        animal > 0 -> Wonder.ANIMAL
        plant > 0 -> Wonder.PLANT
        else -> Wonder.NONE
    }
}

@Serializable
data class CardDto(
    val id: Int,
    val sanctuary: Boolean,
    val biome: Biome,
    val time: TimeDto,
    val wonders: WondersDto,
    val clue: Boolean,
    val quest: QuestDto? = null
)

@Serializable
enum class Biome {
    @SerialName("none") NONE,
    @SerialName("blue") BLUE,
    @SerialName("green") GREEN,
    @SerialName("yellow") YELLOW,
    @SerialName("red") RED
}

@Serializable
data class TimeDto(
    val night: Boolean,
    val duration: Int
)

@Serializable
data class WondersDto(
    val mineral: Int,
    val animal: Int,
    val plant: Int
)

@Serializable
data class QuestDto(
    val fame: Int,
    val prerequisites: WondersDto,
    val types: List<String>
)