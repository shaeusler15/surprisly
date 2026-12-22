package com.github.shaeusler15.surprisly

import kotlin.random.Random

/**
 * Smarter offline text engine: no AI model, no server.
 *
 * Middle-card texts are composed from sentence fragments (opener +
 * appreciation/wish + closer) chosen by occasion, tone and relation,
 * seeded deterministically by the wizard answers and the 🎲 variant.
 * A handful of fragments per slot yields hundreds of combinations,
 * so reshuffling really produces new texts instead of reordering.
 *
 * Relation matters: colleague/family texts stay non-romantic, partner
 * texts may be warmer. The recipient name is woven in sparingly, and
 * the personal memory gets an intro and a reflection instead of
 * standing raw on its card.
 */

data class EngineCardText(val headline: String, val body: String = "")

private fun seedFor(answers: WizardAnswers, salt: Int): Long {
    var hash = 17L
    hash = hash * 31 + answers.occasion.ordinal
    hash = hash * 31 + answers.relation.ordinal
    hash = hash * 31 + answers.tone.ordinal
    hash = hash * 31 + answers.recipientName.trim().lowercase().hashCode()
    hash = hash * 31 + answers.variant
    hash = hash * 31 + salt
    return hash
}

private fun <T> List<T>.pick(random: Random): T = this[random.nextInt(size)]

/** Composed middle texts for the wizard pool (before deduplication). */
fun composedMiddleTexts(answers: WizardAnswers, count: Int = 6): List<EngineCardText> {
    val random = Random(seedFor(answers, salt = 1))
    val name = answers.recipientName.trim()
    val headlines = headlinePool(answers).shuffled(random)
    val result = mutableListOf<EngineCardText>()
    var nameUsed = 0
    for (index in 0 until count) {
        val headline = headlines[index % headlines.size]
        val opener = openerPool(answers).pick(random)
        val core = corePool(answers).pick(random)
        val closer = closerPool(answers).pick(random)
        val parts = mutableListOf<String>()
        if (opener.isNotBlank()) parts += opener
        parts += core
        // Weave the name into at most two cards, as a warm address.
        if (name.isNotEmpty() && nameUsed < 2 && index % 3 == 1) {
            parts += nameLine(answers, name, random)
            nameUsed++
        }
        if (closer.isNotBlank()) parts += closer
        result += EngineCardText(headline, parts.joinToString(" "))
    }
    return result
}

private fun nameLine(answers: WizardAnswers, name: String, random: Random): String {
    val lines = when (answers.tone) {
        WizardTone.FUNNY -> listOf(
            "Und ja, $name, das meine ich ernst – ausnahmsweise ganz ohne Pointe.",
            "$name, du weißt schon: Das hier ist kein Versehen, das ist Absicht.",
        )
        WizardTone.POETIC -> listOf(
            "$name, manche Namen klingen wie ein Zuhause. Deiner gehört dazu.",
            "Wenn ich an gute Tage denke, $name, bist du in fast jedem davon.",
        )
        WizardTone.SHORT -> listOf(
            "$name: Danke. Einfach so.",
            "Kurz gesagt, $name: Schön, dass es dich gibt.",
        )
        WizardTone.WARM -> listOf(
            "$name, ich sage das viel zu selten: Ich bin froh, dass es dich gibt.",
            "Weißt du, $name, mit dir fühlt sich vieles einfach leichter an.",
        )
    }
    return lines.pick(random)
}

private fun headlinePool(answers: WizardAnswers): List<String> {
    val base = when (answers.tone) {
        WizardTone.FUNNY -> listOf(
            "Offizielle Mitteilung 📣",
            "Kleine Wahrheit am Rande",
            "Bilanz der Lage",
            "Nicht ganz ernst gemeint (doch)",
            "Achtung, Gefühl!",
            "Fürs Protokoll",
        )
        WizardTone.POETIC -> listOf(
            "Wie ein leiser Stern ✨",
            "Zwischen den Zeilen",
            "Ein Gedanke an dich",
            "Wo das Licht bleibt",
            "In stillen Momenten",
            "Ein kleines Leuchten",
        )
        WizardTone.SHORT -> listOf(
            "Kurz gesagt",
            "Ehrlich",
            "Ohne Umschweife",
            "Das Wichtigste",
            "Punkt.",
            "Nur das",
        )
        WizardTone.WARM -> listOf(
            "Was ich dir sagen wollte",
            "Von Herzen",
            "Ein kleines Dankeschön",
            "Gut, dass es dich gibt",
            "Das muss mal gesagt sein",
            "Für dich festgehalten",
        )
    }
    val occasionExtra = when (answers.occasion) {
        WizardOccasion.BIRTHDAY -> listOf("Dein Tag 🎂", "Ein Jahr mehr du")
        WizardOccasion.ANNIVERSARY -> listOf("Unsere Zeit", "Immer noch wir")
        WizardOccasion.THANKS -> listOf("Danke, wirklich", "Nicht selbstverständlich")
        WizardOccasion.CHEER_UP -> listOf("Kopf hoch 🌈", "Es wird wieder")
        WizardOccasion.FAREWELL -> listOf("Nicht Lebewohl", "Bis bald 👋")
        WizardOccasion.APOLOGY -> listOf("Es tut mir leid", "Von mir zu dir")
        WizardOccasion.GET_WELL -> listOf("Werd schnell gesund 🍀", "Ruh dich aus")
        WizardOccasion.WEDDING -> listOf("Auf eure Liebe 💍", "Für euren Weg")
        WizardOccasion.BABY -> listOf("Willkommen, kleines Wunder 👶", "Neues Leben")
        WizardOccasion.CHRISTMAS -> listOf("Zeit der Ruhe 🎄", "Ein Licht für dich")
        WizardOccasion.VALENTINE -> listOf("Nur für dich 💘", "Mein Lieblingsmensch")
        WizardOccasion.JUST_BECAUSE -> listOf("Einfach so 💌", "Ohne Grund, mit Gefühl")
    }
    return occasionExtra + base
}

private fun openerPool(answers: WizardAnswers): List<String> = when (answers.tone) {
    WizardTone.FUNNY -> listOf(
        "Ich habe lange überlegt, wie ich das formuliere. Ergebnis:",
        "Warnung: Jetzt wird es kurz gefühlig.",
        "Festhalten, hier kommt eine ehrliche Aussage:",
        "",
    )
    WizardTone.POETIC -> listOf(
        "Manchmal braucht es nur einen stillen Moment, um es zu spüren:",
        "Zwischen all den Tagen gibt es diese eine Gewissheit:",
        "",
    )
    WizardTone.SHORT -> listOf("", "Ganz ehrlich:")
    WizardTone.WARM -> listOf(
        "Ich wollte das schon lange einmal in Ruhe sagen:",
        "Das geht im Alltag viel zu oft unter, deshalb hier:",
        "",
    )
}

private fun corePool(answers: WizardAnswers): List<String> {
    val relationLines = when (answers.relation) {
        WizardRelation.PARTNER -> listOf(
            "Mit dir ist selbst ein ganz normaler Dienstag ein guter Tag.",
            "Du bist der Mensch, dem ich alles erzählen will – Gutes wie Schweres.",
            "Bei dir muss ich nichts darstellen. Das ist selten und kostbar.",
            "Dein Lachen ist mein Lieblingsgeräusch, deine Nähe mein Zuhause.",
        )
        WizardRelation.FRIEND -> listOf(
            "Mit dir kann man lachen, bis der Bauch wehtut – und schweigen, ohne dass es komisch wird.",
            "Du bist der Freund, den man um drei Uhr nachts anrufen könnte. Ich hoffe, du weißt das.",
            "Egal, wie lange wir uns nicht sehen: Mit dir geht es immer genau da weiter, wo wir aufgehört haben.",
            "Deine ehrliche Art und dein Humor machen jeden Tag besser.",
        )
        WizardRelation.FAMILY -> listOf(
            "Familie sucht man sich nicht aus – aber dich würde ich jederzeit wieder wählen.",
            "Danke für all die Jahre, in denen du einfach da warst, ohne große Worte.",
            "Was du für uns alle tust, sieht man oft erst, wenn man genau hinschaut. Ich schaue hin.",
            "Zuhause ist kein Ort, es sind Menschen wie du.",
        )
        WizardRelation.COLLEAGUE -> listOf(
            "Mit dir im Team macht selbst der stressigste Tag noch Spaß.",
            "Deine ruhige, verlässliche Art ist Gold wert – das wollte ich mal gesagt haben.",
            "Danke fürs Mitdenken, Aushelfen und für deinen Humor zwischen den Terminen.",
            "Kollegen wie dich wünscht man sich: kompetent, fair und menschlich.",
        )
    }
    val occasionLines = when (answers.occasion) {
        WizardOccasion.BIRTHDAY -> listOf(
            "Ein neues Lebensjahr – und ich wünsche dir, dass es mindestens so gut wird wie du.",
            "Heute feiern wir dich. Zu Recht, finde ich.",
        )
        WizardOccasion.ANNIVERSARY -> listOf(
            "Jedes Jahr mit dir fühlt sich an wie ein Geschenk, das man immer wieder auspacken darf.",
            "Wir haben schon so viel zusammen erlebt – und ich freue mich auf alles, was noch kommt.",
        )
        WizardOccasion.THANKS -> listOf(
            "Was du getan hast, war nicht selbstverständlich. Für mich hat es einen echten Unterschied gemacht.",
            "Danke ist ein kleines Wort für etwas Großes. Trotzdem: Danke.",
        )
        WizardOccasion.CHEER_UP -> listOf(
            "Auch wenn es gerade schwer ist: Du musst da nicht allein durch.",
            "Schlechte Phasen gehen vorbei. Ich bleibe, bis es wieder leichter wird.",
        )
        WizardOccasion.FAREWELL -> listOf(
            "Abschied heißt nicht vergessen. Du bleibst ein Teil meiner Geschichte.",
            "Wo auch immer es dich hinzieht: Hier hast du immer einen Platz.",
        )
        WizardOccasion.APOLOGY -> listOf(
            "Es tut mir leid, wie es gelaufen ist. Du bedeutest mir mehr als mein Stolz.",
            "Ich kann es nicht ungeschehen machen, aber ich kann es besser machen. Das will ich.",
        )
        WizardOccasion.GET_WELL -> listOf(
            "Jetzt zählt nur eins: dass du wieder auf die Beine kommst. Alles andere kann warten.",
            "Ich schicke dir Kraft, Ruhe und eine große Portion Geduld mit dir selbst.",
        )
        WizardOccasion.WEDDING -> listOf(
            "Eure Liebe anzusehen, macht Mut. Bleibt so füreinander da, wie ihr es heute seid.",
            "Für euren gemeinsamen Weg wünsche ich euch Lachen, Geduld und immer ein offenes Ohr füreinander.",
        )
        WizardOccasion.BABY -> listOf(
            "Ein neues kleines Leben – und schon jetzt so geliebt. Herzlichen Glückwunsch!",
            "Ich wünsche euch ruhige Nächte, viele erste Male und ganz viel Staunen.",
        )
        WizardOccasion.CHRISTMAS -> listOf(
            "In dieser ruhigen Zeit denke ich besonders gern an die Menschen, die mein Jahr gut gemacht haben. Du gehörst dazu.",
            "Weihnachten ist für mich auch: Danke sagen. Also: Danke für dich.",
        )
        WizardOccasion.VALENTINE -> listOf(
            "Heute ist Valentinstag, aber meine Dankbarkeit für dich kennt keinen Kalender.",
            "Du bist mein Lieblingsmensch – heute und an jedem anderen Tag.",
        )
        WizardOccasion.JUST_BECAUSE -> listOf(
            "Kein Anlass, kein Grund – ich wollte dir einfach eine Freude machen.",
            "Manchmal muss man nicht warten, bis es einen Grund gibt.",
        )
    }
    val toneLines = when (answers.tone) {
        WizardTone.FUNNY -> listOf(
            "Du bist offiziell mein Lieblingsmensch. Die Urkunde drucke ich noch.",
            "Mit dir ist sogar Warten an der Kasse unterhaltsam. Das sagt alles.",
        )
        WizardTone.POETIC -> listOf(
            "Du bist wie ein warmes Licht an einem grauen Tag – man merkt es erst, wenn es fehlt.",
            "Manche Begegnungen verändern die Farbe eines ganzen Jahres. Du warst so eine.",
        )
        WizardTone.SHORT -> listOf(
            "Schön, dass es dich gibt. Das ist alles. Und es ist genug.",
            "Du bist wichtig. Punkt.",
        )
        WizardTone.WARM -> listOf(
            "Ich bin dankbar für jeden Moment, den wir teilen – die großen und die ganz kleinen.",
            "Du machst die Welt ein Stück freundlicher, einfach indem du da bist.",
        )
    }
    // Colleagues get occasion lines only when they stay professional;
    // romantic occasions with a colleague fall back to relation lines.
    val romanticOccasion = answers.occasion in setOf(
        WizardOccasion.VALENTINE,
        WizardOccasion.ANNIVERSARY,
    )
    return if (answers.relation == WizardRelation.COLLEAGUE && romanticOccasion) {
        relationLines + toneLines.filter { "Lieblingsmensch" !in it }
    } else {
        relationLines + occasionLines + toneLines
    }
}

private fun closerPool(answers: WizardAnswers): List<String> = when (answers.tone) {
    WizardTone.FUNNY -> listOf(
        "So. Jetzt darfst du gerührt sein.",
        "Ende der Durchsage. 🎤",
        "",
    )
    WizardTone.POETIC -> listOf(
        "Und das bleibt, auch wenn die Tage weiterziehen.",
        "Behalte das bei dir, wie einen kleinen warmen Stein in der Tasche.",
        "",
    )
    WizardTone.SHORT -> listOf("", "Das war's schon.")
    WizardTone.WARM -> listOf(
        "Das wollte ich dir einfach mal gesagt haben.",
        "Fühl dich gedrückt – aus der Ferne oder bald in echt.",
        "",
    )
}

/**
 * The personal memory as a composed card: intro + the memory itself
 * (capitalised, with final punctuation) + a short reflection.
 */
fun memoryCardText(answers: WizardAnswers): EngineCardText {
    val random = Random(seedFor(answers, salt = 7))
    val memory = normalizeSentence(answers.memory)
    val intros = when (answers.tone) {
        WizardTone.FUNNY -> listOf(
            "Weißt du noch? Ich muss immer noch grinsen, wenn ich daran denke:",
            "Archivfund aus der Kategorie „unvergesslich“:",
        )
        WizardTone.POETIC -> listOf(
            "Es gibt Momente, die bleiben wie ein Bild im Herzen:",
            "Manchmal blättert die Erinnerung von selbst zu dieser Seite:",
        )
        WizardTone.SHORT -> listOf("Weißt du noch?", "Unvergessen:")
        WizardTone.WARM -> listOf(
            "Weißt du noch? Dieser Moment bedeutet mir bis heute viel:",
            "Ich denke so gern daran zurück:",
        )
    }
    val reflections = when (answers.tone) {
        WizardTone.FUNNY -> listOf(
            "Genau solche Momente will ich noch viele mit dir. Bitte umgehend wiederholen.",
            "10 von 10, würde ich jederzeit wieder erleben.",
        )
        WizardTone.POETIC -> listOf(
            "Solche Augenblicke sind es, aus denen ein gutes Leben besteht.",
            "Danke für diesen Moment – er leuchtet immer noch nach.",
        )
        WizardTone.SHORT -> listOf("Gern wieder.", "Danke dafür.")
        WizardTone.WARM -> listOf(
            "Danke für diesen Moment. Davon wünsche ich uns noch viele.",
            "Genau dafür bin ich so froh, dass es dich gibt.",
        )
    }
    val headlines = listOf(
        "Erinnerst du dich? 💭",
        "Weißt du noch? 💭",
        "Ein Moment für die Ewigkeit 💭",
    )
    return EngineCardText(
        headline = headlines.pick(random),
        body = "${intros.pick(random)} $memory ${reflections.pick(random)}",
    )
}

/** Trims, capitalises the first letter and ensures final punctuation. */
fun normalizeSentence(text: String): String {
    val trimmed = text.trim().replace(Regex("\\s+"), " ")
    if (trimmed.isEmpty()) return trimmed
    val capitalised = trimmed.replaceFirstChar { it.uppercaseChar() }
    return if (capitalised.last() in ".!?…") capitalised else "$capitalised."
}
