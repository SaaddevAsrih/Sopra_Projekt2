package entity

import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test

/**
 * class to test if loading all cards works
 */
class CardLoaderTest {

    /**
     * test if all cards can be extracted
     */
    @Test
    fun testLoadAllCardsExactContent() {
        val (regionCards, sanctuaryCards) = CardLoaderNew.loadAllCards()

        // 68 regions
        // 45 sanctuaries
        assertEquals(68, regionCards.size, "amount of region cards is wrong")
        assertEquals(45, sanctuaryCards.size, "amount of sanctuary cards is wrong")

        // card 1 JSON: "biome": "red", "duration": 1, "wonders": {"mineral": 1}
        val card1 = regionCards[0]
        assertEquals(1, card1.explorationTime, "time wrong")
        assertEquals(Color.RED, card1.color, "color wrong")
        assertEquals(Wonder.MINERAL, card1.wonder, "wonder wrong")
        assertEquals(0, card1.questScore, "shouldn't give points directly")

        // card 2 JSON: "biome": "blue", "duration": 2, "wonders": {"mineral": 2}
        val card2 = regionCards[1]
        assertEquals(2, card2.explorationTime, "time wrong")
        assertEquals(Color.BLUE, card2.color, "color wrong")
        assertEquals(Wonder.MINERAL, card2.wonder, "wonder wrong")

        // second last card in sanctuaryCards list
        // "biome": "none", "night": true, "wonders": {"animal": 1}
        val secondLastSanctuary = sanctuaryCards[sanctuaryCards.size - 2]
        assertEquals(Color.NONE, secondLastSanctuary.color, "color wrong")
        assertTrue(secondLastSanctuary.night, "should be a night card")
        assertEquals(Wonder.ANIMAL, secondLastSanctuary.wonder, "wonder wrong")

        // last card "biome": "none", "night": true, "wonders": {"plant": 1}
        val lastSanctuary = sanctuaryCards.last()
        assertEquals(Color.NONE, lastSanctuary.color, "color wrong")
        assertTrue(lastSanctuary.night, "should be a night card")
        assertEquals(Wonder.PLANT, lastSanctuary.wonder, "wonder wrong")
    }

    /**
     * card with id 17 for more complex test; green, 18 time, 10 points for "biome_all"
     */
    @Test
    fun testComplexQuestCard() {
        val (regionCards, _) = CardLoaderNew.loadAllCards()

        val complexCard = regionCards[17]

        assertEquals(18, complexCard.explorationTime, "time wrong")
        assertEquals(Color.GREEN, complexCard.color, "color wrong")
        assertEquals(10, complexCard.questScore, "fame wrong")
        assertTrue(complexCard.requirementsQuartet, "should have quartet as requirement")
    }
}