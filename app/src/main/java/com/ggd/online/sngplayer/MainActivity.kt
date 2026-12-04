package com.ggd.online.sngplayer

import android.app.Activity
import android.content.Intent
import android.media.MediaPlayer
import android.net.Uri
import android.os.Bundle
import android.graphics.Color
import android.view.Gravity
import android.view.ViewGroup
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import java.io.File
import java.io.FileOutputStream

class MainActivity : Activity() {
    private var player: MediaPlayer? = null
    private lateinit var status: TextView
    private lateinit var playButton: Button

    companion object {
        private const val REQUEST_OPEN_SNG = 701
        private val SIGNATURE = "SNG777GD".toByteArray(Charsets.US_ASCII)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(28, 36, 28, 36)
            setBackgroundColor(Color.rgb(9, 11, 24))
        }

        val title = TextView(this).apply {
            text = "SNG PLAYER"
            textSize = 30f
            setTextColor(Color.rgb(196, 177, 255))
            gravity = Gravity.CENTER
        }
        val author = TextView(this).apply {
            text = "by 777GDONLINE"
            textSize = 14f
            setTextColor(Color.rgb(133, 210, 218))
            gravity = Gravity.CENTER
        }
        status = TextView(this).apply {
            text = "Открой файл .sng, чтобы начать"
            textSize = 16f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
            setPadding(0, 40, 0, 30)
        }

        val openButton = makeButton("ОТКРЫТЬ .SNG") {
            val intent = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
                addCategory(Intent.CATEGORY_OPENABLE)
                // .sng is a custom extension, so some Android file providers
                // classify it as application/octet-stream or do not know its MIME type.
                type = "*/*"
                putExtra(
                    Intent.EXTRA_MIME_TYPES,
                    arrayOf("*/*", "application/octet-stream", "audio/*")
                )
            }
            startActivityForResult(intent, REQUEST_OPEN_SNG)
        }
        playButton = makeButton("ВОСПРОИЗВЕСТИ") {
            togglePlayback()
        }.apply { isEnabled = false }

        root.addView(title)
        root.addView(author)
        root.addView(status)
        root.addView(openButton, buttonParams())
        root.addView(playButton, buttonParams())
        setContentView(root)
    }

    private fun buttonParams() = LinearLayout.LayoutParams(
        ViewGroup.LayoutParams.MATCH_PARENT,
        ViewGroup.LayoutParams.WRAP_CONTENT
    ).apply { topMargin = 12 }

    private fun makeButton(label: String, action: () -> Unit): Button {
        return Button(this).apply {
            text = label
            setTextColor(Color.WHITE)
            setBackgroundColor(Color.rgb(83, 61, 153))
            setOnClickListener { action() }
        }
    }

    @Deprecated("Use the system document picker result")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == REQUEST_OPEN_SNG && resultCode == RESULT_OK) {
            data?.data?.let { loadSng(it) }
        }
    }

    private fun loadSng(uri: Uri) {
        try {
            val bytes = contentResolver.openInputStream(uri)?.use { it.readBytes() }
                ?: throw IllegalArgumentException("Не удалось прочитать файл")

            if (bytes.size < 13 || !bytes.copyOfRange(0, 8).contentEquals(SIGNATURE)) {
                throw IllegalArgumentException("Это не поддерживаемый SNG-файл")
            }

            val version = (bytes[8].toInt() and 0xff) or
                ((bytes[9].toInt() and 0xff) shl 8) or
                ((bytes[10].toInt() and 0xff) shl 16) or
                ((bytes[11].toInt() and 0xff) shl 24)

            if (version != 1) {
                throw IllegalArgumentException("Неизвестная версия SNG: $version")
            }

            val mp3 = bytes.copyOfRange(12, bytes.size)
            val output = File(cacheDir, "current_track.mp3")
            FileOutputStream(output).use { it.write(mp3) }

            player?.release()
            player = MediaPlayer().apply {
                setDataSource(output.absolutePath)
                setOnPreparedListener {
                    status.text = "SNG загружен • готов к воспроизведению"
                    playButton.isEnabled = true
                    playButton.text = "ВОСПРОИЗВЕСТИ"
                }
                setOnCompletionListener {
                    playButton.text = "ВОСПРОИЗВЕСТИ"
                }
                setOnErrorListener { _, _, _ ->
                    status.text = "Не удалось воспроизвести аудио внутри SNG"
                    playButton.isEnabled = false
                    true
                }
                prepareAsync()
            }
            status.text = "Файл прочитан • версия SNG $version\nПодготавливаю аудио…"
            playButton.isEnabled = false
        } catch (e: Exception) {
            status.text = e.message ?: "Ошибка открытия файла"
            playButton.isEnabled = false
            Toast.makeText(this, status.text, Toast.LENGTH_LONG).show()
        }
    }

    private fun togglePlayback() {
        val audio = player ?: return
        if (audio.isPlaying) {
            audio.pause()
            playButton.text = "ПРОДОЛЖИТЬ"
        } else {
            audio.start()
            playButton.text = "ПАУЗА"
        }
    }

    override fun onDestroy() {
        player?.release()
        player = null
        super.onDestroy()
    }
}
