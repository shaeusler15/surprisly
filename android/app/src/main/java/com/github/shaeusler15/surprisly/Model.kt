package com.github.shaeusler15.surprisly

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import java.util.UUID

/**
 * Creator-side model. Mirrors the Supabase schema
 * (supabase/migrations/20261218000000_initial_schema.sql) and the web
 * viewer's types (src/lib/types.ts), so syncing in the next step is a
 * straight mapping instead of a translation layer.
 */

enum class CardType(val label: String, val emoji: String) {
    COVER("Cover", "🎁"),
    TEXT("Text", "💬"),
    IMAGE("Bild", "🖼️"),
    TEXT_IMAGE("Text + Bild", "🌅"),
    VOICE("Sprachnachricht", "🎙️"),
    FINALE("Finale", "✨"),
}

enum class SurpriseStatus(val label: String) {
    DRAFT("Entwurf"),
    PUBLISHED("Aktiv"),
}

data class StoryCard(
    val type: CardType,
    val id: String = UUID.randomUUID().toString(),
    val headline: String = "",
    val bodyText: String = "",
    /** Local image file name in filesDir/images, or null. */
    val imageUri: String? = null,
    /** Local voice recording file name in filesDir/audio, or null. */
    val audioUri: String? = null,
)

data class SurpriseTheme(
    val slug: String,
    val name: String,
    val gradient: List<Color>,
    val textColor: Color,
    val mutedColor: Color,
    val accentColor: Color,
    val onAccentColor: Color,
    val fontFamily: FontFamily,
)

/** Built-in themes; the first three match src/lib/themes.ts and the DB seed. */
val SurpriseThemes: List<SurpriseTheme> = listOf(
    SurpriseTheme(
        slug = "warm",
        name = "Warm & Sanft",
        gradient = listOf(Color(0xFFFFF7ED), Color(0xFFFFE4E6), Color(0xFFFECDD3)),
        textColor = Color(0xFF431407),
        mutedColor = Color(0xFF431407).copy(alpha = 0.68f),
        accentColor = Color(0xFFE11D48),
        onAccentColor = Color.White,
        fontFamily = FontFamily.Serif,
    ),
    SurpriseTheme(
        slug = "minimal",
        name = "Minimalistisch",
        gradient = listOf(Color(0xFFFAFAFA), Color(0xFFFAFAFA)),
        textColor = Color(0xFF171717),
        mutedColor = Color(0xFF171717).copy(alpha = 0.60f),
        accentColor = Color(0xFF171717),
        onAccentColor = Color.White,
        fontFamily = FontFamily.SansSerif,
    ),
    SurpriseTheme(
        slug = "playful",
        name = "Verspielt",
        gradient = listOf(Color(0xFFFEF9C3), Color(0xFFBBF7D0), Color(0xFFA5F3FC)),
        textColor = Color(0xFF14532D),
        mutedColor = Color(0xFF14532D).copy(alpha = 0.70f),
        accentColor = Color(0xFF16A34A),
        onAccentColor = Color.White,
        fontFamily = FontFamily.Cursive,
    ),
    SurpriseTheme(
        slug = "nacht",
        name = "Nacht 🌙",
        gradient = listOf(Color(0xFF0F172A), Color(0xFF1E1B4B), Color(0xFF4C1D95)),
        textColor = Color(0xFFF8FAFC),
        mutedColor = Color(0xFFF8FAFC).copy(alpha = 0.72f),
        accentColor = Color(0xFFFACC15),
        onAccentColor = Color(0xFF1E1B4B),
        fontFamily = FontFamily.Serif,
    ),
    SurpriseTheme(
        slug = "fruehling",
        name = "Frühling 🌸",
        gradient = listOf(Color(0xFFFDF2F8), Color(0xFFFCE7F3), Color(0xFFDCFCE7)),
        textColor = Color(0xFF500724),
        mutedColor = Color(0xFF500724).copy(alpha = 0.68f),
        accentColor = Color(0xFFDB2777),
        onAccentColor = Color.White,
        fontFamily = FontFamily.Cursive,
    ),
    SurpriseTheme(
        slug = "ozean",
        name = "Ozean 🌊",
        gradient = listOf(Color(0xFFECFEFF), Color(0xFFCFFAFE), Color(0xFFBFDBFE)),
        textColor = Color(0xFF082F49),
        mutedColor = Color(0xFF082F49).copy(alpha = 0.68f),
        accentColor = Color(0xFF0284C7),
        onAccentColor = Color.White,
        fontFamily = FontFamily.SansSerif,
    ),
    SurpriseTheme(
        slug = "sonnenuntergang",
        name = "Sonnenuntergang 🌇",
        gradient = listOf(Color(0xFFFFF7ED), Color(0xFFFED7AA), Color(0xFFF9A8D4), Color(0xFFC4B5FD)),
        textColor = Color(0xFF4A044E),
        mutedColor = Color(0xFF4A044E).copy(alpha = 0.70f),
        accentColor = Color(0xFFEA580C),
        onAccentColor = Color.White,
        fontFamily = FontFamily.Serif,
    ),
    SurpriseTheme(
        slug = "elegant",
        name = "Elegant ✨",
        gradient = listOf(Color(0xFF18181B), Color(0xFF27272A), Color(0xFF3F3F46)),
        textColor = Color(0xFFFAFAF9),
        mutedColor = Color(0xFFFAFAF9).copy(alpha = 0.70f),
        accentColor = Color(0xFFD4AF37),
        onAccentColor = Color(0xFF18181B),
        fontFamily = FontFamily.Serif,
    ),
)

/** Preset accent colors for the editor palette (hex, #RRGGBB). */
val AccentPalette: List<String> = listOf(
    "#E11D48", "#DB2777", "#9333EA", "#4F46E5",
    "#0284C7", "#0891B2", "#059669", "#16A34A",
    "#CA8A04", "#EA580C", "#DC2626", "#171717",
)

/** Parses "#RRGGBB" (with or without #); null for anything invalid. */
fun parseHexColor(hex: String?): Color? {
    val cleaned = hex?.trim()?.removePrefix("#") ?: return null
    if (cleaned.length != 6) return null
    val value = cleaned.toLongOrNull(16) ?: return null
    return Color(0xFF000000 or value)
}

fun Color.toHex(): String {
    val r = (red * 255).toInt().coerceIn(0, 255)
    val g = (green * 255).toInt().coerceIn(0, 255)
    val b = (blue * 255).toInt().coerceIn(0, 255)
    return "#%02X%02X%02X".format(r, g, b)
}

/** Black or white, whichever stays readable on this color. */
fun Color.readableOnColor(): Color {
    val luminance = 0.299f * red + 0.587f * green + 0.114f * blue
    return if (luminance > 0.6f) Color(0xFF171717) else Color.White
}

fun themeBySlug(slug: String): SurpriseTheme =
    SurpriseThemes.firstOrNull { it.slug == slug } ?: SurpriseThemes.first()

data class Surprise(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val themeSlug: String = "warm",
    /** Optional own accent color (#RRGGBB) overriding the theme accent. */
    val customAccentColor: String? = null,
    val status: SurpriseStatus = SurpriseStatus.DRAFT,
    /** Remix lineage: id of the surprise this one was duplicated from. */
    val sourceSurpriseId: String? = null,
    val cards: List<StoryCard> = emptyList(),
) {
    /** Theme with the custom accent applied, so preview/export just use it. */
    val theme: SurpriseTheme
        get() {
            val base = themeBySlug(themeSlug)
            val accent = parseHexColor(customAccentColor) ?: return base
            return base.copy(accentColor = accent, onAccentColor = accent.readableOnColor())
        }
}

/**
 * Remix: a real copy with fresh ids, back in draft state, keeping the
 * lineage pointer — exactly what the DB model (new share_token, status
 * draft, source_surprise_id) will store once sync lands.
 */
fun Surprise.duplicated(): Surprise = copy(
    id = UUID.randomUUID().toString(),
    title = "$title (Kopie)",
    status = SurpriseStatus.DRAFT,
    sourceSurpriseId = id,
    cards = cards.map { it.copy(id = UUID.randomUUID().toString()) },
)

/**
 * Restore-merge: imported surprises are added on top of the existing
 * ones. Id collisions (restoring the same backup twice) get fresh ids
 * for the surprise and its cards, so nothing is silently overwritten.
 */
fun mergeSurprises(
    existing: List<Surprise>,
    imported: List<Surprise>,
): List<Surprise> {
    val knownIds = existing.map { it.id }.toMutableSet()
    val merged = existing.toMutableList()
    for (surprise in imported) {
        val toAdd = if (surprise.id in knownIds) {
            surprise.copy(
                id = UUID.randomUUID().toString(),
                cards = surprise.cards.map { it.copy(id = UUID.randomUUID().toString()) },
            )
        } else {
            surprise
        }
        knownIds += toAdd.id
        merged += toAdd
    }
    return merged
}

/** Returns a copy with the card at [from] moved to [to], clamped to bounds. */
fun List<StoryCard>.moved(from: Int, to: Int): List<StoryCard> {
    if (from !in indices) return this
    val target = to.coerceIn(0, lastIndex)
    if (target == from) return this
    val result = toMutableList()
    result.add(target, result.removeAt(from))
    return result
}

fun newCard(type: CardType): StoryCard = when (type) {
    CardType.COVER -> StoryCard(type, headline = "Hey, du.", bodyText = "Ich hab da was für dich …")
    CardType.TEXT -> StoryCard(type, headline = "Überschrift", bodyText = "Dein Text …")
    CardType.IMAGE -> StoryCard(type)
    CardType.TEXT_IMAGE -> StoryCard(type, headline = "Und dann das hier", bodyText = "…")
    CardType.VOICE -> StoryCard(
        type,
        headline = "Eine Nachricht für dich 🎙️",
        bodyText = "Drück auf Play und hör zu …",
    )
    CardType.FINALE -> StoryCard(type, headline = "Danke, dass es dich gibt. ❤️")
}

fun newSurprise(): Surprise = Surprise(
    title = "Neue Überraschung",
    cards = listOf(newCard(CardType.COVER), newCard(CardType.TEXT), newCard(CardType.FINALE)),
)

/** Same dummy content as the web viewer's /s/demo, so both sides match. */
fun demoSurprises(): List<Surprise> = listOf(
    Surprise(
        title = "Für dich",
        themeSlug = "warm",
        status = SurpriseStatus.PUBLISHED,
        cards = listOf(
            StoryCard(
                type = CardType.COVER,
                headline = "Hey, du.",
                bodyText = "Ich hab da was für dich vorbereitet.",
            ),
            StoryCard(
                type = CardType.TEXT,
                headline = "Erinnerst du dich?",
                bodyText = "An diesen einen Abend, an dem wir viel zu lange wach waren " +
                    "und trotzdem nicht schlafen wollten? Genau der.",
            ),
            StoryCard(type = CardType.IMAGE),
            StoryCard(
                type = CardType.TEXT_IMAGE,
                headline = "Und dann das hier",
                bodyText = "Seitdem weiß ich: Mit dir wird selbst ein Dienstag zum Lieblingstag.",
            ),
            StoryCard(
                type = CardType.FINALE,
                headline = "Danke, dass es dich gibt. ❤️",
                bodyText = "Das war's schon. Mehr wollte ich gar nicht sagen.",
            ),
        ),
    ),
    Surprise(
        title = "Geburtstag (Entwurf)",
        themeSlug = "playful",
        status = SurpriseStatus.DRAFT,
        cards = listOf(
            StoryCard(type = CardType.COVER, headline = "Alles Gute! 🎂"),
            StoryCard(type = CardType.FINALE, headline = "Auf dich! 🥂"),
        ),
    ),
)
