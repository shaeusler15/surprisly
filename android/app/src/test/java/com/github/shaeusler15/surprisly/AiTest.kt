package com.github.shaeusler15.surprisly

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AiTest {

    @Test
    fun `catalog has a recommended model and alternatives`() {
        assertTrue(AiModels.size >= 2)
        assertEquals(1, AiModels.count { it.recommended })
        assertTrue(AiModels.all { it.url.startsWith("https://") && it.sizeBytes > 0 })
        assertEquals(AiModels.size, AiModels.map { it.id }.distinct().size)
    }

    @Test
    fun `parser reads title pipe text lines`() {
        val raw = """
            Hier sind deine Karten:
            1. Alles Gute | Ich wünsche dir einen wunderbaren Tag voller Lachen.
            - **Danke dir** | Schön, dass es dich gibt, heute und an jedem Tag.
            Diese Zeile hat kein Trennzeichen
            Zu kurz | Nein
        """.trimIndent()
        val texts = parseAiCardTexts(raw)
        assertEquals(2, texts.size)
        assertEquals("Alles Gute", texts[0].headline)
        assertEquals("Danke dir", texts[1].headline)
    }

    @Test
    fun `prompt carries occasion name memory and format`() {
        val prompt = aiPrompt(
            WizardAnswers(
                occasion = WizardOccasion.BIRTHDAY,
                recipientName = "Mia",
                memory = "Abend am See",
            ),
            count = 4,
        )
        assertTrue("Geburtstag" in prompt)
        assertTrue("Mia" in prompt)
        assertTrue("Abend am See" in prompt)
        assertTrue("Titel | Text" in prompt)
    }

    @Test
    fun `ai texts lead the generated middle cards`() {
        val ai = listOf(AiCardText("Von der KI", "Ein ganz persönlicher Text nur für dich."))
        val surprise = generateSurprise(
            WizardAnswers(withPhotos = false),
            aiTexts = ai,
        )
        assertTrue(surprise.cards.any { it.headline == "Von der KI" })
    }
}
