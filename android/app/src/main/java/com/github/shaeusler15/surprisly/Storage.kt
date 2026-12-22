package com.github.shaeusler15.surprisly

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.InputStream
import java.io.OutputStream
import java.time.Instant
import java.util.zip.ZipEntry
import java.util.zip.ZipInputStream
import java.util.zip.ZipOutputStream

/**
 * Local-first storage: no account, no server.
 *
 * - Working data: filesDir/surprisly-data.json (+ JPEGs in filesDir/images)
 * - Full backup: a ZIP with backup.json and images/, exportable and
 *   restorable through the system file dialogs. The format is versioned
 *   so future app versions can migrate old backups.
 */
object Storage {

    const val BACKUP_VERSION = 1
    private const val DATA_FILE = "surprisly-data.json"
    private const val BACKUP_JSON = "backup.json"
    const val IMAGES_DIR = "images"
    const val AUDIO_DIR = "audio"

    fun imagesDir(context: Context): File =
        File(context.filesDir, IMAGES_DIR).apply { mkdirs() }

    fun imageFile(context: Context, fileName: String): File =
        File(imagesDir(context), File(fileName).name)

    fun audioDir(context: Context): File =
        File(context.filesDir, AUDIO_DIR).apply { mkdirs() }

    fun audioFile(context: Context, fileName: String): File =
        File(audioDir(context), File(fileName).name)

    // -- Working data -------------------------------------------------------

    /** Null when the app never saved anything (first start -> demo data). */
    fun load(context: Context): List<Surprise>? {
        val file = File(context.filesDir, DATA_FILE)
        if (!file.exists()) return null
        return runCatching { fromJson(JSONObject(file.readText())) }.getOrNull()
    }

    fun save(context: Context, surprises: List<Surprise>) {
        val file = File(context.filesDir, DATA_FILE)
        val temp = File(context.filesDir, "$DATA_FILE.tmp")
        temp.writeText(toJson(surprises).toString())
        temp.renameTo(file)
    }

    // -- Full backup / restore ----------------------------------------------

    fun writeBackup(context: Context, surprises: List<Surprise>, output: OutputStream) {
        ZipOutputStream(output.buffered()).use { zip ->
            zip.putNextEntry(ZipEntry(BACKUP_JSON))
            zip.write(toJson(surprises).toString(2).toByteArray(Charsets.UTF_8))
            zip.closeEntry()

            val imageNames = surprises
                .flatMap { it.cards }
                .mapNotNull { it.imageUri }
                .distinct()
            for (name in imageNames) {
                val file = imageFile(context, name)
                if (!file.exists()) continue
                zip.putNextEntry(ZipEntry("$IMAGES_DIR/${file.name}"))
                file.inputStream().use { it.copyTo(zip) }
                zip.closeEntry()
            }

            val audioNames = surprises
                .flatMap { it.cards }
                .mapNotNull { it.audioUri }
                .distinct()
            for (name in audioNames) {
                val file = audioFile(context, name)
                if (!file.exists()) continue
                zip.putNextEntry(ZipEntry("$AUDIO_DIR/${file.name}"))
                file.inputStream().use { it.copyTo(zip) }
                zip.closeEntry()
            }
        }
    }

    /**
     * Reads a backup ZIP, restores its images into internal storage and
     * returns the surprises. Throws IllegalArgumentException with a
     * user-readable message for files that are not Surprisly backups.
     */
    fun readBackup(context: Context, input: InputStream): List<Surprise> {
        var backupJson: String? = null
        ZipInputStream(input.buffered()).use { zip ->
            var entry = zip.nextEntry
            while (entry != null) {
                when {
                    entry.name == BACKUP_JSON -> {
                        backupJson = zip.readBytes().toString(Charsets.UTF_8)
                    }

                    entry.name.startsWith("$IMAGES_DIR/") && !entry.isDirectory -> {
                        // File(...).name strips any path traversal from the entry.
                        val target = imageFile(context, entry.name)
                        target.outputStream().use { zip.copyTo(it) }
                    }

                    entry.name.startsWith("$AUDIO_DIR/") && !entry.isDirectory -> {
                        val target = audioFile(context, entry.name)
                        target.outputStream().use { zip.copyTo(it) }
                    }
                }
                zip.closeEntry()
                entry = zip.nextEntry
            }
        }

        val jsonText = backupJson
            ?: throw IllegalArgumentException(
                "Das ist kein Surprisly-Backup (backup.json fehlt in der ZIP-Datei).",
            )
        val json = runCatching { JSONObject(jsonText) }.getOrElse {
            throw IllegalArgumentException("Das Backup ist beschädigt (ungültiges JSON).")
        }
        if (json.optString("app") != "surprisly") {
            throw IllegalArgumentException("Das ist kein Surprisly-Backup.")
        }
        val version = json.optInt("version", -1)
        if (version > BACKUP_VERSION) {
            throw IllegalArgumentException(
                "Dieses Backup stammt aus einer neueren App-Version (Format $version). " +
                    "Bitte erst die App aktualisieren.",
            )
        }
        return fromJson(json)
    }

    fun backupFileName(): String {
        val date = Instant.now().toString().substring(0, 10)
        return "surprisly-backup-$date.zip"
    }

    // -- JSON mapping ---------------------------------------------------------

    fun toJson(surprises: List<Surprise>): JSONObject {
        val surprisesJson = JSONArray()
        for (surprise in surprises) {
            val cardsJson = JSONArray()
            for (card in surprise.cards) {
                cardsJson.put(
                    JSONObject()
                        .put("id", card.id)
                        .put("type", card.type.name)
                        .put("headline", card.headline)
                        .put("bodyText", card.bodyText)
                        .put("imageUri", card.imageUri ?: JSONObject.NULL)
                        .put("audioUri", card.audioUri ?: JSONObject.NULL),
                )
            }
            surprisesJson.put(
                JSONObject()
                    .put("id", surprise.id)
                    .put("title", surprise.title)
                    .put("themeSlug", surprise.themeSlug)
                    .put("customAccentColor", surprise.customAccentColor ?: JSONObject.NULL)
                    .put("status", surprise.status.name)
                    .put("sourceSurpriseId", surprise.sourceSurpriseId ?: JSONObject.NULL)
                    .put("cards", cardsJson),
            )
        }
        return JSONObject()
            .put("app", "surprisly")
            .put("version", BACKUP_VERSION)
            .put("exportedAt", Instant.now().toString())
            .put("surprises", surprisesJson)
    }

    fun fromJson(json: JSONObject): List<Surprise> {
        val surprisesJson = json.optJSONArray("surprises") ?: return emptyList()
        val result = mutableListOf<Surprise>()
        for (i in 0 until surprisesJson.length()) {
            val item = surprisesJson.optJSONObject(i) ?: continue
            val cardsJson = item.optJSONArray("cards") ?: JSONArray()
            val cards = mutableListOf<StoryCard>()
            for (j in 0 until cardsJson.length()) {
                val cardJson = cardsJson.optJSONObject(j) ?: continue
                val type = runCatching {
                    CardType.valueOf(cardJson.optString("type"))
                }.getOrDefault(CardType.TEXT)
                cards += StoryCard(
                    type = type,
                    id = cardJson.optString("id").ifBlank { java.util.UUID.randomUUID().toString() },
                    headline = cardJson.optString("headline"),
                    bodyText = cardJson.optString("bodyText"),
                    imageUri = cardJson.optNullableString("imageUri"),
                    audioUri = cardJson.optNullableString("audioUri"),
                )
            }
            result += Surprise(
                id = item.optString("id").ifBlank { java.util.UUID.randomUUID().toString() },
                title = item.optString("title").ifBlank { "Überraschung" },
                themeSlug = item.optString("themeSlug").ifBlank { "warm" },
                customAccentColor = item.optNullableString("customAccentColor"),
                status = runCatching {
                    SurpriseStatus.valueOf(item.optString("status"))
                }.getOrDefault(SurpriseStatus.DRAFT),
                sourceSurpriseId = item.optNullableString("sourceSurpriseId"),
                cards = cards,
            )
        }
        return result
    }

    /** optString() turns JSONObject.NULL into the text "null" on Android. */
    private fun JSONObject.optNullableString(name: String): String? =
        optString(name).takeIf { it.isNotBlank() && it != "null" }
}
