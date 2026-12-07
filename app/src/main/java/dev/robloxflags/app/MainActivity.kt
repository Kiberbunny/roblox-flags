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
import androidx.compose.ui.res.stringResource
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

    // String resources (must be called in composable context)
    val appName = stringResource(R.string.app_name)
    val rootTitle = stringResource(R.string.root_title)
    val rootAvailable = stringResource(R.string.root_available)
    val rootUnavailable = stringResource(R.string.root_unavailable)
    val rootRequest = stringResource(R.string.root_request)
    val shizukuTitle = stringResource(R.string.shizuku_title)
    val shizukuReady = stringResource(R.string.shizuku_ready)
    val shizukuNotReady = stringResource(R.string.shizuku_not_ready)
    val shizukuRequest = stringResource(R.string.shizuku_request)
    val shizukuTranssionWarning = stringResource(R.string.shizuku_transsion_warning)
    val shizukuPreV11 = stringResource(R.string.shizuku_pre_v11)
    val shizukuUnavailableFmt = stringResource(R.string.shizuku_unavailable)
    val presetsTitle = stringResource(R.string.presets_title)
    val myPresetsTitle = stringResource(R.string.my_presets_title)
    val presetSelectedFmt = stringResource(R.string.preset_selected)
    val presetSavedFmt = stringResource(R.string.preset_saved)
    val jsonLabel = stringResource(R.string.json_label)
    val presetNameLabel = stringResource(R.string.preset_name_label)
    val savePreset = stringResource(R.string.save_preset)
    val applyRestart = stringResource(R.string.apply_restart)
    val applyingStr = stringResource(R.string.applying)
    val clearInput = stringResource(R.string.clear_input)
    val statusAppliedRestarted = stringResource(R.string.status_applied_restarted)
    val statusAppliedNotRestarted = stringResource(R.string.status_applied_not_restarted)
    val statusFailedWrite = stringResource(R.string.status_failed_write)
    val statusErrorFmt = stringResource(R.string.status_error)
    val statusCleared = stringResource(R.string.status_cleared)
    val footerInfo = stringResource(R.string.footer_info)
    val footerAuthorFmt = stringResource(R.string.footer_author)
    val confirmDelete = stringResource(R.string.confirm_delete)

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
                title = { Text(appName, fontWeight = FontWeight.SemiBold) },
                actions = {
                    IconButton(onClick = {
                        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(REPO_URL)))
                    }) {
                        Icon(
                            painter = painterResource(R.drawable.ic_github),
                            contentDescription = appName,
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
                    Text(rootTitle, style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(4.dp))
                    Text(
                        if (rootReady) rootAvailable else rootUnavailable,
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
                    ) { Text(rootRequest) }
                }
            }

            // Shizuku
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp)) {
                    Text(shizukuTitle, style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(4.dp))
                    Text(
                        if (ShizukuState.ready) shizukuReady else shizukuNotReady,
                        style = MaterialTheme.typography.bodyMedium
                    )
                    if (isTranssion && !ShizukuState.ready) {
                        Spacer(Modifier.height(8.dp))
                        Text(
                            shizukuTranssionWarning,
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
                                    statusMsg = shizukuNotReady
                                } else {
                                    statusMsg = shizukuPreV11
                                }
                            } catch (e: Exception) {
                                statusMsg = shizukuUnavailableFmt.replace("%s", e.message ?: "сервис не запущен")
                            }
                        },
                        enabled = !ShizukuState.ready,
                        modifier = Modifier.fillMaxWidth()
                    ) { Text(shizukuRequest) }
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
                        Text(presetsTitle, style = MaterialTheme.typography.titleMedium)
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
                                        statusMsg = presetSelectedFmt.replace("%s", name)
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
                            Text(myPresetsTitle, style = MaterialTheme.typography.titleMedium)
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
                                                statusMsg = presetSelectedFmt.replace("%s", name)
                                            },
                                            modifier = Modifier.weight(1f)
                                        ) { Text(name) }
                                        Spacer(Modifier.width(8.dp))
                                        OutlinedButton(
                                            onClick = {
                                                FlagPrefs.remove(context, name)
                                                savedPresets = FlagPrefs.load(context)
                                            }
                                        ) { Text(confirmDelete) }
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
                label = { Text(jsonLabel) },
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
                    label = { Text(presetNameLabel) },
                    modifier = Modifier.weight(1f)
                )
                Spacer(Modifier.width(8.dp))
                Button(
                    onClick = {
                        if (newName.isNotBlank()) {
                            FlagPrefs.save(context, newName.trim(), json)
                            savedPresets = FlagPrefs.load(context)
                            statusMsg = presetSavedFmt.replace("%s", newName.trim())
                            newName = ""
                        }
                    }
                ) { Text(savePreset) }
            }

            Button(
                onClick = {
                    if (applying) return@Button
                    applying = true
                    statusMsg = applyingStr
                    scope.launch(Dispatchers.IO) {
                        val result = FlagsWriter.apply(json)
                        withContext(Dispatchers.Main) {
                            statusMsg = when {
                                result.error != null -> statusErrorFmt.replace("%s", result.error)
                                result.written && result.restarted -> statusAppliedRestarted
                                result.written -> statusAppliedNotRestarted
                                else -> statusFailedWrite
                            }
                            applying = false
                        }
                    }
                },
                enabled = !applying,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(if (applying) applyingStr else applyRestart)
            }

            OutlinedButton(
                onClick = {
                    json = ""
                    statusMsg = statusCleared
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(clearInput)
            }

            if (statusMsg != null) {
                Text(
                    text = statusMsg!!,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Text(
                text = footerInfo,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Text(
                text = footerAuthorFmt.replace("%s", REPO_URL),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

private const val PERMISSION_REQUEST = 1001
private const val REPO_URL = "https://github.com/Kiberbunny/roblox-flags"