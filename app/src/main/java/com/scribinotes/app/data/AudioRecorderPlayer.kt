package com.scribinotes.app.data

import android.content.Context
import android.media.MediaPlayer
import android.media.MediaRecorder
import android.os.Build
import java.io.File
import java.util.UUID

class AudioRecorderPlayer {

    private var recorder: MediaRecorder? = null
    private var currentOutputFile: File? = null
    private var recordingStartMs: Long = 0L

    private var mediaPlayer: MediaPlayer? = null

    fun startRecording(context: Context): Result<File> = runCatching {
        stopRecording()
        val dir = File(context.filesDir, "scribinotes/recordings").apply { mkdirs() }
        val file = File(dir, "rec_${UUID.randomUUID()}.m4a")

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
            setAudioEncodingBitRate(96_000)
            setAudioSamplingRate(44_100)
            setOutputFile(file.absolutePath)
            prepare()
            start()
        }

        recorder = mr
        currentOutputFile = file
        recordingStartMs = System.currentTimeMillis()
        file
    }.onFailure {
        runCatching { recorder?.release() }
        recorder = null
        currentOutputFile?.delete()
        currentOutputFile = null
    }

    fun stopRecording(): Pair<File, Long>? {
        val mr = recorder ?: return null
        val file = currentOutputFile
        val duration = (System.currentTimeMillis() - recordingStartMs).coerceAtLeast(0L)
        recorder = null
        currentOutputFile = null
        recordingStartMs = 0L

        val stoppedCleanly = runCatching {
            mr.stop()
        }.isSuccess
        runCatching { mr.release() }

        return if (stoppedCleanly && file != null && file.exists()) {
            file to duration
        } else {
            file?.delete()
            null
        }
    }

    fun play(filePath: String, onCompleted: () -> Unit): Result<Unit> = runCatching {
        stopPlayback()
        val file = File(filePath)
        if (!file.exists()) {
            error("Audio file not found")
        }
        val mp = MediaPlayer().apply {
            setDataSource(filePath)
            setOnCompletionListener {
                stopPlayback()
                onCompleted()
            }
            prepare()
            start()
        }
        mediaPlayer = mp
    }.onFailure {
        stopPlayback()
    }

    fun stopPlayback() {
        val mp = mediaPlayer ?: return
        mediaPlayer = null
        runCatching {
            if (mp.isPlaying) mp.stop()
        }
        runCatching { mp.release() }
    }

    fun release() {
        stopRecording()
        stopPlayback()
    }
}
