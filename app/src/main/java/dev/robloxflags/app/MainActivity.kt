package dev.robloxflags.app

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
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import dev.robloxflags.app.ui.theme.AppTheme
import rikka.shizuku.Shizuku

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            AppTheme {
                FlagsScreen()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FlagsScreen() {
    val context = LocalContext.current

    var rootReady by remember { mutableStateOf(RootSupport.available()) }
    var shizukuReady by remember { mutableStateOf(ShizukuSupport.available()) }
    var json by remember { mutableStateOf("") }
    var newName by remember { mutableStateOf("") }
    var savedPresets by remember { mutableStateOf(FlagPrefs.load(context)) }
    var availableStock by remember {
        mutableStateOf(FlagsWriter.PRESETS.filterNot { it.first in FlagPrefs.deletedStock(context) })
    }
    var presetsOpen by remember { mutableStateOf(false) }
    var statusMsg by remember { mutableStateOf<String?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(title = { Text("Roblox Flags", fontWeight = FontWeight.SemiBold) })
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
                        onClick = { rootReady = RootSupport.request() },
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
                        if (shizukuReady) "Разрешение есть ✓"
                        else "Нет разрешения. Подтверди в Shizuku.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(Modifier.height(8.dp))
                    OutlinedButton(
                        onClick = {
                            if (!Shizuku.isPreV11()) {
                                Shizuku.requestPermission(PERMISSION_REQUEST)
                                statusMsg = "Подтверди в Shizuku, затем вернись."
                            } else {
                                statusMsg = "Shizuku: нужен Android 11+ или root."
                            }
                        },
                        enabled = !shizukuReady,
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
                            availableStock.forEach { (name, presetJson) ->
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
                                            FlagPrefs.deleteStock(context, name)
                                            availableStock = FlagsWriter.PRESETS.filterNot {
                                                it.first in FlagPrefs.deletedStock(context)
                                            }
                                            statusMsg = "Удалён: $name (можно вернуть в настройках)"
                                        }
                                    ) { Text("✕") }
                                }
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
                        Text("Мои пресеты", style = MaterialTheme.typography.titleMedium)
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

            // Настройки
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp)) {
                    Text("Настройки", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(8.dp))
                    OutlinedButton(
                        onClick = {
                            FlagPrefs.restoreDefaults(context)
                            availableStock = FlagsWriter.PRESETS
                            statusMsg = "Стоковые пресеты восстановлены"
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) { Text("Вернуть стоковые пресеты") }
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
                    val ok = FlagsWriter.apply(json)
                    statusMsg = if (ok) {
                        "✓ Применено. Roblox перезапущен."
                    } else {
                        "✗ Не удалось. Нужны root/Shizuku."
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Применить и перезапустить Roblox")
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
        }
    }
}

private const val PERMISSION_REQUEST = 1001
