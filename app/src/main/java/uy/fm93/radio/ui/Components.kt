package uy.fm93.radio.ui

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import uy.fm93.radio.Config
import uy.fm93.radio.Program
import uy.fm93.radio.R
import uy.fm93.radio.RadioState
import uy.fm93.radio.Schedule
import java.time.LocalDate
import java.time.LocalTime

// Paleta tomada del logo: verde y violeta sobre fondo oscuro.
val Bg = Color(0xFF0E0B1A)
val Surface1 = Color(0xFF181331)
val Surface2 = Color(0xFF231C45)
val Line = Color(0xFF332A5E)
val TextMain = Color(0xFFF5F3FF)
val Muted = Color(0xFFB7B1D6)
val Green = Color(0xFF4CD33F)
val OnGreen = Color(0xFF0B1A0A)
val BrandPurple = Color(0xFF3B2A78) // violeta de la barra «ONLINE» del logo

@Composable
fun FM93Theme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = Green,
            onPrimary = OnGreen,
            background = Bg,
            onBackground = TextMain,
            surface = Bg,
            onSurface = TextMain,
        ),
        content = content,
    )
}

@Composable
fun T(
    text: String,
    size: Int,
    weight: FontWeight = FontWeight.Normal,
    color: Color = TextMain,
    modifier: Modifier = Modifier,
    align: TextAlign? = null,
    maxLines: Int = Int.MAX_VALUE,
) {
    Text(
        text = text,
        fontSize = size.sp,
        fontWeight = weight,
        color = color,
        modifier = modifier,
        textAlign = align,
        maxLines = maxLines,
        overflow = TextOverflow.Ellipsis,
    )
}

@Composable
fun rememberNow(): LocalTime {
    val now by produceState(LocalTime.now()) {
        while (true) {
            delay(30_000)
            value = LocalTime.now()
        }
    }
    return now
}

fun LocalTime.hm(): String = "%02d:%02d".format(hour, minute)
fun LocalTime.hmEnd(): String = if (this == LocalTime.MAX) "00:00" else hm()

fun shareApp(context: Context) {
    val send = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, "Escucha ${Config.STATION_NAME} en vivo: ${Config.PLAY_STORE_URL}")
    }
    runCatching { context.startActivity(Intent.createChooser(send, null)) }
}

fun openUri(context: Context, uri: String, action: String = Intent.ACTION_VIEW) {
    runCatching { context.startActivity(Intent(action, Uri.parse(uri))) }
}

/** Logo redondo (cuadrado). El parámetro [radius] se conserva por compatibilidad y no se usa. */
@Composable
fun LogoTile(size: Dp, @Suppress("UNUSED_PARAMETER") radius: Dp, modifier: Modifier = Modifier) {
    Image(
        painter = painterResource(R.drawable.logo_badge),
        contentDescription = "Logo de ${Config.STATION_NAME}",
        contentScale = ContentScale.Fit,
        modifier = modifier.size(size),
    )
}

/** Logo rectangular con la leyenda «Grandes Canciones». */
@Composable
fun LogoWide(height: Dp, modifier: Modifier = Modifier) {
    Image(
        painter = painterResource(R.drawable.logo_wide),
        contentDescription = "Logo de ${Config.STATION_NAME}",
        contentScale = ContentScale.Fit,
        modifier = modifier.height(height).aspectRatio(634f / 330f),
    )
}

@Composable
fun LiveBadge() {
    Row(
        Modifier.clip(CircleShape).background(OnGreen).padding(horizontal = 10.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.size(8.dp).clip(CircleShape).background(Green))
        Spacer(Modifier.width(6.dp))
        T("EN VIVO", 12, FontWeight.SemiBold, Green)
    }
}

/**
 * Botón de play/pausa. Con [halo] muestra un aro verde que late mientras suena la radio
 * y queda fijo y tenue cuando está en pausa. Ocupa 1,4 veces [size] para dejar lugar al aro.
 */
@Composable
fun PlayButton(radio: RadioState, size: Dp, modifier: Modifier = Modifier, halo: Boolean = true) {
    val active = radio.active
    val transition = rememberInfiniteTransition(label = "latido")
    val pulse by transition.animateFloat(
        initialValue = 1f,
        targetValue = 1.4f,
        animationSpec = infiniteRepeatable(tween(1500, easing = LinearOutSlowInEasing), RepeatMode.Restart),
        label = "escala",
    )
    val fade by transition.animateFloat(
        initialValue = 0.5f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(tween(1500, easing = LinearOutSlowInEasing), RepeatMode.Restart),
        label = "opacidad",
    )
    Box(
        modifier.size(if (halo) size * 1.4f else size),
        contentAlignment = Alignment.Center,
    ) {
        if (halo) {
            if (radio.isPlaying) {
                Box(
                    Modifier
                        .size(size)
                        .graphicsLayer { scaleX = pulse; scaleY = pulse; alpha = fade }
                        .clip(CircleShape)
                        .background(Green)
                )
            } else {
                Box(Modifier.size(size * 1.2f).clip(CircleShape).background(Green.copy(alpha = 0.22f)))
            }
        }
        Box(
            Modifier
                .size(size)
                .clip(CircleShape)
                .background(Green)
                .clickable(role = Role.Button) { radio.toggle() }
                .semantics { contentDescription = if (active) "Pausar" else "Reproducir" },
            contentAlignment = Alignment.Center,
        ) {
            if (radio.isBuffering && !radio.isPlaying) {
                CircularProgressIndicator(color = OnGreen, strokeWidth = 3.dp, modifier = Modifier.size(size * 0.45f))
            } else {
                Icon(
                    imageVector = if (active) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                    contentDescription = null,
                    tint = OnGreen,
                    modifier = Modifier.size(size * 0.58f),
                )
            }
        }
    }
}

@Composable
fun MiniPlayer(radio: RadioState, onOpen: () -> Unit) {
    val current = Schedule.current(rememberNow(), LocalDate.now().dayOfWeek)
    Row(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 8.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(Surface2)
            .clickable(onClickLabel = "Abrir el reproductor") { onOpen() }
            .padding(10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        LogoTile(52.dp, 12.dp)
        Column(Modifier.weight(1f)) {
            T("EN VIVO", 12, FontWeight.SemiBold, Green)
            T(current?.name ?: Config.STATION_NAME, 15, FontWeight.SemiBold, maxLines = 1)
        }
        PlayButton(radio, 48.dp, halo = false)
    }
}

@Composable
fun ProgramRow(program: Program, highlighted: Boolean = false) {
    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(if (highlighted) BrandPurple else Surface1)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        T(program.start.hm(), 17, FontWeight.SemiBold, modifier = Modifier.width(52.dp))
        Column(Modifier.weight(1f)) {
            if (highlighted) {
                T("AHORA", 11, FontWeight.SemiBold, Green)
                Spacer(Modifier.height(2.dp))
            }
            T(program.name, 15, FontWeight.SemiBold)
            T("${program.description} · hasta ${program.end.hmEnd()}", 13, color = Muted)
        }
    }
}
