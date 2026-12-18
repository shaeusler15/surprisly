package com.github.shaeusler15.surprisly

import androidx.compose.ui.graphics.Color
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ThemeTest {

    @Test
    fun `eight themes with unique slugs`() {
        assertEquals(8, SurpriseThemes.size)
        assertEquals(8, SurpriseThemes.map { it.slug }.toSet().size)
    }

    @Test
    fun `hex colors parse and round-trip`() {
        assertEquals(Color(0xFFE11D48), parseHexColor("#E11D48"))
        assertEquals(Color(0xFFE11D48), parseHexColor("e11d48"))
        assertEquals("#E11D48", Color(0xFFE11D48).toHex())
        assertNull(parseHexColor(null))
        assertNull(parseHexColor(""))
        assertNull(parseHexColor("#12345"))
        assertNull(parseHexColor("keine-farbe"))
    }

    @Test
    fun `custom accent overrides theme accent with readable on-color`() {
        val surprise = Surprise(title = "Test", themeSlug = "warm", customAccentColor = "#FACC15")
        assertEquals(Color(0xFFFACC15), surprise.theme.accentColor)
        assertEquals(Color(0xFF171717), surprise.theme.onAccentColor)

        val dark = Surprise(title = "Test", themeSlug = "warm", customAccentColor = "#171717")
        assertEquals(Color.White, dark.theme.onAccentColor)
    }

    @Test
    fun `without custom accent the theme accent stays`() {
        val surprise = Surprise(title = "Test", themeSlug = "nacht")
        assertEquals(themeBySlug("nacht").accentColor, surprise.theme.accentColor)
        assertTrue(surprise.theme.gradient.isNotEmpty())
    }

    @Test
    fun `palette colors are all valid hex`() {
        assertTrue(AccentPalette.all { parseHexColor(it) != null })
    }
}
