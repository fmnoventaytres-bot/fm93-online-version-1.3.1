package uy.fm93.radio

import android.content.ComponentName
import android.content.Context
import android.os.Bundle
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.core.content.ContextCompat
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.Player
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import com.google.common.util.concurrent.ListenableFuture

/** Puente entre la interfaz y el servicio de reproducción. */
class RadioState(private val context: Context) {

    var isPlaying by mutableStateOf(false)
        private set
    var isBuffering by mutableStateOf(false)
        private set

    /** Minutos del temporizador de apagado; 0 = desactivado. */
    var sleepMinutes by mutableIntStateOf(0)
        private set

    /** Si está activo, se usa el streaming de menor calidad (menos consumo de datos). */
    var dataSaver by mutableStateOf(prefs().getBoolean(KEY_SAVER, false))
        private set

    /** Verdadero mientras suena o está cargando (el botón muestra «pausar»). */
    val active: Boolean get() = isPlaying || isBuffering

    private var controller: MediaController? = null
    private var future: ListenableFuture<MediaController>? = null

    private val listener = object : Player.Listener {
        override fun onIsPlayingChanged(isPlaying: Boolean) {
            this@RadioState.isPlaying = isPlaying
        }

        override fun onPlaybackStateChanged(playbackState: Int) {
            isBuffering = playbackState == Player.STATE_BUFFERING
        }
    }

    fun connect() {
        if (future != null) return
        val token = SessionToken(context, ComponentName(context, RadioService::class.java))
        val f = MediaController.Builder(context, token).buildAsync()
        future = f
        f.addListener({
            val c = runCatching { f.get() }.getOrNull() ?: return@addListener
            controller = c
            c.addListener(listener)
            isPlaying = c.isPlaying
            isBuffering = c.playbackState == Player.STATE_BUFFERING
        }, ContextCompat.getMainExecutor(context))
    }

    fun disconnect() {
        controller?.removeListener(listener)
        future?.let { MediaController.releaseFuture(it) }
        controller = null
        future = null
    }

    fun toggle() {
        val c = controller ?: return
        if (active) {
            c.pause()
            setSleep(0)
        } else {
            start(c)
        }
    }

    /** Cambia la calidad. Si la radio está sonando, se reinicia con la nueva calidad. */
    fun setDataSaver(on: Boolean) {
        dataSaver = on
        prefs().edit().putBoolean(KEY_SAVER, on).apply()
        val c = controller ?: return
        if (active) start(c)
    }

    // En una transmisión en vivo se vuelve a cargar para retomar desde el aire actual.
    private fun start(c: MediaController) {
        c.setMediaItem(liveItem())
        c.prepare()
        c.play()
    }

    private fun prefs() = context.getSharedPreferences("ajustes", Context.MODE_PRIVATE)

    fun setSleep(minutes: Int) {
        val c = controller ?: return
        c.sendCustomCommand(
            RadioService.SLEEP_COMMAND,
            Bundle().apply { putInt(RadioService.EXTRA_MINUTES, minutes) },
        )
        sleepMinutes = minutes
    }

    private fun liveItem(): MediaItem {
        val saver = dataSaver && Config.STREAM_URL_DATA_SAVER.isNotBlank()
        return MediaItem.Builder()
            .setMediaId(if (saver) "live-saver" else "live")
            .setUri(if (saver) Config.STREAM_URL_DATA_SAVER else Config.STREAM_URL)
            .setMediaMetadata(
                MediaMetadata.Builder()
                    .setTitle(Config.STATION_NAME)
                    .setArtist("En vivo")
                    .build()
            )
            .build()
    }

    private companion object {
        const val KEY_SAVER = "ahorro_datos"
    }
}
