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
    fun `twelve occasions available`() {
        assertEquals(12, WizardOccasion.entries.size)
    }

    @Test
    fun `variant reshuffles the middle texts`() {
        val first = generateSurprise(WizardAnswers(withPhotos = false, variant = 0))
        val second = generateSurprise(WizardAnswers(withPhotos = false, variant = 1))
        assertTrue(
            first.cards.map { it.headline } != second.cards.map { it.headline },
        )
    }

    @Test
    fun `personal memory becomes its own card`() {
        val surprise = generateSurprise(
            WizardAnswers(memory = "An den Abend am See …", withPhotos = false),
        )
        assertTrue(surprise.cards.any { it.bodyText == "An den Abend am See …" })

        val without = generateSurprise(WizardAnswers(withPhotos = false))
        assertTrue(without.cards.none { it.headline.contains("💭") })
    }

    @Test
    fun `no duplicate headlines or bodies in any combination`() {
        for (occasion in WizardOccasion.entries) {
            for (tone in WizardTone.entries) {
                for (length in WizardLength.entries) {
                    for (variant in 0..6) {
                        for (photos in listOf(true, false)) {
                            val surprise = generateSurprise(
                                WizardAnswers(
                                    occasion = occasion,
                                    tone = tone,
                                    length = length,
                                    variant = variant,
                                    withPhotos = photos,
                                    memory = "An den Abend am See …",
                                ),
                            )
                            val headlines = surprise.cards.map { it.headline.lowercase() }
                            assertEquals(
                                "duplicate headline for $occasion/$tone/$length/$variant/$photos: $headlines",
                                headlines.size,
                                headlines.toSet().size,
                            )
                            val bodies = surprise.cards.map { it.bodyText.lowercase() }
                                .filter { it.isNotBlank() }
                            assertEquals(bodies.size, bodies.toSet().size)
                        }
                    }
                }
            }
        }
    }

    @Test
    fun `christmas sequences match the prepared texts per tone`() {
        fun headlines(tone: WizardTone): List<String> = generateSurprise(
            WizardAnswers(
                occasion = WizardOccasion.CHRISTMAS,
                tone = tone,
                length = WizardLength.MEDIUM,
                withPhotos = false,
                recipientName = "Mia",
                memory = "Unser Abend im Dezember …",
            ),
        ).cards.map { it.headline }

        val warm = headlines(WizardTone.WARM)
        assertEquals("Frohe Weihnachten, Mia! 🎄", warm.first())
        assertTrue("warm headlines: $warm", warm.contains("Ein Jahr, viele Momente"))
        assertTrue(warm.contains("Dafür danke ich dir"))
        assertEquals("Auf ein gutes neues Jahr! ✨", warm.last())

        val funny = headlines(WizardTone.FUNNY)
        assertEquals("Achtung, Mia! ⚠️", funny.first())
        assertTrue(funny.any { it.startsWith("Bilanz ") })
        assertTrue(funny.contains("Offizielle Auszeichnung 🏆"))
        assertEquals("Frohe Weihnachten! 🎅", funny.last())

        val short = headlines(WizardTone.SHORT)
        assertEquals("Mia, frohe Weihnachten.", short.first())
        assertTrue(short.contains("Dieses Jahr war viel los."))
        assertTrue(short.contains("Danke."))
        assertEquals("Bis bald.", short.last())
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
