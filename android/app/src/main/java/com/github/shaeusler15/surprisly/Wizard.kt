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
import androidx.compose.material3.Surface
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
import kotlinx.coroutines.launch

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
    WEDDING("Hochzeit", "💍"),
    BABY("Baby", "👶"),
    FAREWELL("Abschied", "👋"),
    APOLOGY("Entschuldigung", "🕊️"),
    GET_WELL("Gute Besserung", "🍀"),
    VALENTINE("Valentinstag", "💘"),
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
    /** Optional personal memory, becomes its own card when filled in. */
    val memory: String = "",
    /** Text variant; reshuffling picks another combination of texts. */
    val variant: Int = 0,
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
    answers.occasion == WizardOccasion.WEDDING -> "elegant"
    answers.occasion == WizardOccasion.BABY -> "fruehling"
    answers.occasion == WizardOccasion.FAREWELL -> "sonnenuntergang"
    answers.occasion == WizardOccasion.GET_WELL -> "fruehling"
    answers.occasion == WizardOccasion.VALENTINE -> "warm"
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

        WizardOccasion.CHRISTMAS -> {
            val year = java.time.Year.now().value
            when {
                funny -> Triple(
                    CardText(
                        if (name.isEmpty()) "Achtung! ⚠️" else "Achtung, $name! ⚠️",
                        "Dies ist eine offizielle Weihnachts-Überraschung. Weiterwischen auf eigene Gefahr.",
                    ),
                    listOf(
                        CardText(
                            "Bilanz $year",
                            "Kekse: viele. Vorsätze: gebrochen. Du als Mensch: weiterhin top.",
                        ),
                        CardText(
                            "Offizielle Auszeichnung 🏆",
                            "Hiermit verleihe ich dir den Titel „Beste Begleitung $year“. Keine Widerrede.",
                        ),
                        CardText(
                            "Dein Preis",
                            "Ein Wunsch, den du ${year + 1} bei mir einlösen darfst. Kleingedrucktes gibt es nicht.",
                        ),
                        CardText(
                            "Was ich dir wünsche",
                            "Plätzchen ohne Hüftgold, Geschenke ohne Umtauschstress und Verwandte in homöopathischen Dosen.",
                        ),
                    ),
                    CardText(
                        "Frohe Weihnachten! 🎅",
                        "Und falls du dich fragst: Ja, die Karte habe ich extra für dich gemacht.",
                    ),
                )

                short -> Triple(
                    CardText(
                        if (name.isEmpty()) "Frohe Weihnachten." else "$name, frohe Weihnachten.",
                        "Mehr als diese paar Karten braucht es nicht.",
                    ),
                    listOf(
                        CardText(
                            "Dieses Jahr war viel los.",
                            "Gut, dass du dabei warst.",
                        ),
                        CardText(
                            "Danke.",
                            "Für alles, was selbstverständlich wirkte und es nicht war.",
                        ),
                        CardText(
                            "Ich wünsche dir Ruhe.",
                            "Und Menschen um dich, die dir guttun.",
                        ),
                        CardText(
                            "Schön, dass es dich gibt.",
                            "Nicht nur an Weihnachten. Aber heute sage ich es mal ganz offiziell.",
                        ),
                    ),
                    CardText(
                        "Bis bald.",
                        "Genieß die Feiertage und komm gut ins neue Jahr.",
                    ),
                )

                poetic -> Triple(
                    CardText(
                        if (name.isEmpty()) "Frohe Weihnachten! 🎄" else "Frohe Weihnachten, $name! 🎄",
                        "Wenn draußen die Lichter leuchten, denke ich an die Menschen, die mein Jahr hell gemacht haben.",
                    ),
                    listOf(
                        CardText(
                            "Zeit, Danke zu sagen",
                            "Für ein Jahr voller Momente, Gespräche und gemeinsamer Erinnerungen – danke, dass du Teil davon warst.",
                        ),
                        CardText(
                            "Was ich dir wünsche",
                            "Ruhe im Herzen, Wärme im Haus und Menschen um dich, die dich lieben.",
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
                        "Hab wunderbare Feiertage und einen guten Start ins neue Jahr.",
                    ),
                )

                else -> Triple(
                    CardText(
                        if (name.isEmpty()) "Frohe Weihnachten! 🎄" else "Frohe Weihnachten, $name! 🎄",
                        "Diese Karte kommt nicht von der Stange – sie ist nur für dich.",
                    ),
                    listOf(
                        CardText(
                            "Ein Jahr, viele Momente",
                            "Manche waren laut, manche leise. Die besten hatten eins gemeinsam: dich.",
                        ),
                        CardText(
                            "Dafür danke ich dir",
                            "Für deine Zeit, dein Zuhören und dafür, dass man sich auf dich verlassen kann.",
                        ),
                        CardText(
                            "Mein Wunsch für dich",
                            "Ruhige Feiertage, gutes Essen und mindestens einen Moment, in dem du gar nichts musst.",
                        ),
                        CardText(
                            "Zeit, Danke zu sagen",
                            "Für ein Jahr voller Momente, Gespräche und gemeinsamer Erinnerungen – danke, dass du Teil davon warst.",
                        ),
                    ),
                    CardText(
                        "Auf ein gutes neues Jahr! ✨",
                        "Ich freue mich auf alles, was wir ${year + 1} zusammen erleben.",
                    ),
                )
            }
        }

        WizardOccasion.WEDDING -> Triple(
            CardText(
                if (name.isEmpty()) "Ihr habt Ja gesagt! 💍" else "Alles Liebe, $name! 💍",
                when {
                    funny -> "Offiziell vom Markt. Inoffiziell: Beste Entscheidung ever – und ich durfte dabei sein!"
                    poetic -> "Zwei Wege, ein Ziel. Heute beginnt euer schönstes Kapitel."
                    short -> "Herzlichen Glückwunsch zur Hochzeit."
                    else -> "Was für ein Tag! Ich wollte euch noch einmal richtig gratulieren."
                },
            ),
            listOf(
                CardText(
                    "Man sieht es euch an",
                    "Dieses Strahlen, wenn ihr euch anschaut – das kann man nicht spielen. Das ist echt.",
                ),
                CardText(
                    "Mein Wunsch für euch",
                    when {
                        funny -> "Einen Kühlschrank, der nie leer ist, Streit nur über Kleinigkeiten und Versöhnung immer vor dem Schlafengehen."
                        poetic -> "Möge eure Liebe wachsen wie ein Baum: mit tiefen Wurzeln und einem Dach aus gemeinsamen Erinnerungen."
                        else -> "Gesundheit, Geduld füreinander und ganz viele Momente, in denen ihr denkt: Genau richtig so."
                    },
                ),
                CardText(
                    "Für die stürmischen Tage",
                    "Es wird Tage geben, die schwer sind. Erinnert euch dann an heute – und daran, warum ihr euch füreinander entschieden habt.",
                ),
                CardText(
                    "Und jetzt: feiern!",
                    "Dieser Tag gehört euch. Tanzt, lacht, esst zu viel Kuchen – ihr habt es euch verdient.",
                ),
            ),
            CardText(
                "Auf eure Liebe! 🥂",
                if (short) "Alles Gute für euren gemeinsamen Weg." else "Herzlichen Glückwunsch – auf viele glückliche Jahre zu zweit!",
            ),
        )

        WizardOccasion.BABY -> Triple(
            CardText(
                if (name.isEmpty()) "Willkommen, kleines Wunder! 👶" else "Willkommen, $name! 👶",
                when {
                    funny -> "Achtung, neuer Chef im Haus: winzig, laut und absolut unwiderstehlich."
                    poetic -> "Ein neues Leben beginnt – und mit ihm eine Liebe, die man vorher nicht kannte."
                    short -> "Herzlichen Glückwunsch zum Baby!"
                    else -> "So klein und schon so sehr geliebt. Herzlichen Glückwunsch!"
                },
            ),
            listOf(
                CardText(
                    "Was für ein Geschenk",
                    "Zehn kleine Finger, zehn kleine Zehen – und ein ganzes Universum an Möglichkeiten.",
                ),
                CardText(
                    "Für die frischgebackenen Eltern",
                    when {
                        funny -> "Schlaf wird ab jetzt in Häppchen serviert. Aber jeder einzelne Blick entschädigt für alles."
                        else -> "Ihr werdet müde sein, überwältigt und überglücklich – manchmal alles gleichzeitig. Und ihr macht das großartig."
                    },
                ),
                CardText(
                    "Mein Wunsch für euch",
                    "Gesundheit, ruhige Nächte (so oft es geht) und unzählige erste Male, die ihr nie vergesst.",
                ),
                CardText(
                    "Kleiner Mensch, große Welt",
                    "Möge dein Leben voller Liebe, Lachen und Menschen sein, die dich feiern – so wie wir heute.",
                ),
            ),
            CardText(
                "Willkommen auf der Welt! 🎈",
                if (short) "Alles Gute für eure kleine Familie." else "Wir freuen uns so sehr, dass du da bist.",
            ),
        )

        WizardOccasion.FAREWELL -> Triple(
            CardText(
                hey,
                when {
                    funny -> "Bevor du dich aus dem Staub machst: Hier ist dein offizielles Abschieds-Paket. Tränen optional."
                    poetic -> "Jeder Abschied ist ein Anfang, den man noch nicht kennt."
                    short -> "Zum Abschied ein paar Worte."
                    else -> "Bevor du gehst, wollte ich dir noch was sagen."
                },
            ),
            listOf(
                CardText(
                    "Danke für die gemeinsame Zeit",
                    "Für die Gespräche, das Lachen und alles, was wir zusammen erlebt und geschafft haben.",
                ),
                CardText(
                    "Du wirst fehlen",
                    when {
                        funny -> "Wer soll jetzt meine schlechten Witze ertragen? Die Stelle ist offiziell unbesetzbar."
                        else -> "Es wird stiller werden ohne dich. Aber ich gönne dir jeden Schritt, der jetzt kommt."
                    },
                ),
                CardText(
                    "Für deinen neuen Weg",
                    "Ich wünsche dir Menschen, die dich so schätzen, wie wir es tun – und Aufgaben, die dich wachsen lassen.",
                ),
                CardText(
                    "Das ist kein Lebewohl",
                    "Nur ein „Bis bald“. Melde dich, komm vorbei, bleib in Kontakt – die Tür steht immer offen.",
                ),
            ),
            CardText(
                "Alles Gute! 👋",
                if (short) "Mach's gut – und bleib, wie du bist." else "Viel Erfolg und Glück auf deinem neuen Weg. Du schaffst das!",
            ),
        )

        WizardOccasion.APOLOGY -> Triple(
            CardText(
                hey,
                when {
                    funny -> "Ich habe Mist gebaut. Großer Mist. Hier kommt die offizielle Entschuldigung – ohne Ausreden."
                    short -> "Es tut mir leid. Wirklich."
                    poetic -> "Manchmal verletzen wir die Menschen, die uns am wichtigsten sind. Das wollte ich nie."
                    else -> "Mir geht etwas im Kopf herum, und ich muss es dir sagen:"
                },
            ),
            listOf(
                CardText(
                    "Es tut mir leid",
                    "Für das, was passiert ist – und dafür, wie es sich für dich angefühlt haben muss.",
                ),
                CardText(
                    "Keine Ausreden",
                    "Ich könnte erklären, warum. Aber wichtiger ist: Es war nicht okay, und ich übernehme die Verantwortung dafür.",
                ),
                CardText(
                    "Du bist mir wichtig",
                    when {
                        poetic -> "Unsere Verbindung bedeutet mir mehr als mein Stolz. Deshalb stehe ich hier – ehrlich und ohne Maske."
                        else -> "Unsere Beziehung bedeutet mir zu viel, als dass ich das einfach so stehen lassen könnte."
                    },
                ),
                CardText(
                    "Was ich mir wünsche",
                    "Dass wir darüber reden können – in deinem Tempo. Und dass ich es wieder gutmachen darf.",
                ),
            ),
            CardText(
                "Verzeih mir. 🕊️",
                if (short) "Ich meine es ernst." else "Danke, dass du dir das hier angeschaut hast. Das bedeutet mir viel.",
            ),
        )

        WizardOccasion.GET_WELL -> Triple(
            CardText(
                hey,
                when {
                    funny -> "Krankenbesuch per Karte: Ich bringe gute Laune, keine Viren. Versprochen."
                    short -> "Gute Besserung! Ich denk an dich."
                    poetic -> "Ruhe dich aus, sammle Kraft – die Welt wartet, bis du wieder da bist."
                    else -> "Ich hab gehört, dir geht es nicht gut. Deshalb kommt hier eine Portion Genesungswünsche."
                },
            ),
            listOf(
                CardText(
                    "Erstmal: Gute Besserung",
                    "Ich wünsche dir, dass es jeden Tag ein bisschen besser wird – und du bald wieder ganz die/der Alte bist.",
                ),
                CardText(
                    "Kein Stress, nur Ruhe",
                    when {
                        funny -> "Doktoranweisung von mir: Sofa, Tee, Serie. Arbeiten ist streng verboten."
                        else -> "Lass alles liegen, was warten kann. Jetzt zählt nur, dass du wieder gesund wirst."
                    },
                ),
                CardText(
                    "Wenn du was brauchst",
                    "Einkaufen, Suppe bringen, einfach nur Gesellschaft – sag Bescheid, ich bin da.",
                ),
                CardText(
                    "Wir vermissen dich",
                    "Es ist einfach nicht dasselbe ohne dich. Werd schnell wieder gesund!",
                ),
            ),
            CardText(
                "Gute Besserung! 🍀",
                if (short) "Pass auf dich auf." else "Ich drücke dir die Daumen und denke an dich.",
            ),
        )

        WizardOccasion.VALENTINE -> Triple(
            CardText(
                if (name.isEmpty()) "Für dich. 💘" else "Für dich, $name. 💘",
                when {
                    funny -> "Achtung, Kitsch-Alarm: Diese Karte enthält 100 % Gefühl und 0 % Ironie. Fast."
                    poetic -> "Manche Menschen sind wie Sterne: Man sieht sie nicht immer, aber sie sind da – und sie leuchten."
                    short -> "Nur für dich. Zum Valentinstag."
                    else -> "Heute ist Valentinstag – und ich wollte dir zeigen, was du mir bedeutest."
                },
            ),
            listOf(
                CardText(
                    "Du bist mein Lieblingsmensch",
                    "Der Erste, dem ich gute Nachrichten erzählen will. Und der, bei dem schlechte Tage halb so schlimm sind.",
                ),
                CardText(
                    "Was ich an dir liebe",
                    when {
                        poetic -> "Dein Lachen ist mein Lieblingslied, deine Nähe mein Zuhause."
                        funny -> "Alles. Sogar deine Macken. Vor allem deine Macken, wenn ich ehrlich bin."
                        else -> "Deine Art, die Welt zu sehen. Dein Humor. Und dass du mich zum Lachen bringst, selbst wenn mir nicht danach ist."
                    },
                ),
                CardText(
                    "Erinnerst du dich?",
                    "An unseren Moment, in dem alles andere egal war? Genau davon will ich noch viel mehr mit dir.",
                ),
                CardText(
                    "Nicht nur heute",
                    "Valentinstag ist einmal im Jahr. Aber dankbar für dich bin ich jeden Tag.",
                ),
            ),
            CardText(
                "Ich liebe dich. ❤️",
                if (short) "Heute und an allen anderen Tagen auch." else "Danke, dass es dich gibt – heute und jeden Tag.",
            ),
        )
    }
}

/** Turns the wizard answers into a ready-to-tweak surprise. */
fun generateSurprise(
    answers: WizardAnswers,
    aiTexts: List<AiCardText> = emptyList(),
): Surprise {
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

    // Extra texts every occasion can fall back to, so reshuffling the
    // variant really changes the combination instead of just reordering.
    val extras = listOf(
        CardText(
            "Noch eine Sache",
            "Man sagt es viel zu selten, deshalb hier schwarz auf weiß: Schön, dass es dich gibt.",
        ),
        CardText(
            "Kleine Erinnerung",
            "Denk an den Moment, in dem wir beide lachen mussten und nicht mehr aufhören konnten. Genau solche will ich noch viele mit dir.",
        ),
        CardText(
            "Von Herzen",
            "Was auch immer kommt: Ich bin froh, dass unsere Wege sich gekreuzt haben.",
        ),
    )
    // Composed texts from the offline text engine (fragment
    // combinations by occasion/tone/relation) join the pool, so
    // reshuffling produces genuinely new combinations.
    val composed = composedMiddleTexts(answers).map { CardText(it.headline, it.body) }
    val pool = aiTexts.map { CardText(it.headline, it.body) } +
        middles + composed + extras
    val offset = if (pool.isEmpty()) 0 else ((answers.variant % pool.size) + pool.size) % pool.size
    val rotated = pool.drop(offset) + pool.take(offset)

    // Distinct placeholder texts, so repeated photo cards never read
    // like copy-paste.
    val photoPlaceholders = listOf(
        CardText(
            "Ein Lieblingsmoment 📸",
            "Hier passt ein Foto von euch hin – im Editor einfach auf „Bild auswählen“ tippen.",
        ),
        CardText(
            "Und noch einer 🌅",
            "Noch ein Bild, das eine Geschichte erzählt. Im Editor auswählen und einfügen.",
        ),
        CardText(
            "Der darf nicht fehlen ✨",
            "Ein drittes Foto für die Sammlung – such dir dein liebstes aus.",
        ),
    )

    val cards = mutableListOf<StoryCard>()
    cards += StoryCard(CardType.COVER, headline = cover.headline, bodyText = cover.body)
    val usedHeadlines = mutableSetOf(cover.headline.lowercase(), finale.headline.lowercase())
    val usedBodies = mutableSetOf(cover.body.lowercase(), finale.body.lowercase())
    var photoIndex = 0
    var memoryPlaced = false
    for (slot in 0 until middleCount) {
        when {
            slot in photoSlots -> {
                val placeholder = photoPlaceholders[photoIndex % photoPlaceholders.size]
                photoIndex++
                usedHeadlines += placeholder.headline.lowercase()
                cards += StoryCard(
                    CardType.TEXT_IMAGE,
                    headline = placeholder.headline,
                    bodyText = placeholder.body,
                )
            }

            answers.memory.isNotBlank() && !memoryPlaced -> {
                memoryPlaced = true
                val memoryCard = memoryCardText(answers)
                usedHeadlines += memoryCard.headline.lowercase()
                usedBodies += memoryCard.body.lowercase()
                cards += StoryCard(
                    CardType.TEXT,
                    headline = memoryCard.headline,
                    bodyText = memoryCard.body,
                )
            }

            else -> {
                // Never repeat a headline or body within one surprise;
                // similar "Erinnerst du dich?" cards also clash with the
                // personal memory card.
                val text = rotated.firstOrNull {
                    it.headline.lowercase() !in usedHeadlines &&
                        it.body.lowercase() !in usedBodies &&
                        !(memoryPlaced && (
                            it.headline.startsWith("Erinnerst du dich") ||
                                it.headline.startsWith("Weißt du noch")
                            ))
                } ?: rotated.first()
                usedHeadlines += text.headline.lowercase()
                usedBodies += text.body.lowercase()
                cards += StoryCard(CardType.TEXT, headline = text.headline, bodyText = text.body)
            }
        }
    }
    cards += StoryCard(CardType.FINALE, headline = finale.headline, bodyText = finale.body)

    return Surprise(title = title, themeSlug = answers.themeSlug, cards = cards)
}

// ---------------------------------------------------------------------------
// Wizard UI
// ---------------------------------------------------------------------------

private const val WIZARD_STEPS = 7

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WizardScreen(
    onCancel: () -> Unit,
    onCreate: (Surprise) -> Unit,
) {
    var step by remember { mutableIntStateOf(0) }
    var answers by remember { mutableStateOf(WizardAnswers()) }
    var aiTexts by remember { mutableStateOf<List<AiCardText>>(emptyList()) }
    var aiBusy by remember { mutableStateOf(false) }
    var aiError by remember { mutableStateOf<String?>(null) }
    var showAiDialog by remember { mutableStateOf(false) }
    val context = androidx.compose.ui.platform.LocalContext.current
    val scope = androidx.compose.runtime.rememberCoroutineScope()
    if (showAiDialog) {
        AiModelsDialog(onDismiss = { showAiDialog = false })
    }

    fun next(updated: WizardAnswers) {
        answers = updated
        if (step < WIZARD_STEPS - 1) step++
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("✨ Assistent", fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                ),
            )
        },
        // Thumb zone: navigation lives at the bottom, not in the top bar.
        bottomBar = {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = 8.dp,
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    OutlinedButton(
                        onClick = { if (step > 0) step-- else onCancel() },
                        modifier = Modifier.height(56.dp),
                    ) {
                        Text(if (step > 0) "‹ Zurück" else "Abbrechen")
                    }
                    when (step) {
                        1 -> Button(
                            onClick = { next(answers) },
                            modifier = Modifier
                                .weight(1f)
                                .height(56.dp),
                        ) { Text("Weiter") }

                        5 -> Button(
                            onClick = { next(answers) },
                            modifier = Modifier
                                .weight(1f)
                                .height(56.dp),
                        ) {
                            Text(if (answers.memory.isBlank()) "Überspringen" else "Weiter")
                        }

                        WIZARD_STEPS - 1 -> {
                            OutlinedButton(
                                onClick = {
                                    aiTexts = emptyList()
                                    answers = answers.copy(variant = answers.variant + 1)
                                },
                                modifier = Modifier.height(56.dp),
                            ) { Text("🎲 Texte") }
                            Button(
                                onClick = { onCreate(generateSurprise(answers, aiTexts)) },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(56.dp),
                            ) { Text("🎁 Erstellen") }
                        }

                        else -> Text(
                            "Schritt ${step + 1} von $WIZARD_STEPS – " +
                                "tippe einfach eine Option an",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }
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

                5 -> {
                    WizardQuestion(
                        "Eine persönliche Erinnerung?",
                        "Optional – sie wird als eigene Karte „Erinnerst du dich? 💭“ eingebaut. " +
                            "Leer lassen geht auch.",
                    )
                    OutlinedTextField(
                        value = answers.memory,
                        onValueChange = { answers = answers.copy(memory = it) },
                        label = { Text("Eure Erinnerung (optional)") },
                        placeholder = {
                            Text("z. B. An den Abend am See, als wir bis zum Sonnenaufgang geredet haben …")
                        },
                        minLines = 3,
                        modifier = Modifier.fillMaxWidth(),
                    )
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
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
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
                    val aiModel = activeAiModel(context)
                    if (aiModel == null) {
                        OutlinedButton(
                            onClick = { showAiDialog = true },
                            modifier = Modifier.fillMaxWidth().height(52.dp),
                        ) { Text("🤖 Offline-KI einrichten (optional)") }
                        Text(
                            "Mit einem heruntergeladenen KI-Modell schreibt " +
                                "die App Texte direkt auf deinem Handy – " +
                                "persönlicher, komplett offline.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    } else {
                        Button(
                            onClick = {
                                aiBusy = true
                                aiError = null
                                scope.launch {
                                    try {
                                        aiTexts = generateAiCardTexts(
                                            context,
                                            aiModel,
                                            answers,
                                            answers.length.cardCount,
                                        )
                                    } catch (e: Exception) {
                                        aiError = e.message
                                            ?: "KI-Generierung fehlgeschlagen."
                                    } finally {
                                        aiBusy = false
                                    }
                                }
                            },
                            enabled = !aiBusy,
                            modifier = Modifier.fillMaxWidth().height(52.dp),
                        ) {
                            Text(
                                if (aiBusy) {
                                    "🤖 KI schreibt … (dauert ein paar Sekunden)"
                                } else if (aiTexts.isEmpty()) {
                                    "🤖 Texte mit KI schreiben (${aiModel.name})"
                                } else {
                                    "🤖 Nochmal mit KI schreiben"
                                },
                            )
                        }
                        if (aiTexts.isNotEmpty()) {
                            Text(
                                "✅ ${aiTexts.size} KI-Texte bereit – sie werden " +
                                    "beim Erstellen verwendet. Mit 🎲 unten " +
                                    "kommst du zurück zur Text-Engine.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.primary,
                            )
                        }
                        aiError?.let {
                            Text(
                                it,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.error,
                            )
                        }
                    }
                    Spacer(Modifier.height(16.dp))
                    Text(
                        "Unten kannst du mit 🎲 andere Texte würfeln oder die " +
                            "Überraschung direkt erstellen.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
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
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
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
