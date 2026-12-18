package com.github.shaeusler15.surprisly

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Creation assistant: a few multiple-choice questions instead of building
 * every card by hand. The answers are turned into a ready-made surprise
 * with fitting texts that the user only has to tweak in the editor.
 * Always optional — starting empty stays available on the dashboard.
 */

enum class WizardOccasion(val label: String, val emoji: String) {
    BIRTHDAY("Geburtstag", "🎂"),
    ANNIVERSARY("Jahrestag", "❤️"),
    THANKS("Danke sagen", "🙏"),
    JUST_BECAUSE("Einfach so", "💌"),
    CHEER_UP("Aufmunterung", "🌈"),
    CHRISTMAS("Weihnachten", "🎄"),
}

enum class WizardRelation(val label: String, val emoji: String) {
    PARTNER("Partner/in", "💑"),
    FRIEND("Freund/in", "🧑‍🤝‍🧑"),
    FAMILY("Familie", "🏠"),
    COLLEAGUE("Kolleg/in", "💼"),
}

enum class WizardTone(val label: String, val emoji: String, val description: String) {
    WARM("Herzlich", "🤗", "Warm und persönlich"),
    FUNNY("Lustig", "😄", "Mit einem Augenzwinkern"),
    POETIC("Poetisch", "🌙", "Ein bisschen verträumt"),
    SHORT("Kurz & klar", "✂️", "Wenige, ehrliche Worte"),
}

enum class WizardLength(val label: String, val emoji: String, val cardCount: Int) {
    SHORT("Kurz", "⚡", 4),
    MEDIUM("Mittel", "📖", 6),
    LONG("Ausführlich", "📚", 8),
}

data class WizardAnswers(
    val occasion: WizardOccasion = WizardOccasion.JUST_BECAUSE,
    val relation: WizardRelation = WizardRelation.FRIEND,
    val recipientName: String = "",
    val tone: WizardTone = WizardTone.WARM,
    val length: WizardLength = WizardLength.MEDIUM,
    val withPhotos: Boolean = true,
    val themeSlug: String = "warm",
)

/** Theme that fits the answers, used as the pre-selected suggestion. */
fun suggestedThemeSlug(answers: WizardAnswers): String = when {
    answers.tone == WizardTone.FUNNY -> "playful"
    answers.tone == WizardTone.SHORT -> "minimal"
    answers.tone == WizardTone.POETIC -> "nacht"
    answers.occasion == WizardOccasion.BIRTHDAY -> "playful"
    answers.occasion == WizardOccasion.ANNIVERSARY -> "sonnenuntergang"
    answers.occasion == WizardOccasion.CHEER_UP -> "fruehling"
    answers.occasion == WizardOccasion.CHRISTMAS -> "elegant"
    else -> "warm"
}

private data class CardText(val headline: String, val body: String = "")

private fun occasionTexts(answers: WizardAnswers): Triple<CardText, List<CardText>, CardText> {
    val name = answers.recipientName.trim()
    val hey = if (name.isEmpty()) "Hey, du." else "Hey, $name."
    val funny = answers.tone == WizardTone.FUNNY
    val poetic = answers.tone == WizardTone.POETIC
    val short = answers.tone == WizardTone.SHORT

    return when (answers.occasion) {
        WizardOccasion.BIRTHDAY -> Triple(
            CardText(
                if (name.isEmpty()) "Alles Gute! 🎂" else "Alles Gute, $name! 🎂",
                when {
                    funny -> "Keine Sorge, die Kerzen zählen wir heute nicht. Tipp dich durch!"
                    poetic -> "Ein neues Lebensjahr beginnt – und ich wollte der Erste sein, der dir gratuliert."
                    short -> "Ich hab da was für dich."
                    else -> "Heute ist dein Tag – und ich hab da was für dich vorbereitet."
                },
            ),
            listOf(
                CardText(
                    "Ein Jahr mehr du",
                    when {
                        funny -> "Offiziell ein Jahr weiser. Inoffiziell immer noch derselbe Chaot wie eh und je – zum Glück!"
                        poetic -> "Die Zeit vergeht, aber manche Menschen werden mit jedem Jahr nur wertvoller. Du gehörst dazu."
                        short -> "Schön, dass es dich gibt. Wirklich."
                        else -> "Wieder ein Jahr, in dem du die Welt ein bisschen besser gemacht hast – einfach, indem du da warst."
                    },
                ),
                CardText(
                    "Erinnerst du dich?",
                    "An all die Momente in diesem Jahr, in denen wir viel zu laut gelacht haben? Genau die wünsche ich uns noch viel öfter.",
                ),
                CardText(
                    "Mein Wunsch für dich",
                    when {
                        funny -> "Kuchen ohne Kalorien, Montage ohne Wecker und ein Jahr, das sich anfühlt wie Wochenende."
                        poetic -> "Möge dein neues Jahr leuchten wie ein Sommerabend – warm, golden und viel zu schön, um zu enden."
                        else -> "Gesundheit, Zeit für die schönen Dinge und Menschen, die dich so feiern, wie du es verdienst."
                    },
                ),
                CardText(
                    "Und noch was",
                    "Danke, dass man sich auf dich verlassen kann – und dass mit dir selbst ein Dienstag zum Lieblingstag wird.",
                ),
            ),
            CardText(
                "Auf dich! 🥂",
                when {
                    funny -> "Jetzt aber: Kuchen essen, tanzen, glücklich sein. Befehl von oben."
                    short -> "Hab einen wunderbaren Tag."
                    else -> "Feier schön – du hast es dir verdient. Alles Gute zum Geburtstag!"
                },
            ),
        )

        WizardOccasion.ANNIVERSARY -> Triple(
            CardText(
                hey,
                when {
                    poetic -> "Manche Geschichten schreibt das Leben. Unsere ist meine liebste."
                    funny -> "Rate mal, wer schon wieder ein Jahr mit dir ausgehalten hat? Ich. Und ich würde es wieder tun."
                    short -> "Ein Jahr mehr mit dir. Das wollte ich dir zeigen."
                    else -> "Weißt du eigentlich, wie lange wir das schon machen? Zeit für einen kleinen Rückblick."
                },
            ),
            listOf(
                CardText(
                    "Wie alles begann",
                    "Erinnerst du dich an den Anfang? An dieses Kribbeln, die langen Gespräche und das Gefühl, dass da etwas Besonderes entsteht?",
                ),
                CardText(
                    "Und dann wir",
                    when {
                        poetic -> "Aus Tagen wurden Jahre, aus Momenten Erinnerungen – und aus dir wurde mein Zuhause."
                        funny -> "Wir haben Höhen, Tiefen und meine Kochkünste überlebt. Wenn das keine Liebe ist!"
                        else -> "Wir haben so viel zusammen erlebt – und das Beste daran: Es fühlt sich immer noch nach Anfang an."
                    },
                ),
                CardText(
                    "Was ich an dir liebe",
                    "Dein Lachen. Deine Art, Dinge zu sehen. Und dass du mich nimmst, wie ich bin – an guten wie an chaotischen Tagen.",
                ),
                CardText(
                    "Für alles, was kommt",
                    "Ich weiß nicht, was die nächsten Jahre bringen. Aber ich weiß, mit wem ich sie erleben will.",
                ),
            ),
            CardText(
                "Auf uns. ❤️",
                when {
                    short -> "Danke für jedes einzelne Jahr."
                    poetic -> "Und wenn ich noch einmal wählen dürfte – ich würde dich wieder finden."
                    else -> "Danke für jedes Jahr, jeden Tag und jeden Moment mit dir."
                },
            ),
        )

        WizardOccasion.THANKS -> Triple(
            CardText(
                hey,
                when {
                    funny -> "Das hier ist kein Werbeprospekt. Das ist ein offizielles, staatlich geprüftes Dankeschön."
                    short -> "Ich muss dir was sagen: Danke."
                    else -> "Manchmal sagt man es viel zu selten. Deshalb jetzt einmal richtig:"
                },
            ),
            listOf(
                CardText(
                    "Danke.",
                    "Für deine Zeit, deine Geduld und dafür, dass du da warst, als es darauf ankam.",
                ),
                CardText(
                    "Das war nicht selbstverständlich",
                    when {
                        poetic -> "Manche Menschen tragen Licht in dunkle Tage, ohne es selbst zu merken. Du bist so ein Mensch."
                        funny -> "Andere hätten sich mit einer Ausrede davongeschlichen. Du nicht. Respekt!"
                        else -> "Du hättest auch einfach nichts tun können. Hast du aber nicht – und das vergesse ich dir nicht."
                    },
                ),
                CardText(
                    "Was das für mich bedeutet",
                    "Mehr, als ich in einer Nachricht unterbringen könnte. Aber ein Anfang ist das hier schon mal.",
                ),
                CardText(
                    "Und jetzt du",
                    "Wenn du mal was brauchst: Ich bin da. Ohne Wenn und Aber – versprochen.",
                ),
            ),
            CardText(
                "Von Herzen: Danke. 🙏",
                if (short) "Einfach so. Weil es stimmt." else "Schön, dass es dich gibt.",
            ),
        )

        WizardOccasion.JUST_BECAUSE -> Triple(
            CardText(
                hey,
                when {
                    funny -> "Kein Anlass, kein Grund, keine Pointe. Nur ich, der an dich gedacht hat. Verrückt, oder?"
                    poetic -> "Manchmal braucht es keinen Anlass. Manchmal reicht ein Gedanke an dich."
                    short -> "Einfach so. Für dich."
                    else -> "Kein Geburtstag, kein Feiertag – ich wollte dir einfach mal was zeigen."
                },
            ),
            listOf(
                CardText(
                    "Weißt du was?",
                    "Du machst Tage besser, ohne es zu merken. Allein dadurch, dass du da bist.",
                ),
                CardText(
                    "Erinnerst du dich?",
                    "An diesen einen Moment, in dem wir beide lachen mussten und gar nicht mehr aufhören konnten? Den trage ich immer noch mit mir herum.",
                ),
                CardText(
                    "Kleine Sache, große Wirkung",
                    when {
                        funny -> "Studien belegen: 100 % der Menschen, die diese Karte lesen, sind großartig. Zufall? Wohl kaum."
                        poetic -> "Wie ein Sonnenstrahl im Alltag – so fühlt es sich an, dich zu kennen."
                        else -> "Es sind die kleinen Dinge: ein ehrliches Gespräch, ein gemeinsames Lachen, einfach da sein."
                    },
                ),
                CardText(
                    "Nur damit du's weißt",
                    "Ich bin froh, dass es dich gibt. Das sage ich viel zu selten – deshalb steht es jetzt hier.",
                ),
            ),
            CardText(
                "Danke, dass es dich gibt. ❤️",
                "Das war's schon. Mehr wollte ich gar nicht sagen.",
            ),
        )

        WizardOccasion.CHEER_UP -> Triple(
            CardText(
                hey,
                when {
                    funny -> "Achtung, Notfall-Lieferung: eine Portion gute Laune, direkt ins Herz. Bitte hier öffnen."
                    poetic -> "Auch die längste Nacht endet mit einem Morgen. Bis dahin bin ich bei dir."
                    short -> "Ich denk an dich. Das hier ist für dich."
                    else -> "Ich weiß, gerade ist es nicht leicht. Deshalb hab ich dir was mitgebracht."
                },
            ),
            listOf(
                CardText(
                    "Erstmal: Atmen",
                    "Du musst gerade gar nichts leisten. Kein Funktionieren, kein Starksein. Einfach nur da sein reicht.",
                ),
                CardText(
                    "Du schaffst das",
                    when {
                        funny -> "Du hast schon Schlimmeres überlebt – zum Beispiel meine Witze. Also: Das hier schaffst du auch."
                        poetic -> "Wie ein Baum im Winter: Von außen still, aber innen bereitet sich schon der Frühling vor."
                        else -> "Du hast schon so viel gemeistert. Auch diese Phase geht vorbei – und du gehst gestärkt daraus hervor."
                    },
                ),
                CardText(
                    "Du bist nicht allein",
                    "Wenn du reden willst: Ich höre zu. Wenn du Ablenkung brauchst: Ich bin dabei. Wenn du Ruhe brauchst: Auch okay.",
                ),
                CardText(
                    "Ein kleiner Lichtblick",
                    "Irgendwo wartet schon der nächste gute Tag auf dich. Und bis dahin: Kopf hoch, Herz offen.",
                ),
            ),
            CardText(
                "Ich bin für dich da. 🌈",
                if (short) "Meld dich, wann immer du magst." else "Heute, morgen und an allen Tagen dazwischen.",
            ),
        )

        WizardOccasion.CHRISTMAS -> Triple(
            CardText(
                if (name.isEmpty()) "Frohe Weihnachten! 🎄" else "Frohe Weihnachten, $name! 🎄",
                when {
                    funny -> "Der Weihnachtsmann war beschäftigt, also übernehme ich das hier persönlich."
                    poetic -> "Wenn draußen die Lichter leuchten, denke ich an die Menschen, die mein Jahr hell gemacht haben."
                    short -> "Ein kleiner Gruß zur Weihnachtszeit."
                    else -> "Zwischen Plätzchen und Lichterglanz wollte ich dir was zeigen."
                },
            ),
            listOf(
                CardText(
                    "Zeit, Danke zu sagen",
                    "Für ein Jahr voller Momente, Gespräche und gemeinsamer Erinnerungen – danke, dass du Teil davon warst.",
                ),
                CardText(
                    "Was ich dir wünsche",
                    when {
                        funny -> "Plätzchen ohne Hüftgold, Geschenke ohne Umtauschstress und Verwandte in homöopathischen Dosen."
                        poetic -> "Ruhe im Herzen, Wärme im Haus und Menschen um dich, die dich lieben."
                        else -> "Gesundheit, Ruhe und Zeit mit den Menschen, die dir wichtig sind."
                    },
                ),
                CardText(
                    "Und fürs neue Jahr",
                    "Möge es dir bringen, was du dir wünschst – und ein paar schöne Überraschungen obendrauf.",
                ),
                CardText(
                    "Schön, dass es dich gibt",
                    "Nicht nur an Weihnachten. Aber heute sage ich es mal ganz offiziell.",
                ),
            ),
            CardText(
                "Frohe Weihnachten! ✨",
                if (short) "Genieß die Feiertage." else "Hab wunderbare Feiertage und einen guten Start ins neue Jahr.",
            ),
        )
    }
}

/** Turns the wizard answers into a ready-to-tweak surprise. */
fun generateSurprise(answers: WizardAnswers): Surprise {
    val (cover, middles, finale) = occasionTexts(answers)
    val name = answers.recipientName.trim()

    val title = when {
        name.isNotEmpty() -> "${answers.occasion.label} für $name"
        answers.occasion == WizardOccasion.JUST_BECAUSE -> "Für dich"
        else -> answers.occasion.label
    }

    // Middle cards: texts, with photo placeholders woven in if wanted.
    val middleCount = answers.length.cardCount - 2
    val photoSlots = if (answers.withPhotos) {
        when (answers.length) {
            WizardLength.SHORT -> setOf(1)
            WizardLength.MEDIUM -> setOf(1, 3)
            WizardLength.LONG -> setOf(1, 3, 5)
        }
    } else {
        emptySet()
    }

    val cards = mutableListOf<StoryCard>()
    cards += StoryCard(CardType.COVER, headline = cover.headline, bodyText = cover.body)
    var textIndex = 0
    for (slot in 0 until middleCount) {
        if (slot in photoSlots) {
            cards += StoryCard(
                CardType.TEXT_IMAGE,
                headline = "Ein Lieblingsmoment 📸",
                bodyText = "Hier passt ein Foto von euch hin – im Editor einfach auf „Bild auswählen“ tippen.",
            )
        } else {
            val text = middles[textIndex % middles.size]
            textIndex++
            cards += StoryCard(CardType.TEXT, headline = text.headline, bodyText = text.body)
        }
    }
    cards += StoryCard(CardType.FINALE, headline = finale.headline, bodyText = finale.body)

    return Surprise(title = title, themeSlug = answers.themeSlug, cards = cards)
}

// ---------------------------------------------------------------------------
// Wizard UI
// ---------------------------------------------------------------------------

private const val WIZARD_STEPS = 6

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WizardScreen(
    onCancel: () -> Unit,
    onCreate: (Surprise) -> Unit,
) {
    var step by remember { mutableIntStateOf(0) }
    var answers by remember { mutableStateOf(WizardAnswers()) }

    fun next(updated: WizardAnswers) {
        answers = updated
        if (step < WIZARD_STEPS - 1) step++
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("✨ Assistent", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    TextButton(onClick = { if (step > 0) step-- else onCancel() }) {
                        Text(if (step > 0) "‹ Zurück" else "Abbrechen")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                ),
            )
        },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
        ) {
            // Progress segments, like in the story viewer.
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                repeat(WIZARD_STEPS) { index ->
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(5.dp)
                            .clip(RoundedCornerShape(50))
                            .background(
                                if (index <= step) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.primary.copy(alpha = 0.18f)
                                },
                            ),
                    )
                }
            }
            Spacer(Modifier.height(20.dp))

            when (step) {
                0 -> {
                    WizardQuestion("Was ist der Anlass?", "Der Assistent stellt dir daraus die Karten zusammen.")
                    WizardOccasion.entries.forEach { occasion ->
                        WizardOption(
                            emoji = occasion.emoji,
                            label = occasion.label,
                            selected = answers.occasion == occasion,
                        ) {
                            val updated = answers.copy(occasion = occasion)
                            next(updated.copy(themeSlug = suggestedThemeSlug(updated)))
                        }
                    }
                }

                1 -> {
                    WizardQuestion("Für wen ist die Überraschung?", "Der Name ist optional – er taucht in den Texten auf.")
                    WizardRelation.entries.forEach { relation ->
                        WizardOption(
                            emoji = relation.emoji,
                            label = relation.label,
                            selected = answers.relation == relation,
                        ) { answers = answers.copy(relation = relation) }
                    }
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(
                        value = answers.recipientName,
                        onValueChange = { answers = answers.copy(recipientName = it) },
                        label = { Text("Name (optional)") },
                        placeholder = { Text("z. B. Anna") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Spacer(Modifier.height(16.dp))
                    Button(onClick = { next(answers) }, modifier = Modifier.fillMaxWidth()) {
                        Text("Weiter")
                    }
                }

                2 -> {
                    WizardQuestion("Welcher Ton passt?", "So klingen die vorgeschlagenen Texte.")
                    WizardTone.entries.forEach { tone ->
                        WizardOption(
                            emoji = tone.emoji,
                            label = tone.label,
                            description = tone.description,
                            selected = answers.tone == tone,
                        ) {
                            val updated = answers.copy(tone = tone)
                            next(updated.copy(themeSlug = suggestedThemeSlug(updated)))
                        }
                    }
                }

                3 -> {
                    WizardQuestion("Wie lang soll sie werden?", "Cover und Finale sind immer dabei.")
                    WizardLength.entries.forEach { length ->
                        WizardOption(
                            emoji = length.emoji,
                            label = length.label,
                            description = "${length.cardCount} Karten",
                            selected = answers.length == length,
                        ) { next(answers.copy(length = length)) }
                    }
                }

                4 -> {
                    WizardQuestion("Fotos einbauen?", "Der Assistent lässt dann Platzhalter-Karten für deine Bilder frei.")
                    WizardOption(
                        emoji = "📸",
                        label = "Ja, mit Fotos",
                        description = "Platzhalter zum Befüllen im Editor",
                        selected = answers.withPhotos,
                    ) { next(answers.copy(withPhotos = true)) }
                    WizardOption(
                        emoji = "💬",
                        label = "Nein, nur Text",
                        description = "Reine Text-Karten",
                        selected = !answers.withPhotos,
                    ) { next(answers.copy(withPhotos = false)) }
                }

                else -> {
                    WizardQuestion("Welches Theme?", "Vorausgewählt ist, was zu deinen Antworten passt. Ändern geht jederzeit im Editor.")
                    SurpriseThemes.forEach { theme ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 10.dp)
                                .clickable { answers = answers.copy(themeSlug = theme.slug) }
                                .then(
                                    if (answers.themeSlug == theme.slug) {
                                        Modifier.border(
                                            2.dp,
                                            MaterialTheme.colorScheme.primary,
                                            RoundedCornerShape(16.dp),
                                        )
                                    } else {
                                        Modifier
                                    },
                                ),
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(48.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(Brush.verticalGradient(theme.gradient)),
                                    contentAlignment = Alignment.Center,
                                ) { Text("🎁", fontSize = 20.sp) }
                                Spacer(Modifier.size(12.dp))
                                Column {
                                    Text(theme.name, fontWeight = FontWeight.SemiBold)
                                    if (theme.slug == suggestedThemeSlug(answers)) {
                                        Text(
                                            "Empfehlung des Assistenten",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.primary,
                                        )
                                    }
                                }
                            }
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    val preview = generateSurprise(answers)
                    val photoNote = if (answers.withPhotos) {
                        "mit Foto-Platzhaltern"
                    } else {
                        "nur Text"
                    }
                    Text(
                        "Das entsteht: „${preview.title}“ mit ${preview.cards.size} Karten " +
                            "(${answers.occasion.label}, ${answers.tone.label.lowercase()}, " +
                            "$photoNote). Alle Texte kannst du danach im Editor anpassen.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(Modifier.height(16.dp))
                    Button(
                        onClick = { onCreate(generateSurprise(answers)) },
                        modifier = Modifier.fillMaxWidth(),
                    ) { Text("🎁 Überraschung erstellen") }
                    Spacer(Modifier.height(8.dp))
                    OutlinedButton(onClick = onCancel, modifier = Modifier.fillMaxWidth()) {
                        Text("Abbrechen")
                    }
                }
            }
        }
    }
}

@Composable
private fun WizardQuestion(title: String, subtitle: String) {
    Text(title, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
    Spacer(Modifier.height(4.dp))
    Text(
        subtitle,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
    Spacer(Modifier.height(16.dp))
}

@Composable
private fun WizardOption(
    emoji: String,
    label: String,
    description: String? = null,
    selected: Boolean,
    onClick: () -> Unit,
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 10.dp)
            .clickable(onClick = onClick)
            .then(
                if (selected) {
                    Modifier.border(2.dp, MaterialTheme.colorScheme.primary, RoundedCornerShape(16.dp))
                } else {
                    Modifier
                },
            ),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(emoji, fontSize = 24.sp)
            Spacer(Modifier.size(14.dp))
            Column {
                Text(label, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                if (description != null) {
                    Text(
                        description,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}
