package dev.robloxflags.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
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
import androidx.compose.ui.Modifier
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
    var rootReady by remember { mutableStateOf(RootSupport.available()) }
    var shizukuReady by remember { mutableStateOf(ShizukuSupport.available()) }
    var json by remember { mutableStateOf("") }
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

            // Пресеты
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp)) {
                    Text("Пресеты", style = MaterialTheme.typography.titleMedium)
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

            // JSON
            OutlinedTextField(
                value = json,
                onValueChange = { json = it },
                label = { Text("JSON флагов") },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(140.dp)
            )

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

            if (statusMsg != null) {
                Text(
                    text = statusMsg!!,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

private const val PERMISSION_REQUEST = 1001
