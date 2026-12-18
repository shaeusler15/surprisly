package com.github.shaeusler15.surprisly

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ModelTest {

    @Test
    fun `remix is a real copy in draft state with lineage`() {
        val original = demoSurprises().first()
        val copy = original.duplicated()

        assertNotEquals(original.id, copy.id)
        assertEquals(original.id, copy.sourceSurpriseId)
        assertEquals(SurpriseStatus.DRAFT, copy.status)
        assertEquals(original.cards.size, copy.cards.size)
        copy.cards.zip(original.cards).forEach { (copied, source) ->
            assertNotEquals(source.id, copied.id)
            assertEquals(source.headline, copied.headline)
            assertEquals(source.type, copied.type)
        }
    }

    @Test
    fun `moving a card reorders and clamps to bounds`() {
        val cards = listOf(
            StoryCard(type = CardType.COVER, headline = "A"),
            StoryCard(type = CardType.TEXT, headline = "B"),
            StoryCard(type = CardType.FINALE, headline = "C"),
        )

        assertEquals(listOf("B", "C", "A"), cards.moved(0, 2).map { it.headline })
        assertEquals(listOf("C", "A", "B"), cards.moved(2, -5).map { it.headline })
        assertEquals(cards, cards.moved(1, 1))
        assertEquals(cards, cards.moved(9, 0))
    }

    @Test
    fun `restore merge adds imported surprises and remaps id collisions`() {
        val existing = demoSurprises()
        val imported = demoSurprises()

        val merged = mergeSurprises(existing, imported)

        assertEquals(existing.size + imported.size, merged.size)
        assertEquals(merged.size, merged.map { it.id }.distinct().size)
        // Originals stay untouched at the front.
        assertEquals(existing.map { it.id }, merged.take(existing.size).map { it.id })
    }

    @Test
    fun `new surprise starts as draft without lineage`() {
        val surprise = newSurprise()
        assertEquals(SurpriseStatus.DRAFT, surprise.status)
        assertNull(surprise.sourceSurpriseId)
        assertEquals(CardType.COVER, surprise.cards.first().type)
        assertEquals(CardType.FINALE, surprise.cards.last().type)
    }
}
