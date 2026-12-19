package uy.fm93.radio.ui

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.ChatBubble
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.PrivacyTip
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.SignalCellularAlt
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import uy.fm93.radio.BuildConfig
import uy.fm93.radio.Config
import uy.fm93.radio.RadioState
import uy.fm93.radio.Schedule
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.format.TextStyle
import java.time.temporal.TemporalAdjusters
import java.util.Locale

// ───────────────────────── Inicio ─────────────────────────

@Composable
fun HomeScreen(
    radio: RadioState,
    onOpenPlayer: () -> Unit,
    onSchedule: () -> Unit,
    onMore: () -> Unit,
) {
    val context = LocalContext.current
    val now = rememberNow()
    val current = Schedule.current(now, LocalDate.now().dayOfWeek)

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp),
    ) {
        LogoWide(76.dp)

        Column(
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .background(BrandPurple)
                .clickable(onClickLabel = "Abrir el reproductor") { onOpenPlayer() }
                .padding(20.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                LiveBadge()
                T("Ahora en ${Config.STATION_NAME}", 13, color = Muted)
            }
            Spacer(Modifier.height(18.dp))
            T(current?.name ?: Config.STATION_NAME, 30, FontWeight.Bold)
            Spacer(Modifier.height(4.dp))
            T(
                current?.let { "${it.start.hm()} a ${it.end.hmEnd()} · ${it.description}" }
                    ?: "Música en vivo las 24 horas",
                15, color = Muted,
            )
            Spacer(Modifier.height(24.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Bottom) {
                Equalizer(playing = radio.isPlaying)
                PlayButton(radio, 76.dp)
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Shortcut(Icons.Rounded.CalendarMonth, "Programas", Modifier.weight(1f), onSchedule)
            Shortcut(Icons.Rounded.Share, "Compartir", Modifier.weight(1f)) { shareApp(context) }
            Shortcut(Icons.Rounded.ChatBubble, "Contacto", Modifier.weight(1f), onMore)
        }

        val upcoming = Schedule.next(now, LocalDate.now().dayOfWeek, 2)
        if (upcoming.isNotEmpty()) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                T("A continuación", 20, FontWeight.SemiBold)
                TextButton(onClick = onSchedule) { Text("Ver todo", color = Green, fontWeight = FontWeight.SemiBold) }
            }
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                upcoming.forEach { ProgramRow(it) }
            }
        }
    }
}

@Composable
private fun Equalizer(playing: Boolean) {
    val resting = listOf(22, 38, 16, 44, 28, 34, 18)
    val transition = rememberInfiniteTransition(label = "ecualizador")
    Row(Modifier.height(44.dp), horizontalArrangement = Arrangement.spacedBy(5.dp), verticalAlignment = Alignment.Bottom) {
        resting.forEachIndexed { i, h ->
            val level by transition.animateFloat(
                initialValue = 0.35f,
                targetValue = 1f,
                animationSpec = infiniteRepeatable(tween(450 + i * 90, easing = FastOutSlowInEasing), RepeatMode.Reverse),
                label = "barra$i",
            )
            val barHeight = if (playing) (44f * level).dp else h.dp
            Box(Modifier.width(6.dp).height(barHeight).clip(RoundedCornerShape(3.dp)).background(Green))
        }
    }
}

@Composable
private fun Shortcut(icon: ImageVector, label: String, modifier: Modifier, onClick: () -> Unit) {
    Column(
        modifier
            .height(84.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(Surface1)
            .clickable(role = Role.Button, onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Icon(icon, contentDescription = null, tint = Green)
        Spacer(Modifier.height(8.dp))
        T(label, 13, FontWeight.Medium)
    }
}

// ───────────────────────── Programación ─────────────────────────

@Composable
fun ScheduleScreen() {
    val today = LocalDate.now()
    val monday = today.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
    val days = (0L..6L).map { monday.plusDays(it) }
    var selected by rememberSaveable { mutableStateOf(today.dayOfWeek.value) }
    val now = rememberNow()
    val current = Schedule.current(now, today.dayOfWeek)
    val es = Locale.forLanguageTag("es")

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Bottom) {
            T("Programación", 32, FontWeight.Bold)
            T(today.month.getDisplayName(TextStyle.FULL, es).replaceFirstChar { it.uppercase() }, 14, color = Muted)
        }

        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            days.forEach { date ->
                val on = date.dayOfWeek.value == selected
                val name = date.dayOfWeek.getDisplayName(TextStyle.SHORT, es).replaceFirstChar { it.uppercase() }
                Column(
                    Modifier
                        .width(44.dp)
                        .height(64.dp)
                        .clip(RoundedCornerShape(22.dp))
                        .background(if (on) Green else Surface1)
                        .clickable(role = Role.Button) { selected = date.dayOfWeek.value }
                        .semantics { contentDescription = "$name ${date.dayOfMonth}" },
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    T(name, 12, FontWeight.Medium, if (on) OnGreen else Muted)
                    Spacer(Modifier.height(4.dp))
                    T(date.dayOfMonth.toString(), 17, FontWeight.SemiBold, if (on) OnGreen else TextMain)
                }
            }
        }

        val isToday = selected == today.dayOfWeek.value
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Schedule.forDay(DayOfWeek.of(selected)).forEach { p ->
                ProgramRow(p, highlighted = isToday && p == current)
            }
        }
    }
}

// ───────────────────────── Más ─────────────────────────

@Composable
fun MoreScreen(radio: RadioState) {
    val context = LocalContext.current
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp),
    ) {
        T("Más", 32, FontWeight.Bold)

        val hasContact = Config.WHATSAPP_NUMBER.isNotBlank() || Config.CONTACT_EMAIL.isNotBlank() || Config.WEBSITE_URL.isNotBlank() || Config.INSTAGRAM_URL.isNotBlank()
        if (hasContact) {
            Column {
                T("Contacto", 18, FontWeight.SemiBold)
                Spacer(Modifier.height(10.dp))
                ListGroup {
                    if (Config.WHATSAPP_NUMBER.isNotBlank()) {
                        ListRow(Icons.Rounded.ChatBubble, "Hablar por WhatsApp") {
                            openUri(context, "https://wa.me/${Config.WHATSAPP_NUMBER}")
                        }
                    }
                    if (Config.CONTACT_EMAIL.isNotBlank()) {
                        ListRow(Icons.Rounded.Email, "Enviar un correo") {
                            openUri(context, "mailto:${Config.CONTACT_EMAIL}", android.content.Intent.ACTION_SENDTO)
                        }
                    }
                    if (Config.INSTAGRAM_URL.isNotBlank()) {
                        ListRow(Icons.Rounded.Public, "Instagram") { openUri(context, Config.INSTAGRAM_URL) }
                    }
                    if (Config.WEBSITE_URL.isNotBlank()) {
                        ListRow(Icons.Rounded.Language, "Sitio web") { openUri(context, Config.WEBSITE_URL) }
                    }
                }
            }
        }

        Column {
            T("Ajustes", 18, FontWeight.SemiBold)
            Spacer(Modifier.height(10.dp))
            ListGroup {
                if (Config.STREAM_URL_DATA_SAVER.isNotBlank()) {
                    SwitchRow(
                        icon = Icons.Rounded.SignalCellularAlt,
                        title = "Ahorro de datos",
                        subtitle = "Escucha a ${Config.DATA_SAVER_KBPS} kbps en lugar de ${Config.STREAM_KBPS} kbps",
                        checked = radio.dataSaver,
                        onChange = { radio.setDataSaver(it) },
                    )
                }
                ListRow(Icons.Rounded.Share, "Compartir la app") { shareApp(context) }
                if (Config.PRIVACY_POLICY_URL.isNotBlank()) {
                    ListRow(Icons.Rounded.PrivacyTip, "Política de privacidad") { openUri(context, Config.PRIVACY_POLICY_URL) }
                }
            }
        }

        T(
            "${Config.STATION_NAME} · versión ${BuildConfig.VERSION_NAME} · compilación ${BuildConfig.BUILD_NUMBER}",
            12, color = Muted, modifier = Modifier.fillMaxWidth(), align = TextAlign.Center,
        )
    }
}

@Composable
private fun SwitchRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    checked: Boolean,
    onChange: (Boolean) -> Unit,
) {
    Row(
        Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Icon(icon, contentDescription = null, tint = Muted)
        Column(Modifier.weight(1f)) {
            T(title, 15, FontWeight.Medium)
            T(subtitle, 12, color = Muted)
        }
        Switch(
            checked = checked,
            onCheckedChange = onChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = OnGreen,
                checkedTrackColor = Green,
                uncheckedThumbColor = Muted,
                uncheckedTrackColor = Surface2,
                uncheckedBorderColor = Line,
            ),
        )
    }
}

@Composable
private fun ListGroup(content: @Composable () -> Unit) {
    Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp)).background(Surface1)) { content() }
}

@Composable
private fun ListRow(icon: ImageVector, label: String, onClick: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().height(56.dp).clickable(role = Role.Button, onClick = onClick).padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Icon(icon, contentDescription = null, tint = Muted)
        T(label, 15, FontWeight.Medium, modifier = Modifier.weight(1f))
        Icon(Icons.Rounded.ChevronRight, contentDescription = null, tint = Muted)
    }
}

// ───────────────────────── Reproductor ─────────────────────────

@Composable
fun PlayerScreen(radio: RadioState, onClose: () -> Unit) {
    val context = LocalContext.current
    val current = Schedule.current(rememberNow(), LocalDate.now().dayOfWeek)
    var menuOpen by remember { mutableStateOf(false) }

    Column(
        Modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.systemBars)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Row(Modifier.fillMaxWidth().height(56.dp), verticalAlignment = Alignment.CenterVertically) {
            RoundButton(Icons.Rounded.KeyboardArrowDown, "Cerrar el reproductor", 44, onClose)
            T("Escuchando ${Config.STATION_NAME}", 14, FontWeight.SemiBold, Muted, Modifier.weight(1f), TextAlign.Center)
            Spacer(Modifier.width(44.dp))
        }

        Spacer(Modifier.height(16.dp))
        LogoTile(300.dp, 32.dp)

        Spacer(Modifier.height(28.dp))
        LiveBadge()
        Spacer(Modifier.height(12.dp))
        T(current?.name ?: Config.STATION_NAME, 28, FontWeight.Bold, align = TextAlign.Center)
        Spacer(Modifier.height(4.dp))
        T(
            current?.let { "${it.start.hm()} a ${it.end.hmEnd()} · ${it.description}" } ?: "Música en vivo las 24 horas",
            15, color = Muted, align = TextAlign.Center,
        )

        Spacer(Modifier.height(28.dp))
        Row(Modifier.fillMaxWidth().padding(horizontal = 8.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Box {
                RoundButton(Icons.Rounded.Bedtime, "Temporizador de apagado", 56) { menuOpen = true }
                DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                    listOf(0 to "Sin temporizador", 15 to "Apagar en 15 minutos", 30 to "Apagar en 30 minutos", 60 to "Apagar en 60 minutos")
                        .forEach { (minutes, label) ->
                            DropdownMenuItem(text = { Text(label) }, onClick = { radio.setSleep(minutes); menuOpen = false })
                        }
                }
            }
            PlayButton(radio, 96.dp)
            RoundButton(Icons.Rounded.Share, "Compartir la app", 56) { shareApp(context) }
        }

        if (radio.sleepMinutes > 0) {
            Spacer(Modifier.height(12.dp))
            T("Se apagará en ${radio.sleepMinutes} minutos", 13, color = Muted)
        }

        if (Config.WHATSAPP_NUMBER.isNotBlank()) {
            Spacer(Modifier.height(32.dp))
            Row(
                Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .clip(CircleShape)
                    .background(Surface1)
                    .clickable(role = Role.Button) { openUri(context, "https://wa.me/${Config.WHATSAPP_NUMBER}") },
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(Icons.Rounded.ChatBubble, contentDescription = null, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(8.dp))
                T("Hablar con la radio", 15, FontWeight.SemiBold)
            }
        }
        Spacer(Modifier.height(24.dp))
    }
}

@Composable
private fun RoundButton(icon: ImageVector, description: String, size: Int, onClick: () -> Unit) {
    Box(
        Modifier
            .size(size.dp)
            .clip(CircleShape)
            .background(Surface1)
            .clickable(role = Role.Button, onClick = onClick)
            .semantics { contentDescription = description },
        contentAlignment = Alignment.Center,
    ) {
        Icon(icon, contentDescription = null, tint = TextMain)
    }
}
