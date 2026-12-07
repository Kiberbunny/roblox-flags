package dev.robloxflags.app

import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.clickable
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
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import dev.robloxflags.app.ui.theme.AppTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import rikka.shizuku.Shizuku

class MainActivity : ComponentActivity() {

    private val permissionListener = Shizuku.OnRequestPermissionResultListener { requestCode, grantResult ->
        if (requestCode == PERMISSION_REQUEST) {
            if (grantResult == PackageManager.PERMISSION_GRANTED) {
                ShizukuState.markReady(true)
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        ShizukuState.refresh()
        setContent {
            AppTheme {
                FlagsScreen()
            }
        }
    }

    override fun onResume() {
        super.onResume()
        ShizukuState.refresh()
        Shizuku.addRequestPermissionResultListener(permissionListener)
    }

    override fun onPause() {
        super.onPause()
        try {
            Shizuku.removeRequestPermissionResultListener(permissionListener)
        } catch (e: Exception) {
            // ignore
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FlagsScreen() {
    val context = LocalContext.current

    var rootReady by remember { mutableStateOf(false) }
    var json by remember { mutableStateOf("") }
    var newName by remember { mutableStateOf("") }
    var savedPresets by remember { mutableStateOf(FlagPrefs.load(context)) }
    var presetsOpen by remember { mutableStateOf(false) }
    var myPresetsOpen by remember { mutableStateOf(false) }
    var statusMsg by remember { mutableStateOf<String?>(null) }
    var applying by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    // TECNO/Transsion: Shizuku request kills app — show adb hint
    val isTranssion = remember { Build.BRAND.lowercase() in setOf("tecno", "infinix", "itel", "transsion") }

    LaunchedEffect(Unit) {
        rootReady = withContext(Dispatchers.IO) { RootSupport.available() }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("RBflags", fontWeight = FontWeight.SemiBold) },
                actions = {
                    IconButton(onClick = {
                        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(REPO_URL)))
                    }) {
                        Icon(
                            painter = painterResource(R.drawable.ic_github),
                            contentDescription = "Поддержать",
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Root
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp)) {
                    Text("Root", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(4.dp))
                    Text(
                        if (rootReady) "Права есть ✓" else "Нет прав.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(Modifier.height(8.dp))
                    OutlinedButton(
                        onClick = {
                            scope.launch {
                                rootReady = withContext(Dispatchers.IO) { RootSupport.request() }
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) { Text("Выдать рут") }
                }
            }

            // Shizuku
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp)) {
                    Text("Shizuku", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(4.dp))
                    Text(
                        if (ShizukuState.ready) "Разрешение есть ✓"
                        else "Нет разрешения. Подтверди в Shizuku.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    if (isTranssion && !ShizukuState.ready) {
                        Spacer(Modifier.height(8.dp))
                        Text(
                            "⚠ На Tecno/Infinix/Itel Shizuku может убить приложение. " +
                                "Используй ADB: adb shell sh /sdcard/Android/data/mo.shizuku.privileged.api/start.sh",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    OutlinedButton(
                        onClick = {
                            try {
                                if (!Shizuku.isPreV11()) {
                                    Shizuku.requestPermission(PERMISSION_REQUEST)
                                    statusMsg = "Подтверди в Shizuku, затем вернись."
                                } else {
                                    statusMsg = "Shizuku: нужен Android 11+ или root."
                                }
                            } catch (e: Exception) {
                                statusMsg = "Shizuku недоступен: ${e.message ?: "сервис не запущен"}."
                            }
                        },
                        enabled = !ShizukuState.ready,
                        modifier = Modifier.fillMaxWidth()
                    ) { Text("Запросить разрешение") }
                }
            }

            // Пресеты встроенные (шторка, по умолчанию закрыта)
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { presetsOpen = !presetsOpen }
                    ) {
                        Text("Пресеты", style = MaterialTheme.typography.titleMedium)
                        Spacer(Modifier.weight(1f))
                        Text(if (presetsOpen) "▲" else "▼", style = MaterialTheme.typography.titleMedium)
                    }
                    AnimatedVisibility(visible = presetsOpen) {
                        Column {
                            Spacer(Modifier.height(8.dp))
                            FlagsWriter.PRESETS.forEach { (name, presetJson) ->
                                OutlinedButton(
                                    onClick = {
                                        json = presetJson
                                        statusMsg = "Пресет выбран: $name"
                                    },
                                    modifier = Modifier.fillMaxWidth()
                                ) { Text(name) }
                                Spacer(Modifier.height(6.dp))
                            }
                        }
                    }
                }
            }

            // Мои пресеты
            if (savedPresets.isNotEmpty()) {
                Card(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(16.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { myPresetsOpen = !myPresetsOpen }
                        ) {
                            Text("Мои пресеты", style = MaterialTheme.typography.titleMedium)
                            Spacer(Modifier.weight(1f))
                            Text(if (myPresetsOpen) "▲" else "▼", style = MaterialTheme.typography.titleMedium)
                        }
                        AnimatedVisibility(visible = myPresetsOpen) {
                            Column {
                                Spacer(Modifier.height(8.dp))
                                savedPresets.forEach { (name, presetJson) ->
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        OutlinedButton(
                                            onClick = {
                                                json = presetJson
                                                statusMsg = "Пресет выбран: $name"
                                            },
                                            modifier = Modifier.weight(1f)
                                        ) { Text(name) }
                                        Spacer(Modifier.width(8.dp))
                                        OutlinedButton(
                                            onClick = {
                                                FlagPrefs.remove(context, name)
                                                savedPresets = FlagPrefs.load(context)
                                            }
                                        ) { Text("✕") }
                                    }
                                    Spacer(Modifier.height(6.dp))
                                }
                            }
                        }
                    }
                }
            }

            // JSON
            OutlinedTextField(
                value = json,
                onValueChange = { json = it },
                label = { Text("JSON флагов") },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(140.dp)
            )

            // Сохранить текущий
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                OutlinedTextField(
                    value = newName,
                    onValueChange = { newName = it },
                    label = { Text("Имя пресета") },
                    modifier = Modifier.weight(1f)
                )
                Spacer(Modifier.width(8.dp))
                Button(
                    onClick = {
                        if (newName.isNotBlank()) {
                            FlagPrefs.save(context, newName.trim(), json)
                            savedPresets = FlagPrefs.load(context)
                            statusMsg = "Сохранено: ${newName.trim()}"
                            newName = ""
                        }
                    }
                ) { Text("Сохранить") }
            }

            Button(
                onClick = {
                    if (applying) return@Button
                    applying = true
                    statusMsg = "Применяю…"
                    scope.launch(Dispatchers.IO) {
                        val result = FlagsWriter.apply(json)
                        withContext(Dispatchers.Main) {
                            statusMsg = when {
                                result.error != null -> "✗ ${result.error}"
                                result.written && result.restarted -> "✓ Применено. Roblox перезапущен."
                                result.written -> "✓ Записано, но Roblox не перезапущен (установлен?)."
                                else -> "✗ Не удалось записать. Нужны root/Shizuku."
                            }
                            applying = false
                        }
                    }
                },
                enabled = !applying,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(if (applying) "Применяю…" else "Применить и перезапустить Roblox")
            }

            OutlinedButton(
                onClick = {
                    json = ""
                    statusMsg = "Поле ввода очищено"
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Очистить поле ввода")
            }

            if (statusMsg != null) {
                Text(
                    text = statusMsg!!,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Text(
                text = "Файл: /data/local/tmp/ClientAppSettings.json. " +
                    "Roblox чтит только allowlist флагов; ToS — серая зона.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Text(
                text = "Автор: Kiberbunny · $REPO_URL",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

private const val PERMISSION_REQUEST = 1001
private const val REPO_URL = "https://github.com/Kiberbunny/roblox-flags"