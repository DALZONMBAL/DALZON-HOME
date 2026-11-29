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

private val Night = Color(0xFF07111F)
private val Panel = Color(0xFF101F32)
private val Cyan = Color(0xFF54D8E8)
private val Muted = Color(0xFF91A7BC)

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
        colorScheme = darkColorScheme(primary = Cyan, background = Night, surface = Panel),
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
    val shownApps = if (showAll || query.isNotEmpty()) visibleApps else visibleApps.take(4)
    val dateText = remember(clock) {
        SimpleDateFormat("EEEE, d MMMM", Locale.getDefault()).format(clock).replaceFirstChar { it.uppercase() }
    }
    val timeText = remember(clock) { SimpleDateFormat("HH:mm", Locale.getDefault()).format(clock) }

    Box(
        Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color(0xFF10243A), Night, Color(0xFF050B13))))
    ) {
        Column(
            Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding().padding(horizontal = 22.dp)
        ) {
            Row(
                Modifier.fillMaxWidth().padding(top = 18.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("DALZON", color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 4.sp)
                    Text("HOME", color = Cyan, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 5.sp)
                }
                Surface(color = Color.White.copy(alpha = 0.07f), shape = CircleShape) {
                    Row(Modifier.padding(horizontal = 12.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Wifi, contentDescription = "Réseau", tint = Cyan, modifier = Modifier.size(15.dp))
                        Spacer(Modifier.width(7.dp))
                        Text("YOUR SPACE", color = Muted, fontSize = 9.sp, letterSpacing = 1.sp)
                    }
                }
            }

            Spacer(Modifier.height(42.dp))
            Text(timeText, color = Color.White, fontSize = 68.sp, fontWeight = FontWeight.Light, letterSpacing = (-3).sp)
            Text(dateText, color = Muted, fontSize = 14.sp)
            Spacer(Modifier.height(26.dp))

            Surface(color = Color.White.copy(alpha = 0.07f), shape = RoundedCornerShape(22.dp), modifier = Modifier.fillMaxWidth()) {
                Row(Modifier.padding(horizontal = 16.dp, vertical = 15.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Search, contentDescription = null, tint = Cyan)
                    Spacer(Modifier.width(12.dp))
                    BasicTextField(
                        value = query,
                        onValueChange = { query = it; showAll = true },
                        singleLine = true,
                        textStyle = TextStyle(color = Color.White, fontSize = 14.sp),
                        modifier = Modifier.weight(1f),
                        decorationBox = { inner ->
                            Box {
                                if (query.isEmpty()) Text("Rechercher une application...", color = Muted, fontSize = 14.sp)
                                inner()
                            }
                        }
                    )
                }
            }

            Spacer(Modifier.height(28.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text(if (showAll || query.isNotEmpty()) "APPLICATIONS" else "ACCÈS RAPIDE", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
                Text("${visibleApps.size} apps", color = Muted, fontSize = 11.sp)
            }
            Spacer(Modifier.height(16.dp))

            LazyVerticalGrid(
                columns = GridCells.Fixed(4),
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(bottom = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                items(shownApps, key = { it.packageName }) { app ->
                    AppTile(app) {
                        packageManager.getLaunchIntentForPackage(app.packageName)?.let(context::startActivity)
                    }
                }
            }

            Row(Modifier.fillMaxWidth().padding(bottom = 18.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                NavigationTile(
                    modifier = Modifier.weight(1f),
                    icon = Icons.Default.Apps,
                    label = if (showAll) "ACCUEIL" else "TOUTES LES APPS",
                    selected = showAll
                ) {
                    showAll = !showAll
                    query = ""
                }
                NavigationTile(
                    modifier = Modifier.weight(1f),
                    icon = Icons.Default.Settings,
                    label = "PARAMÈTRES",
                    selected = false
                ) {
                    context.startActivity(Intent(android.provider.Settings.ACTION_SETTINGS))
                }
            }
            Text(
                "A NEW WAY TO EXPERIENCE YOUR PHONE",
                color = Muted.copy(alpha = 0.65f),
                fontSize = 8.sp,
                letterSpacing = 2.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth().padding(bottom = 10.dp)
            )
        }
    }
}

@Composable
private fun AppTile(app: LaunchableApp, onClick: () -> Unit) {
    Column(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).clickable(onClick = onClick).padding(vertical = 5.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        AndroidView(
            factory = { ImageView(it).apply { scaleType = ImageView.ScaleType.FIT_CENTER; setImageDrawable(app.icon) } },
            update = { it.setImageDrawable(app.icon) },
            modifier = Modifier.size(48.dp)
        )
        Spacer(Modifier.height(8.dp))
        Text(app.label, color = Color.White, fontSize = 10.sp, maxLines = 1, textAlign = TextAlign.Center)
    }
}

@Composable
private fun NavigationTile(
    modifier: Modifier = Modifier,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        modifier = modifier.height(58.dp).clickable(onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        color = if (selected) Cyan.copy(alpha = 0.16f) else Panel.copy(alpha = 0.85f),
        border = BorderStroke(1.dp, if (selected) Cyan.copy(alpha = 0.55f) else Color.White.copy(alpha = 0.06f))
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
            Icon(icon, contentDescription = null, tint = Cyan, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
            Text(label, color = Color.White, fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.5.sp)
        }
    }
}
