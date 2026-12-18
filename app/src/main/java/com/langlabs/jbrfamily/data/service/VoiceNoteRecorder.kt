package com.langlabs.jbrfamily.data.service

import android.content.Context
import android.media.MediaPlayer
import android.media.MediaRecorder
import android.os.Build
import java.io.File

class VoiceNoteRecorder(private val context: Context) {
    private var recorder: MediaRecorder? = null
    private var currentFile: File? = null
    private var startTimeMs: Long = 0L
    private var player: MediaPlayer? = null

    fun startRecording(): Result<File> = runCatching {
        cancelRecording()
        val dir = File(context.cacheDir, "voice_notes").apply { mkdirs() }
        val outFile = File(dir, "vn_${System.currentTimeMillis()}.m4a")

        val mr = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            MediaRecorder(context)
        } else {
            @Suppress("DEPRECATION")
            MediaRecorder()
        }

        mr.apply {
            setAudioSource(MediaRecorder.AudioSource.MIC)
            setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
            setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
            setAudioEncodingBitRate(64_000)
            setAudioSamplingRate(22_050)
            setMaxDuration(120_000)
            setOutputFile(outFile.absolutePath)
            prepare()
            start()
        }

        recorder = mr
        currentFile = outFile
        startTimeMs = System.currentTimeMillis()
        outFile
    }

    fun stopRecording(): Pair<File, Long>? {
        val mr = recorder ?: return null
        val file = currentFile ?: return null
        val duration = (System.currentTimeMillis() - startTimeMs).coerceAtLeast(0L)
        return try {
            mr.stop()
            mr.release()
            recorder = null
            currentFile = null
            if (duration < 600L || !file.exists() || file.length() == 0L) {
                file.delete()
                null
            } else {
                file to duration
            }
        } catch (_: Exception) {
            cancelRecording()
            null
        }
    }

    fun cancelRecording() {
        runCatching { recorder?.stop() }
        runCatching { recorder?.release() }
        recorder = null
        currentFile?.delete()
        currentFile = null
    }

    fun playUrl(url: String, onCompletion: () -> Unit) {
        stopPlayback()
        val mp = MediaPlayer().apply {
            setDataSource(url)
            setOnCompletionListener {
                onCompletion()
                stopPlayback()
            }
            prepareAsync()
            setOnPreparedListener { start() }
        }
        player = mp
    }

    fun stopPlayback() {
        runCatching { player?.stop() }
        runCatching { player?.release() }
        player = null
    }
}
