package com.navlite

import android.Manifest
import android.content.ComponentName
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Navigation
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.navlite.model.NavigationData
import com.navlite.notification.WatchNotificationHelper

class MainActivity : ComponentActivity() {
    private val permissionLauncher = registerForActivityResult(ActivityResultContracts.RequestPermission()) { }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (Build.VERSION.SDK_INT >= 33 && ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
        setContent { NavLiteApp(onOpenListenerSettings = { startActivity(Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS)) }, onTest = { sendTestNotification() }) }
    }

    override fun onResume() { super.onResume() }

    private fun sendTestNotification() {
        WatchNotificationHelper.post(this, NavigationData("Belok kanan", "↱", "200 m", "Tes NavLite", "Tes NavLite"))
    }
}

@Composable
private fun NavLiteApp(onOpenListenerSettings: () -> Unit, onTest: () -> Unit) {
    val context = LocalContext.current
    var refresh by remember { mutableStateOf(0) }
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) refresh++
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }
    val enabled = remember(refresh) { isListenerEnabled(context) }
    val prefs = context.getSharedPreferences("navlite", android.content.Context.MODE_PRIVATE)
    val instruction = prefs.getString("last_instruction", "Belum ada navigasi") ?: "Belum ada navigasi"
    val distance = prefs.getString("last_distance", "") ?: ""
    val road = prefs.getString("last_road", "") ?: ""

    MaterialTheme(colorScheme = lightColorScheme(primary = Color(0xFF166534), secondary = Color(0xFF15803D), background = Color(0xFFF6F8F6))) {
        Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
            Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(color = Color(0xFF166534), shape = MaterialTheme.shapes.large) {
                        androidx.compose.material3.Icon(Icons.Default.Navigation, contentDescription = null, tint = Color.White, modifier = Modifier.padding(12.dp))
                    }
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text("NavLite", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                        Text("Navigasi Google Maps ke smartwatch", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                    }
                }
                Card(colors = CardDefaults.cardColors(containerColor = Color.White)) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("STATUS APLIKASI", style = MaterialTheme.typography.labelMedium, color = Color.Gray, fontWeight = FontWeight.Bold)
                        StatusLine("Akses notifikasi", if (enabled) "Aktif" else "Belum diaktifkan", enabled)
                        StatusLine("Sumber", "Google Maps")
                        StatusLine("Smartwatch", "Redmi Watch 5 Lite via Mi Fitness")
                    }
                }
                if (!enabled) {
                    Card(colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF4D6))) {
                        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("Aktifkan akses notifikasi", fontWeight = FontWeight.Bold)
                            Text("Pilih NavLite pada halaman Notification Access Android. NavLite hanya memproses notifikasi Google Maps.")
                            Button(onClick = onOpenListenerSettings, modifier = Modifier.fillMaxWidth()) { Text("Buka pengaturan akses") }
                        }
                    }
                }
                Card(colors = CardDefaults.cardColors(containerColor = Color.White)) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("NAVIGASI TERAKHIR", style = MaterialTheme.typography.labelMedium, color = Color.Gray, fontWeight = FontWeight.Bold)
                        Text(instruction, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                        if (distance.isNotBlank()) Text(distance, style = MaterialTheme.typography.headlineMedium, color = Color(0xFF166534), fontWeight = FontWeight.Bold)
                        if (road.isNotBlank()) Text(road, color = Color.Gray)
                        Text("Informasi ini muncul setelah Google Maps mengirim notifikasi yang dikenali.", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                    }
                }
                Button(onClick = onTest, modifier = Modifier.fillMaxWidth()) {
                    androidx.compose.material3.Icon(Icons.Default.NotificationsActive, contentDescription = null)
                    Spacer(Modifier.width(8.dp)); Text("Kirim notifikasi tes ke jam")
                }
                OutlinedButton(onClick = onOpenListenerSettings, modifier = Modifier.fillMaxWidth()) {
                    androidx.compose.material3.Icon(Icons.Default.Settings, contentDescription = null)
                    Spacer(Modifier.width(8.dp)); Text("Pengaturan akses notifikasi")
                }
                Card(colors = CardDefaults.cardColors(containerColor = Color(0xFFEAF4EC))) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("Pengaturan Mi Fitness", fontWeight = FontWeight.Bold)
                        Text("Pastikan notifikasi aplikasi NavLite diizinkan pada Mi Fitness. Hubungkan jam ke HP, lalu aktifkan notifikasi aplikasi NavLite.", style = MaterialTheme.typography.bodySmall)
                    }
                }
                Text("NavLite 0.1.0 • Gratis • Pemrosesan lokal", color = Color.Gray, style = MaterialTheme.typography.labelSmall)
            }
        }
    }
}

@Composable
private fun StatusLine(label: String, value: String, good: Boolean = true) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        Text(label, color = Color.DarkGray)
        Text(value, color = if (good) Color(0xFF166534) else Color(0xFFB45309), fontWeight = FontWeight.SemiBold)
    }
}

private fun isListenerEnabled(context: android.content.Context): Boolean {
    val enabled = Settings.Secure.getString(context.contentResolver, "enabled_notification_listeners") ?: return false
    val component = ComponentName(context, "com.navlite.service.MapsListenerService")
    return enabled.split(":").any { ComponentName.unflattenFromString(it) == component }
}
