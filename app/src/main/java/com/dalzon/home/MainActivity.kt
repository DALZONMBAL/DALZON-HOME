package com.dalzon.home

import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.drawable.Drawable
import android.os.Build
import android.os.Bundle
import android.widget.ImageView
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val BackgroundTop = Color(0xFF10253B)
private val BackgroundBottom = Color(0xFF050B14)
private val SurfaceGlass = Color(0xFF14263A)
private val Accent = Color(0xFF63E3EA)
private val AccentBlue = Color(0xFF5598FF)
private val TextMuted = Color(0xFF91A7BC)

data class LaunchableApp(val label: String, val packageName: String, val icon: Drawable)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent { DalzonHomeTheme { HomeScreen() } }
    }
}

@Composable
private fun DalzonHomeTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = Accent, secondary = AccentBlue, background = BackgroundBottom,
            surface = SurfaceGlass, onPrimary = Color(0xFF06131D),
            onBackground = Color.White, onSurface = Color.White
        ),
        content = content
    )
}

@Composable
private fun HomeScreen() {
    val context = LocalContext.current
    val packageManager = context.packageManager
    var apps by remember { mutableStateOf(emptyList<LaunchableApp>()) }
    var query by remember { mutableStateOf("") }
    var showAll by remember { mutableStateOf(false) }
    var clock by remember { mutableStateOf(Date()) }

    fun loadApps() {
        val intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        val resolved = if (Build.VERSION.SDK_INT >= 33) {
            packageManager.queryIntentActivities(intent, PackageManager.ResolveInfoFlags.of(0))
        } else {
            @Suppress("DEPRECATION")
            packageManager.queryIntentActivities(intent, 0)
        }
        apps = resolved.mapNotNull { info ->
            val activityInfo = info.activityInfo ?: return@mapNotNull null
            LaunchableApp(info.loadLabel(packageManager).toString(), activityInfo.packageName, info.loadIcon(packageManager))
        }.distinctBy { it.packageName }.sortedBy { it.label.lowercase(Locale.getDefault()) }
    }

    LaunchedEffect(Unit) {
        loadApps()
        while (true) {
            clock = Date()
            delay(30_000)
        }
    }

    val visibleApps = apps.filter { it.label.contains(query, ignoreCase = true) }
    val shownApps = if (showAll || query.isNotEmpty()) visibleApps else visibleApps.take(8)
    val dateText = remember(clock) {
        SimpleDateFormat("EEEE, d MMMM yyyy", Locale.getDefault()).format(clock).replaceFirstChar { it.uppercase() }
    }
    val timeText = remember(clock) { SimpleDateFormat("HH:mm", Locale.getDefault()).format(clock) }
    val greeting = remember(clock) {
        val hour = SimpleDateFormat("H", Locale.getDefault()).format(clock).toIntOrNull() ?: 12
        when (hour) { in 5..11 -> "BONJOUR"; in 12..17 -> "BON APRÈS-MIDI"; else -> "BONSOIR" }
    }

    Box(
        Modifier.fillMaxSize().background(
            Brush.verticalGradient(listOf(BackgroundTop, Color(0xFF0B1929), BackgroundBottom))
        )
    ) {
        Box(
            Modifier.align(Alignment.TopEnd).padding(top = 90.dp, end = (-90).dp)
                .size(230.dp).clip(CircleShape)
                .background(Brush.radialGradient(listOf(AccentBlue.copy(alpha = 0.13f), Color.Transparent)))
        )
        Column(
            Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding().padding(horizontal = 20.dp)
        ) {
            Row(
                Modifier.fillMaxWidth().padding(top = 15.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        Modifier.size(42.dp).clip(RoundedCornerShape(14.dp))
                            .background(Brush.linearGradient(listOf(Accent, AccentBlue))),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("D", color = Color(0xFF071521), fontSize = 25.sp, fontWeight = FontWeight.Black)
                    }
                    Spacer(Modifier.width(11.dp))
                    Column(verticalArrangement = Arrangement.spacedBy((-2).dp)) {
                        Text("DALZON", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 3.sp)
                        Text("HOME", color = Accent, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 4.sp)
                    }
                }
                Surface(
                    color = Color.White.copy(alpha = 0.07f), shape = CircleShape,
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.07f))
                ) {
                    Row(Modifier.padding(horizontal = 12.dp, vertical = 9.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Wifi, contentDescription = "Réseau", tint = Accent, modifier = Modifier.size(14.dp))
                        Spacer(Modifier.width(7.dp))
                        Text("CONNECTED", color = TextMuted, fontSize = 9.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 1.sp)
                    }
                }
            }

            Spacer(Modifier.height(27.dp))
            Surface(
                modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(28.dp),
                color = Color.White.copy(alpha = 0.055f),
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.09f))
            ) {
                Box {
                    Box(
                        Modifier.align(Alignment.CenterEnd).size(160.dp).clip(CircleShape)
                            .background(Brush.radialGradient(listOf(Accent.copy(alpha = 0.16f), Color.Transparent)))
                    )
                    Column(Modifier.padding(horizontal = 22.dp, vertical = 20.dp)) {
                        Text(greeting, color = Accent, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.5.sp)
                        Spacer(Modifier.height(4.dp))
                        Text(timeText, color = Color.White, fontSize = 66.sp, fontWeight = FontWeight.Light, letterSpacing = (-3).sp)
                        Text(dateText, color = TextMuted, fontSize = 13.sp)
                        Spacer(Modifier.height(18.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(Modifier.size(6.dp).clip(CircleShape).background(Accent))
                            Spacer(Modifier.width(8.dp))
                            Text("YOUR DAY. YOUR SPACE.", color = Color.White.copy(alpha = 0.72f), fontSize = 9.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 1.8.sp)
                        }
                    }
                }
            }

            Spacer(Modifier.height(18.dp))
            Surface(
                modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(18.dp),
                color = Color.White.copy(alpha = 0.075f),
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.07f))
            ) {
                Row(Modifier.height(56.dp).padding(horizontal = 16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Search, contentDescription = null, tint = Accent, modifier = Modifier.size(21.dp))
                    Spacer(Modifier.width(12.dp))
                    Box(Modifier.weight(1f)) {
                        if (query.isEmpty()) Text("Rechercher une application", color = TextMuted, fontSize = 13.sp)
                        BasicTextField(
                            value = query, onValueChange = { query = it; showAll = true },
                            singleLine = true, textStyle = TextStyle(color = Color.White, fontSize = 14.sp),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    AnimatedVisibility(visible = query.isNotEmpty(), enter = fadeIn(), exit = fadeOut()) {
                        Icon(Icons.Default.Close, contentDescription = "Effacer", tint = TextMuted,
                            modifier = Modifier.size(20.dp).clickable { query = "" })
                    }
                }
            }

            Spacer(Modifier.height(22.dp))
            Row(
                Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text(
                        if (query.isNotEmpty()) "RÉSULTATS" else if (showAll) "APPLICATIONS" else "VOS APPLICATIONS",
                        color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.8.sp
                    )
                    Text("${visibleApps.size} applications disponibles", color = TextMuted, fontSize = 10.sp)
                }
                Text(if (showAll || query.isNotEmpty()) "AFFICHER" else "RAPIDE",
                    color = Accent, fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.4.sp)
            }

            Spacer(Modifier.height(14.dp))
            if (shownApps.isEmpty()) {
                Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Default.Apps, contentDescription = null, tint = TextMuted, modifier = Modifier.size(34.dp))
                        Spacer(Modifier.height(10.dp))
                        Text(if (query.isEmpty()) "Aucune application détectée" else "Aucun résultat", color = TextMuted, fontSize = 13.sp)
                    }
                }
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(4), modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(bottom = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(9.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    items(shownApps, key = { it.packageName }) { app ->
                        AppTile(app) { packageManager.getLaunchIntentForPackage(app.packageName)?.let(context::startActivity) }
                    }
                }
            }

            Surface(
                modifier = Modifier.fillMaxWidth().padding(bottom = 9.dp),
                shape = RoundedCornerShape(23.dp), color = Color(0xFF182B40).copy(alpha = 0.94f),
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.09f))
            ) {
                Row(
                    Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly, verticalAlignment = Alignment.CenterVertically
                ) {
                    DockAction(Icons.Default.Apps, if (showAll) "ACCUEIL" else "APPLICATIONS", showAll) {
                        showAll = !showAll
                        query = ""
                    }
                    DockAction(Icons.Default.Settings, "RÉGLAGES", false) {
                        context.startActivity(Intent(android.provider.Settings.ACTION_SETTINGS))
                    }
                }
            }
            Text(
                "DALZON HOME  •  A NEW WAY TO EXPERIENCE YOUR PHONE",
                color = TextMuted.copy(alpha = 0.58f), fontSize = 8.sp, letterSpacing = 1.1.sp,
                textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth().padding(bottom = 7.dp)
            )
        }
    }
}

@Composable
private fun AppTile(app: LaunchableApp, onClick: () -> Unit) {
    Column(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp)).clickable(onClick = onClick).padding(vertical = 5.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            Modifier.size(61.dp).clip(RoundedCornerShape(20.dp))
                .background(Brush.linearGradient(listOf(Color.White.copy(alpha = 0.105f), Color.White.copy(alpha = 0.035f))))
                .padding(7.dp),
            contentAlignment = Alignment.Center
        ) {
            AndroidView(
                factory = { ImageView(it).apply { scaleType = ImageView.ScaleType.FIT_CENTER; setImageDrawable(app.icon) } },
                update = { it.setImageDrawable(app.icon) }, modifier = Modifier.fillMaxSize()
            )
        }
        Spacer(Modifier.height(7.dp))
        Text(app.label, color = Color.White.copy(alpha = 0.92f), fontSize = 10.sp,
            maxLines = 1, textAlign = TextAlign.Center, fontWeight = FontWeight.Medium)
    }
}

@Composable
private fun DockAction(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier.clip(RoundedCornerShape(16.dp)).clickable(onClick = onClick)
            .background(if (selected) Accent.copy(alpha = 0.13f) else Color.Transparent)
            .padding(horizontal = 20.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center
    ) {
        Icon(icon, contentDescription = null, tint = Accent, modifier = Modifier.size(19.dp))
        Spacer(Modifier.width(9.dp))
        Text(label, color = Color.White, fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.8.sp)
    }
}
