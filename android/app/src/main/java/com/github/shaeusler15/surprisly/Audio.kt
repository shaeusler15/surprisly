package com.github.shaeusler15.surprisly

import android.content.Context
import android.media.MediaMetadataRetriever
import android.media.MediaPlayer
import android.media.MediaRecorder
import android.os.Build
import android.util.Base64
import java.io.File

/**
 * Local voice notes: recorded as AAC in an .m4a container (plays in
 * every browser, so the HTML export can embed it as a data URI),
 * stored in filesDir/audio, included in full backups.
 */
object Audio {

    const val MAX_SECONDS = 60

    fun fileNameFor(cardId: String): String = "$cardId.m4a"

    fun file(context: Context, fileName: String): File =
        Storage.audioFile(context, fileName)

    fun exists(context: Context, fileName: String?): Boolean =
        fileName != null && file(context, fileName).let { it.exists() && it.length() > 0 }

    /** Duration in whole seconds, or null when unreadable. */
    fun durationSeconds(context: Context, fileName: String): Int? {
        val file = file(context, fileName)
        if (!file.exists()) return null
        val retriever = MediaMetadataRetriever()
        return try {
            retriever.setDataSource(file.absolutePath)
            retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)
                ?.toLongOrNull()
                ?.let { (it / 1000).toInt() }
        } catch (e: Exception) {
            null
        } finally {
            runCatching { retriever.release() }
        }
    }

    /** data: URI for embedding the recording into the exported HTML file. */
    fun dataUri(context: Context, fileName: String): String? {
        val file = file(context, fileName)
        if (!file.exists() || file.length() == 0L) return null
        val encoded = Base64.encodeToString(file.readBytes(), Base64.NO_WRAP)
        return "data:audio/mp4;base64,$encoded"
    }

    /** Map of card id -> data URI for all voice cards of a surprise. */
    fun dataUrisFor(context: Context, surprise: Surprise): Map<String, String> =
        surprise.cards.mapNotNull { card ->
            val fileName = card.audioUri ?: return@mapNotNull null
            dataUri(context, fileName)?.let { card.id to it }
        }.toMap()
}

/** One recording session; call [stop] to finish or [cancel] to discard. */
class VoiceRecorder(context: Context, private val target: File) {

    private val recorder: MediaRecorder =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            MediaRecorder(context)
        } else {
            @Suppress("DEPRECATION")
            MediaRecorder()
        }

    fun start() {
        target.parentFile?.mkdirs()
        recorder.apply {
            setAudioSource(MediaRecorder.AudioSource.MIC)
            setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
            setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
            setAudioChannels(1)
            setAudioSamplingRate(44_100)
            setAudioEncodingBitRate(64_000)
            setMaxDuration(Audio.MAX_SECONDS * 1000)
            setOutputFile(target.absolutePath)
            prepare()
            start()
        }
    }

    /** True when a usable recording was written. */
    fun stop(): Boolean {
        val ok = runCatching {
            recorder.stop()
            true
        }.getOrDefault(false)
        runCatching { recorder.release() }
        return ok && target.exists() && target.length() > 0
    }

    fun cancel() {
        runCatching { recorder.stop() }
        runCatching { recorder.release() }
        target.delete()
    }
}

/** Minimal player wrapper with a completion callback for the UI. */
class VoicePlayer {

    private var player: MediaPlayer? = null

    val isPlaying: Boolean
        get() = player?.isPlaying == true

    fun play(file: File, onComplete: () -> Unit) {
        stop()
        player = MediaPlayer().apply {
            setDataSource(file.absolutePath)
            setOnCompletionListener {
                stop()
                onComplete()
            }
            setOnErrorListener { _, _, _ ->
                stop()
                onComplete()
                true
            }
            prepare()
            start()
        }
    }

    fun stop() {
        player?.let {
            runCatching { if (it.isPlaying) it.stop() }
            runCatching { it.release() }
        }
        player = null
    }
}
