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
    /** Local URI or remote URL; null until image upload lands (Sprint 2b). */
    val imageUri: String? = null,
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

/** The three MVP themes — same values as src/lib/themes.ts and the DB seed. */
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
)

fun themeBySlug(slug: String): SurpriseTheme =
    SurpriseThemes.firstOrNull { it.slug == slug } ?: SurpriseThemes.first()

data class Surprise(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val themeSlug: String = "warm",
    val status: SurpriseStatus = SurpriseStatus.DRAFT,
    /** Remix lineage: id of the surprise this one was duplicated from. */
    val sourceSurpriseId: String? = null,
    val cards: List<StoryCard> = emptyList(),
) {
    val theme: SurpriseTheme get() = themeBySlug(themeSlug)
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
