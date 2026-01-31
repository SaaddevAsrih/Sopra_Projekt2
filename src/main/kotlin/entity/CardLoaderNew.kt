package entity

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

/**
 * loads and splits cards into two Lists as a returned pair
 * transforms them into domain objects
 * regions +  sanctuaries
 */
object CardLoaderNew {

    /**
     * loads all card data from json resource + transforms them into domain objects
     * parses + separates them based on type into region or sanctuary
     * @return a Pair containing: RegionCard list (first) + SanctuaryCard list (second)
     * @throws IllegalStateException if resource file is wrong
     */
    fun loadAllCards(): Pair<List<RegionCard>, List<SanctuaryCard>> {
        val jsonString = this::class.java.getResource("/faraway_cards_v2.json")?.readText()
            ?: error("resource not found")

        val cardDtos: List<CardDtoNew> = Json.Default.decodeFromString(jsonString)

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

    /**
     * function to transform in a RegionCard
     * @param card  the card to be transformed
     */
    private fun dtoToRegionCard(card: CardDtoNew): RegionCard {
        return RegionCard(
            id = card.id,
            night = card.time.night,
            questScore = card.quest?.fame ?: 0,
            clue = card.clue,
            color = biomeToColor(card.biome),
            wonder = card.wonders.firstWonder(),
            requirementsNight = card.quest?.types?.contains("night") == true,
            requirementsClue = card.quest?.types?.contains("clue") == true,
            requirementsQuartet = card.quest?.types?.contains("biome_all") == true,
            requirementsWonder = requirementsWonder(card),
            requirementsColor = requirementsColor(card),
            explorationTime = card.time.duration,
            prerequisite = card.quest?.prerequisites?.toWonderList().orEmpty()
        )
    }

    /**
     * function to transform in a SanctuaryCard
     * @param card  the card to be transformed
     */
    private fun dtoToSanctuaryCard(card: CardDtoNew): SanctuaryCard {
        return SanctuaryCard(
            id = card.id,
            night = card.time.night,
            questScore = card.quest?.fame ?: 0,
            clue = card.clue,
            color = biomeToColor(card.biome),
            wonder = card.wonders.firstWonder(),
            requirementsNight = card.quest?.types?.contains("night") == true,
            requirementsClue = card.quest?.types?.contains("clue") == true,
            requirementsQuartet = card.quest?.types?.contains("biome_all") == true,
            requirementsWonder = requirementsWonder(card),
            requirementsColor = requirementsColor(card)
        )
    }

    /**
     * function to transform the biome in a color
     * @param biome the biome of a card
     */
    private fun biomeToColor(biome: BiomeNew): Color {
        return when (biome) {
            BiomeNew.BLUE -> Color.BLUE
            BiomeNew.GREEN -> Color.GREEN
            BiomeNew.RED -> Color.RED
            BiomeNew.YELLOW -> Color.YELLOW
            BiomeNew.NONE -> Color.NONE
        }
    }

    /**
     * function to transform all color requirements
     * @param card the card to be transformed
     */
    private fun requirementsColor(card: CardDtoNew): List<Color> {
        val types = card.quest?.types.orEmpty()
        val colors = buildList {
            if ("biome_blue" in types) add(Color.BLUE)
            if ("biome_yellow" in types) add(Color.YELLOW)
            if ("biome_red" in types) add(Color.RED)
            if ("biome_green" in types) add(Color.GREEN)
        }
        return colors
    }

    /**
     * function to transform all wonder requirements
     * @param card the card to be transformed
     */
    private fun requirementsWonder(card: CardDtoNew): List<Wonder> {
        val types = card.quest?.types.orEmpty()
        val wonders = buildList {
            if ("wonders_mineral" in types) add(Wonder.MINERAL)
            if ("wonders_animal" in types) add(Wonder.ANIMAL)
            if ("wonders_plant" in types) add(Wonder.PLANT)
        }
        return wonders
    }

    /**
     * function to create a list with all wonders of a card
     */
    private fun WondersDtoNew.toWonderList(): List<Wonder> = buildList {
        repeat(mineral) { add(Wonder.MINERAL) }
        repeat(animal) { add(Wonder.ANIMAL) }
        repeat(plant) { add(Wonder.PLANT) }
    }

    /**
     * function to transform wonders
     */
    private fun WondersDtoNew.firstWonder(): Wonder = when {
        mineral > 0 -> Wonder.MINERAL
        animal > 0 -> Wonder.ANIMAL
        plant > 0 -> Wonder.PLANT
        else -> Wonder.NONE
    }
}

/**
 * class for cards
 */
@Serializable
data class CardDtoNew(
    val id: Int,
    val sanctuary: Boolean,
    val biome: BiomeNew,
    val time: TimeDtoNew,
    val wonders: WondersDtoNew,
    val clue: Boolean,
    val quest: QuestDtoNew? = null
)

/**
 * class for colours
 */
@Serializable
enum class BiomeNew {
    @SerialName("none") NONE,
    @SerialName("blue") BLUE,
    @SerialName("green") GREEN,
    @SerialName("yellow") YELLOW,
    @SerialName("red") RED
}

/**
 * class for time
 */
@Serializable
data class TimeDtoNew(
    val night: Boolean,
    val duration: Int
)

/**
 * class for wonders
 */
@Serializable
data class WondersDtoNew(
    val mineral: Int,
    val animal: Int,
    val plant: Int
)

/**
 * class for quests
 */
@Serializable
data class QuestDtoNew(
    val fame: Int,
    val prerequisites: WondersDtoNew,
    val types: List<String>
)