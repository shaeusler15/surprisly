package com.github.shaeusler15.surprisly

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class TextEngineTest {

    @Test
    fun `composed texts are deterministic per variant and differ across variants`() {
        val answers = WizardAnswers(
            occasion = WizardOccasion.BIRTHDAY,
            recipientName = "Anna",
            variant = 0,
        )
        val first = composedMiddleTexts(answers)
        val again = composedMiddleTexts(answers)
        val reshuffled = composedMiddleTexts(answers.copy(variant = 1))

        assertEquals(first, again)
        assertTrue(first.map { it.body }.toSet() != reshuffled.map { it.body }.toSet())
        assertTrue(first.all { it.headline.isNotBlank() && it.body.isNotBlank() })
    }

    @Test
    fun `name is woven in sparingly`() {
        val answers = WizardAnswers(recipientName = "Anna", variant = 3)
        val texts = composedMiddleTexts(answers, count = 6)
        val withName = texts.count { "Anna" in it.body }
        assertTrue("name should appear, was $withName", withName in 1..2)
    }

    @Test
    fun `colleague texts stay non-romantic even on valentine`() {
        for (variant in 0..5) {
            val answers = WizardAnswers(
                occasion = WizardOccasion.VALENTINE,
                relation = WizardRelation.COLLEAGUE,
                variant = variant,
            )
            val bodies = composedMiddleTexts(answers).joinToString(" ") { it.body }
            assertFalse(bodies.contains("Lieblingsmensch"))
            assertFalse(bodies.contains("liebe dich", ignoreCase = true))
        }
    }

    @Test
    fun `memory card embeds the memory with intro and reflection`() {
        val answers = WizardAnswers(
            memory = "an den Abend am See, als wir bis zum Sonnenaufgang geredet haben",
        )
        val card = memoryCardText(answers)

        assertTrue(card.body.contains("An den Abend am See"))
        assertTrue(card.body.contains("Sonnenaufgang geredet haben."))
        // Intro before and reflection after the memory itself.
        assertTrue(card.body.length > answers.memory.length + 20)
    }

    @Test
    fun `normalize sentence capitalises and punctuates`() {
        assertEquals("Hallo welt.", normalizeSentence("  hallo   welt "))
        assertEquals("Schon gut!", normalizeSentence("schon gut!"))
        assertEquals("", normalizeSentence("   "))
    }

    @Test
    fun `generated surprise has no duplicate texts with engine pool`() {
        for (occasion in WizardOccasion.entries) {
            for (tone in WizardTone.entries) {
                for (variant in 0..3) {
                    val surprise = generateSurprise(
                        WizardAnswers(
                            occasion = occasion,
                            tone = tone,
                            length = WizardLength.LONG,
                            withPhotos = false,
                            recipientName = "Mia",
                            memory = "an unseren Ausflug ans Meer",
                            variant = variant,
                        ),
                    )
                    val headlines = surprise.cards.map { it.headline.lowercase() }
                    val bodies = surprise.cards.map { it.bodyText.lowercase() }
                        .filter { it.isNotBlank() }
                    assertEquals(
                        "duplicate headline for $occasion/$tone/v$variant: $headlines",
                        headlines.size,
                        headlines.toSet().size,
                    )
                    assertEquals(
                        "duplicate body for $occasion/$tone/v$variant",
                        bodies.size,
                        bodies.toSet().size,
                    )
                }
            }
        }
    }
}
