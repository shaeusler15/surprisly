package com.github.shaeusler15.surprisly

import android.content.Context
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.google.mediapipe.tasks.genai.llminference.LlmInference
import com.google.mediapipe.tasks.genai.llminference.LlmInferenceSession
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * Optional offline AI: a small language model that runs entirely on the
 * phone (MediaPipe LLM Inference). The model file is NOT bundled in the
 * APK; the user downloads the model of their choice once, afterwards
 * everything works offline and no input ever leaves the device.
 */
data class AiModel(
    val id: String,
    val name: String,
    val description: String,
    val sizeBytes: Long,
    val url: String,
    val fileName: String,
    val recommended: Boolean = false,
) {
    val sizeLabel: String
        get() = if (sizeBytes >= 1_000_000_000) {
            String.format("%.1f GB", sizeBytes / 1e9).replace('.', ',')
        } else {
            "${sizeBytes / 1_000_000} MB"
        }
}

val AiModels = listOf(
    AiModel(
        id = "qwen2.5-1.5b",
        name = "Qwen2.5 1.5B",
        description = "Beste Textqualität und bestes Deutsch. Für moderne Handys.",
        sizeBytes = 1_597_913_616,
        url = "https://huggingface.co/litert-community/Qwen2.5-1.5B-Instruct/" +
            "resolve/main/Qwen2.5-1.5B-Instruct_multi-prefill-seq_q8_ekv1280.task",
        fileName = "qwen2.5-1.5b.task",
        recommended = true,
    ),
    AiModel(
        id = "qwen2.5-0.5b",
        name = "Qwen2.5 0.5B",
        description = "Klein und schnell, dafür einfachere Texte. Für ältere Handys.",
        sizeBytes = 546_660_344,
        url = "https://huggingface.co/litert-community/Qwen2.5-0.5B-Instruct/" +
            "resolve/main/Qwen2.5-0.5B-Instruct_multi-prefill-seq_q8_ekv1280.task",
        fileName = "qwen2.5-0.5b.task",
    ),
)

private fun aiDir(context: Context): File =
    File(context.filesDir, "ai-models").apply { mkdirs() }

fun aiModelFile(context: Context, model: AiModel): File =
    File(aiDir(context), model.fileName)

fun isAiModelDownloaded(context: Context, model: AiModel): Boolean {
    val file = aiModelFile(context, model)
    // A partial download must not count as ready.
    return file.exists() && file.length() > model.sizeBytes * 9 / 10
}

private const val AI_PREFS = "surprisly-ai"
private const val AI_ACTIVE_KEY = "active-model"

fun activeAiModel(context: Context): AiModel? {
    val prefs = context.getSharedPreferences(AI_PREFS, Context.MODE_PRIVATE)
    val id = prefs.getString(AI_ACTIVE_KEY, null)
    val chosen = AiModels.firstOrNull { it.id == id }
    if (chosen != null && isAiModelDownloaded(context, chosen)) return chosen
    // Fall back to any downloaded model, recommended first.
    return AiModels.firstOrNull { isAiModelDownloaded(context, it) }
}

fun setActiveAiModel(context: Context, model: AiModel) {
    context.getSharedPreferences(AI_PREFS, Context.MODE_PRIVATE)
        .edit().putString(AI_ACTIVE_KEY, model.id).apply()
}

/** Downloads a model with progress (0f..1f). Throws with a readable message. */
suspend fun downloadAiModel(
    context: Context,
    model: AiModel,
    onProgress: (Float) -> Unit,
) = withContext(Dispatchers.IO) {
    val target = aiModelFile(context, model)
    val tmp = File(target.parentFile, model.fileName + ".part")
    val connection = URL(model.url).openConnection() as HttpURLConnection
    connection.connectTimeout = 30_000
    connection.readTimeout = 60_000
    try {
        if (connection.responseCode !in 200..299) {
            throw IllegalStateException(
                "Download fehlgeschlagen (HTTP ${connection.responseCode}). " +
                    "Bitte Internetverbindung prüfen.",
            )
        }
        val total = connection.contentLengthLong.takeIf { it > 0 } ?: model.sizeBytes
        connection.inputStream.use { input ->
            tmp.outputStream().use { output ->
                val buffer = ByteArray(256 * 1024)
                var downloaded = 0L
                while (true) {
                    val read = input.read(buffer)
                    if (read < 0) break
                    output.write(buffer, 0, read)
                    downloaded += read
                    onProgress((downloaded.toFloat() / total).coerceIn(0f, 1f))
                }
            }
        }
    } finally {
        connection.disconnect()
    }
    if (tmp.length() < model.sizeBytes * 9 / 10) {
        tmp.delete()
        throw IllegalStateException("Download unvollständig. Bitte erneut versuchen.")
    }
    if (target.exists()) target.delete()
    if (!tmp.renameTo(target)) {
        tmp.copyTo(target, overwrite = true)
        tmp.delete()
    }
    setActiveAiModel(context, model)
}

fun deleteAiModel(context: Context, model: AiModel) {
    aiModelFile(context, model).delete()
}

data class AiCardText(val headline: String, val body: String)

/** Prompt in Qwen ChatML format; asks for parseable "Titel | Text" lines. */
fun aiPrompt(answers: WizardAnswers, count: Int): String {
    val name = answers.recipientName.trim().ifEmpty { "die Person" }
    val memory = answers.memory.trim()
    val memoryPart = if (memory.isNotEmpty()) {
        " Baue diese persönliche Erinnerung an passender Stelle ein: \"$memory\"."
    } else {
        ""
    }
    val relationNote = when (answers.relation) {
        WizardRelation.PARTNER -> "Die Person ist der Partner/die Partnerin, " +
            "liebevoller Ton ist erwünscht."
        WizardRelation.COLLEAGUE -> "Die Person ist ein Kollege/eine Kollegin: " +
            "freundlich und professionell, nichts Romantisches."
        WizardRelation.FAMILY -> "Die Person gehört zur Familie: warm, aber nicht romantisch."
        WizardRelation.FRIEND -> "Die Person ist ein guter Freund/eine gute Freundin."
    }
    return "<|im_start|>system\n" +
        "Du schreibst kurze, herzliche deutsche Texte für Grußkarten. " +
        "Antworte nur mit den Karten, ohne Einleitung.<|im_end|>\n" +
        "<|im_start|>user\n" +
        "Schreibe $count Karten-Texte zum Anlass \"${answers.occasion.label}\" " +
        "für $name. Ton: ${answers.tone.label}. $relationNote$memoryPart\n" +
        "Jede Karte genau in einer Zeile im Format: Titel | Text\n" +
        "Titel höchstens 5 Wörter, Text 1 bis 3 Sätze. " +
        "Keine Nummerierung, keine Anführungszeichen, kein Markdown.<|im_end|>\n" +
        "<|im_start|>assistant\n"
}

/** Parses "Titel | Text" lines; tolerant to numbering and markdown. */
fun parseAiCardTexts(raw: String): List<AiCardText> {
    val result = mutableListOf<AiCardText>()
    for (line in raw.lines()) {
        val cleaned = line.trim()
            .removePrefix("-").removePrefix("*").trim()
            .replace(Regex("^\\d+[.)]\\s*"), "")
            .replace("**", "")
        val separator = cleaned.indexOf('|')
        if (separator <= 0) continue
        val headline = cleaned.substring(0, separator).trim().trim('"')
        val body = cleaned.substring(separator + 1).trim().trim('"')
        if (headline.isNotEmpty() && body.length >= 10) {
            result += AiCardText(headline.take(60), body)
        }
    }
    return result.distinctBy { it.headline.lowercase() }
}

/**
 * Generates card texts with the downloaded model, fully offline.
 * Throws with a readable message if anything goes wrong; callers fall
 * back to the text engine.
 */
suspend fun generateAiCardTexts(
    context: Context,
    model: AiModel,
    answers: WizardAnswers,
    count: Int,
): List<AiCardText> = withContext(Dispatchers.Default) {
    val options = LlmInference.LlmInferenceOptions.builder()
        .setModelPath(aiModelFile(context, model).absolutePath)
        .setMaxTokens(1024)
        .setPreferredBackend(LlmInference.Backend.CPU)
        .build()
    val llm = LlmInference.createFromOptions(context, options)
    try {
        val sessionOptions = LlmInferenceSession.LlmInferenceSessionOptions.builder()
            .setTemperature(0.8f)
            .setTopK(40)
            .build()
        val session = LlmInferenceSession.createFromOptions(llm, sessionOptions)
        try {
            session.addQueryChunk(aiPrompt(answers, count))
            val raw = session.generateResponse()
            val texts = parseAiCardTexts(raw)
            if (texts.isEmpty()) {
                throw IllegalStateException(
                    "Die KI hat keine brauchbaren Texte geliefert. " +
                        "Bitte nochmal versuchen.",
                )
            }
            texts
        } finally {
            session.close()
        }
    } finally {
        llm.close()
    }
}

/** Model management dialog: choose, download, activate, delete. */
@Composable
fun AiModelsDialog(onDismiss: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var refresh by remember { mutableStateOf(0) }
    var downloadingId by remember { mutableStateOf<String?>(null) }
    var progress by remember { mutableStateOf(0f) }
    var error by remember { mutableStateOf<String?>(null) }
    val active = remember(refresh) { activeAiModel(context) }

    AlertDialog(
        onDismissRequest = { if (downloadingId == null) onDismiss() },
        title = { Text("🤖 Offline-KI") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
            ) {
                Text(
                    "Die KI schreibt persönliche Karten-Texte direkt auf " +
                        "deinem Handy – ohne Server, ohne Cloud, deine " +
                        "Eingaben bleiben lokal. Lade einmal ein Modell " +
                        "herunter (am besten im WLAN), danach geht alles offline.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(12.dp))
                for (model in AiModels) {
                    val downloaded = remember(refresh, model.id) {
                        isAiModelDownloaded(context, model)
                    }
                    Card(
                        modifier = Modifier.fillMaxWidth().padding(bottom = 10.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant,
                        ),
                    ) {
                        Column(Modifier.padding(14.dp)) {
                            Row {
                                Text(
                                    model.name,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.weight(1f),
                                )
                                if (model.recommended) {
                                    Text(
                                        "⭐ Empfohlen",
                                        color = MaterialTheme.colorScheme.primary,
                                        fontWeight = FontWeight.Bold,
                                    )
                                }
                            }
                            Text(
                                "${model.description}\nDownload: ${model.sizeLabel}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Spacer(Modifier.height(8.dp))
                            when {
                                downloadingId == model.id -> {
                                    LinearProgressIndicator(
                                        progress = { progress },
                                        modifier = Modifier.fillMaxWidth(),
                                    )
                                    Text(
                                        "Lädt … ${(progress * 100).toInt()} %",
                                        style = MaterialTheme.typography.bodySmall,
                                    )
                                }
                                downloaded -> {
                                    Row {
                                        if (active?.id == model.id) {
                                            Text(
                                                "✅ Aktiv",
                                                fontWeight = FontWeight.Bold,
                                                modifier = Modifier.weight(1f),
                                            )
                                        } else {
                                            OutlinedButton(
                                                onClick = {
                                                    setActiveAiModel(context, model)
                                                    refresh++
                                                },
                                                modifier = Modifier.weight(1f),
                                            ) { Text("Aktivieren") }
                                        }
                                        Spacer(Modifier.size(8.dp))
                                        TextButton(onClick = {
                                            deleteAiModel(context, model)
                                            refresh++
                                        }) { Text("Löschen") }
                                    }
                                }
                                else -> Button(
                                    onClick = {
                                        downloadingId = model.id
                                        progress = 0f
                                        error = null
                                        scope.launch {
                                            try {
                                                downloadAiModel(context, model) {
                                                    progress = it
                                                }
                                            } catch (e: Exception) {
                                                error = e.message
                                                    ?: "Download fehlgeschlagen."
                                            } finally {
                                                downloadingId = null
                                                refresh++
                                            }
                                        }
                                    },
                                    enabled = downloadingId == null,
                                    modifier = Modifier.fillMaxWidth(),
                                ) { Text("⬇ Herunterladen (${model.sizeLabel})") }
                            }
                        }
                    }
                }
                error?.let {
                    Text(
                        it,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall,
                    )
                }
                Text(
                    "Modelle: Qwen2.5 (Alibaba, Apache-2.0-Lizenz) über " +
                        "Hugging Face. Ohne Modell nutzt der Assistent " +
                        "weiter die eingebaute Text-Engine.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = onDismiss,
                enabled = downloadingId == null,
            ) { Text("Schließen") }
        },
    )
}
