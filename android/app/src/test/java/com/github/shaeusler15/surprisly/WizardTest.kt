package com.github.shaeusler15.surprisly

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class WizardTest {

    @Test
    fun `length controls card count with cover first and finale last`() {
        for (length in WizardLength.entries) {
            val surprise = generateSurprise(WizardAnswers(length = length))
            assertEquals(length.cardCount, surprise.cards.size)
            assertEquals(CardType.COVER, surprise.cards.first().type)
            assertEquals(CardType.FINALE, surprise.cards.last().type)
        }
    }

    @Test
    fun `photos add placeholders, no photos means text only`() {
        val withPhotos = generateSurprise(WizardAnswers(withPhotos = true))
        assertTrue(withPhotos.cards.any { it.type == CardType.TEXT_IMAGE })

        val withoutPhotos = generateSurprise(WizardAnswers(withPhotos = false))
        assertTrue(withoutPhotos.cards.none { it.type == CardType.TEXT_IMAGE })
        assertTrue(withoutPhotos.cards.none { it.type == CardType.IMAGE })
    }

    @Test
    fun `recipient name lands in title and cover`() {
        val surprise = generateSurprise(
            WizardAnswers(
                occasion = WizardOccasion.BIRTHDAY,
                recipientName = "Anna",
            ),
        )
        assertEquals("Geburtstag für Anna", surprise.title)
        assertTrue(surprise.cards.first().headline.contains("Anna"))
    }

    @Test
    fun `every occasion and tone generates non-empty texts`() {
        for (occasion in WizardOccasion.entries) {
            for (tone in WizardTone.entries) {
                val surprise = generateSurprise(
                    WizardAnswers(occasion = occasion, tone = tone, length = WizardLength.LONG),
                )
                assertTrue(surprise.title.isNotBlank())
                assertTrue(surprise.cards.all { it.headline.isNotBlank() })
            }
        }
    }

    @Test
    fun `theme suggestion follows tone and occasion`() {
        assertEquals("playful", suggestedThemeSlug(WizardAnswers(tone = WizardTone.FUNNY)))
        assertEquals("minimal", suggestedThemeSlug(WizardAnswers(tone = WizardTone.SHORT)))
        assertEquals(
            "playful",
            suggestedThemeSlug(WizardAnswers(occasion = WizardOccasion.BIRTHDAY)),
        )
        assertEquals("warm", suggestedThemeSlug(WizardAnswers()))
    }
}
