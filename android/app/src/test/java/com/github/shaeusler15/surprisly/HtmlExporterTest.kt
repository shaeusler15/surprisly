package com.github.shaeusler15.surprisly

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class HtmlExporterTest {

    @Test
    fun `export is a single self-contained file without external requests`() {
        val html = HtmlExporter.export(demoSurprises().first())

        assertTrue(html.startsWith("<!DOCTYPE html>"))
        assertTrue(html.contains("<style>"))
        assertTrue(html.contains("<script>"))
        // No CDN, no fonts, no remote images: must work fully offline.
        assertFalse(html.contains("http://"))
        assertFalse(html.contains("https://"))
        assertFalse(html.contains("src="))
        assertFalse(html.contains("@import"))
    }

    @Test
    fun `export contains every card and escapes user text`() {
        val surprise = Surprise(
            title = "Test <b>&\"'",
            cards = listOf(
                StoryCard(CardType.COVER, headline = "<script>alert(1)</script>"),
                StoryCard(CardType.TEXT, headline = "Hallo", bodyText = "Zeile 1\nZeile 2"),
                StoryCard(CardType.FINALE, headline = "Ende"),
            ),
        )

        val html = HtmlExporter.export(surprise)

        assertEquals(3, Regex("""class="card """).findAll(html).count())
        assertTrue(html.contains("&lt;script&gt;alert(1)&lt;/script&gt;"))
        assertFalse(html.contains("<script>alert(1)</script>"))
        assertTrue(html.contains("Zeile 1<br>Zeile 2"))
        assertTrue(html.contains("data-action=\"open\""))
        assertTrue(html.contains("data-action=\"restart\""))
    }

    @Test
    fun `images are embedded as data uris`() {
        val card = StoryCard(CardType.IMAGE, imageUri = "card-1.jpg")
        val surprise = Surprise(title = "Foto", cards = listOf(card))
        val dataUri = "data:image/jpeg;base64,/9j/abc123"

        val html = HtmlExporter.export(surprise, mapOf(card.id to dataUri))

        assertTrue(html.contains("""<img src="$dataUri" alt="">"""))
        assertFalse(html.contains("Bild folgt"))
    }

    @Test
    fun `voice notes are embedded as audio data uris`() {
        val card = StoryCard(
            CardType.VOICE,
            headline = "Für dich",
            audioUri = "card-1.m4a",
        )
        val surprise = Surprise(title = "Stimme", cards = listOf(card))
        val dataUri = "data:audio/mp4;base64,AAAAabc123"

        val html = HtmlExporter.export(
            surprise,
            audioDataUris = mapOf(card.id to dataUri),
        )

        assertTrue(html.contains("""<audio class="voice-audio" controls"""))
        assertTrue(html.contains("""src="$dataUri""""))
        assertFalse(html.contains("Sprachnachricht folgt"))
        assertFalse(html.contains("http://"))
        assertFalse(html.contains("https://"))
    }

    @Test
    fun `voice card without recording renders a placeholder`() {
        val surprise = Surprise(
            title = "Stimme",
            cards = listOf(StoryCard(CardType.VOICE, headline = "Für dich")),
        )

        val html = HtmlExporter.export(surprise)

        assertTrue(html.contains("Sprachnachricht folgt"))
        assertFalse(html.contains("<audio"))
    }

    @Test
    fun `file name is a safe slug`() {
        assertEquals("fuer-dich.html", HtmlExporter.fileName(demoSurprises().first()))
        assertEquals(
            "ueberraschung.html",
            HtmlExporter.fileName(Surprise(title = "!!!")),
        )
    }
}
