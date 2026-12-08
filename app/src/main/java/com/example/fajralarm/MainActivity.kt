package com.example.fajralarm

import android.Manifest
import android.app.NotificationManager
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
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
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        AlarmScheduler.schedule(this)
        setContent {
            MaterialTheme {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    Surface(Modifier.fillMaxSize()) { HomeScreen() }
                }
            }
        }
    }
}

private val TIME_FMT = DateTimeFormatter.ofPattern("HH:mm", Locale.US)
private val DATE_FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy", Locale.US)

@Composable
private fun HomeScreen() {
    val ctx = LocalContext.current

    var enabled by remember { mutableStateOf(Prefs.enabled(ctx)) }
    var offset by remember { mutableStateOf(Prefs.offsetMin(ctx)) }
    var customSound by remember { mutableStateOf(Prefs.soundUri(ctx) != null) }
    var next by remember { mutableStateOf(AlarmScheduler.nextTrigger(ctx)) }

    fun refresh() {
        AlarmScheduler.schedule(ctx)
        next = AlarmScheduler.nextTrigger(ctx)
    }

    val notifPermission = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { }

    val pickSound = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) {
            try {
                ctx.contentResolver.takePersistableUriPermission(
                    uri, Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            } catch (_: Exception) {
            }
            Prefs.setSoundUri(ctx, uri.toString())
            customSound = true
        }
    }

    val todayFajr = FajrCalculator.fajr(LocalDate.now(FajrCalculator.ZONE)).plusMinutes(offset.toLong())

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("منبه الفجر", fontSize = 28.sp)
        Text("الدار البيضاء", fontSize = 16.sp)

        Spacer(Modifier.height(8.dp))

        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("تفعيل المنبه", fontSize = 18.sp)
            Switch(
                checked = enabled,
                onCheckedChange = {
                    enabled = it
                    Prefs.setEnabled(ctx, it)
                    if (it && Build.VERSION.SDK_INT >= 33) {
                        notifPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
                    }
                    refresh()
                }
            )
        }

        Text("فجر اليوم: ${todayFajr.format(TIME_FMT)}", fontSize = 20.sp)
        if (enabled) {
            Text(
                "المنبه الجاي: ${next.format(DATE_FMT)} على ${next.format(TIME_FMT)}",
                fontSize = 16.sp
            )
        }

        Spacer(Modifier.height(8.dp))

        Text("الفرق على وقت الفجر: $offset دقيقة", fontSize = 16.sp)
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            OutlinedButton(onClick = {
                offset = (offset - 1).coerceAtLeast(-30)
                Prefs.setOffsetMin(ctx, offset)
                refresh()
            }) { Text("−") }
            OutlinedButton(onClick = {
                offset = (offset + 1).coerceAtMost(60)
                Prefs.setOffsetMin(ctx, offset)
                refresh()
            }) { Text("+") }
        }

        Spacer(Modifier.height(8.dp))

        Text(
            if (customSound) "الصوت: ملف اخترتي" else "الصوت: منبه عادي",
            fontSize = 16.sp
        )
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Button(onClick = { pickSound.launch(arrayOf("audio/*")) }) {
                Text("اختار mp3")
            }
            if (customSound) {
                OutlinedButton(onClick = {
                    Prefs.setSoundUri(ctx, null)
                    customSound = false
                }) { Text("صوت عادي") }
            }
        }

        Spacer(Modifier.height(8.dp))

        OutlinedButton(
            onClick = {
                ContextCompat.startForegroundService(ctx, Intent(ctx, AlarmService::class.java))
                ctx.startActivity(Intent(ctx, AlarmActivity::class.java))
            },
            modifier = Modifier.fillMaxWidth()
        ) { Text("جرب المنبه دابا") }

        if (Build.VERSION.SDK_INT >= 34) {
            val nm = ctx.getSystemService(NotificationManager::class.java)
            if (!nm.canUseFullScreenIntent()) {
                Text(
                    "باش المنبه يطلع على الشاشة وهي مقفلة، خاصك تعطي الصلاحية:",
                    fontSize = 14.sp
                )
                OutlinedButton(onClick = {
                    ctx.startActivity(
                        Intent(
                            Settings.ACTION_MANAGE_APP_USE_FULL_SCREEN_INTENT,
                            Uri.parse("package:${ctx.packageName}")
                        )
                    )
                }) { Text("فتح الإعدادات") }
            }
        }
    }
}
