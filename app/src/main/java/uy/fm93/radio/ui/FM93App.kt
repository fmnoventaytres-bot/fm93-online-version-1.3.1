package uy.fm93.radio.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.material3.Icon
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import uy.fm93.radio.RadioState

private enum class Dest(val label: String, val icon: ImageVector) {
    Home("Inicio", Icons.Rounded.Home),
    Programs("Programas", Icons.Rounded.CalendarMonth),
    More("Más", Icons.Rounded.GridView),
}

@Composable
fun FM93App(radio: RadioState) {
    var dest by rememberSaveable { mutableStateOf(Dest.Home) }
    var showPlayer by rememberSaveable { mutableStateOf(false) }

    FM93Theme {
        Box(Modifier.fillMaxSize().background(Bg)) {
            Scaffold(
                containerColor = Bg,
                contentColor = TextMain,
                bottomBar = {
                    Column {
                        if (dest != Dest.Home) MiniPlayer(radio) { showPlayer = true }
                        NavigationBar(containerColor = Bg, contentColor = TextMain) {
                            Dest.entries.forEach { d ->
                                NavigationBarItem(
                                    selected = d == dest,
                                    onClick = { dest = d },
                                    icon = { Icon(d.icon, contentDescription = null) },
                                    label = { T(d.label, 12, FontWeight.Medium, color = if (d == dest) Green else Muted) },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = Green,
                                        unselectedIconColor = Muted,
                                        indicatorColor = BrandPurple,
                                    ),
                                )
                            }
                        }
                    }
                },
            ) { padding ->
                Box(Modifier.padding(padding).fillMaxSize()) {
                    when (dest) {
                        Dest.Home -> HomeScreen(
                            radio = radio,
                            onOpenPlayer = { showPlayer = true },
                            onSchedule = { dest = Dest.Programs },
                            onMore = { dest = Dest.More },
                        )
                        Dest.Programs -> ScheduleScreen()
                        Dest.More -> MoreScreen(radio)
                    }
                }
            }

            if (showPlayer) {
                BackHandler { showPlayer = false }
                Surface(Modifier.fillMaxSize(), color = Bg, contentColor = TextMain) {
                    PlayerScreen(radio, onClose = { showPlayer = false })
                }
            }
        }
    }
}
