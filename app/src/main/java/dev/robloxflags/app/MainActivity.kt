package dev.robloxflags.app

import android.app.Activity
import android.content.ContentResolver
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.DocumentsContract
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.material3.AlertDialog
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
import androidx.compose.ui.unit.sp
import dev.robloxflags.app.ui.theme.AppTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import rikka.shizuku.Shizuku

class MainActivity : ComponentActivity() {

    private val permissionListener = Shizuku.OnRequestPermissionResultListener { requestCode, grantResult ->
        if (requestCode == PERMISSION_REQUEST) {
            if (grantResult == PackageManager.PERMISSION_GRANTED) {
                ShizukuState.markReady(true)
            }
        }
    }

    // File picker for import
    private val importLauncher = registerForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        uri?.let { importPresets(it) }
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

    private fun exportPresets(context: android.content.Context, presetName: String, presetJson: String) {
        val allPresets = FlagPrefs.load(context)
        val builtIn = FlagsWriter.PRESETS.map { it.first to it.second }
        val combined = (builtIn + allPresets).toMutableMap()
        val json = combined[presetName] ?: return

        val exportObj = JSONObject().apply {
            put("n", presetName)
            put("j", json)
        }
        val exportArray = JSONArray().put(exportObj)

        val fileName = "rbflags_${presetName.replace(" ", "_").lowercase()}.json"
        val contentValues = android.content.ContentValues().apply {
            put(DocumentsContract.Document.COLUMN_DISPLAY_NAME, fileName)
            put(DocumentsContract.Document.COLUMN_MIME_TYPE, "application/json")
        }
        val resolver: ContentResolver = context.contentResolver
        val uri = resolver.insert(DocumentsContract.getDocumentUri(android.os.Environment.getExternalStoragePublicDirectory(android.os.Environment.DIRECTORY_DOWNLOADS)), contentValues)
            ?: resolver.insert(android.provider.MediaStore.Files.getContentUri("external"), contentValues)

        uri?.let {
            resolver.openOutputStream(it).use { it?.write(exportArray.toString(2).toByteArray()) }
            statusMsg = stringResource(R.string.toast_export_success, fileName)
        } ?: run {
            statusMsg = stringResource(R.string.toast_export_failed, "No storage access")
        }
    }

    private fun importPresets(uri: Uri) {
        try {
            val resolver: ContentResolver = this.contentResolver
            val jsonString = resolver.openInputStream(uri).use { it?.bufferedReader()?.readText() } ?: return
            val array = JSONArray(jsonString)
            var imported = 0
            for (i in 0 until array.length()) {
                val obj = array.getJSONObject(i)
                val name = obj.getString("n")
                val json = obj.getString("j")
                // Validate JSON
                JSONObject(json)
                FlagPrefs.save(this, name, json)
                imported++
            }
            runOnUiThread {
                savedPresets = FlagPrefs.load(this)
                statusMsg = stringResource(R.string.toast_import_success, imported)
            }
        } catch (e: Exception) {
            runOnUiThread {
                statusMsg = stringResource(R.string.toast_import_failed, e.message ?: "Invalid file")
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FlagsScreen() {
    val context = LocalContext.current
    val activity = LocalContext.current as android.app.Activity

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
    val menuPresets = stringResource(R.string.menu_presets)
    val dialogExport = stringResource(R.string.dialog_export)
    val dialogImport = stringResource(R.string.dialog_import)
    val dialogExportTitle = stringResource(R.string.dialog_export_title)
    val dialogExportSelect = stringResource(R.string.dialog_export_select)
    val dialogImportTitle = stringResource(R.string.dialog_import_title)
    val toastNoPresets = stringResource(R.string.toast_no_presets)

    var rootReady by remember { mutableStateOf(false) }
    var json by remember { mutableStateOf("") }
    var newName by remember { mutableStateOf("") }
    var savedPresets by remember { mutableStateOf(FlagPrefs.load(context)) }
    var presetsOpen by remember { mutableStateOf(false) }
    var myPresetsOpen by remember { mutableStateOf(false) }
    var statusMsg by remember { mutableStateOf<String?>(null) }
    var applying by remember { mutableStateOf(false) }
    var showPresetMenu by remember { mutableStateOf(false) }
    var showExportDialog by remember { mutableStateOf(false) }
    var showImportPicker by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    // TECNO/Transsion: Shizuku request kills app — show adb hint
    val isTranssion = remember { Build.BRAND.lowercase() in setOf("tecno", "infinix", "itel", "transsion") }

    LaunchedEffect(Unit) {
        rootReady = withContext(Dispatchers.IO) { RootSupport.available() }
    }

    // Import launcher
    val importLauncher = remember { activity.registerForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        uri?.let { (activity as MainActivity).importPresets(it) }
    } }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(appName, fontWeight = FontWeight.SemiBold) },
                actions = {
                    // Presets menu button
                    IconButton(onClick = { showPresetMenu = true }) {
                        Icon(
                            painter = painterResource(R.drawable.ic_github),
                            contentDescription = menuPresets,
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    // GitHub button
                    IconButton(onClick = {
                        activity.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(REPO_URL)))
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
        Box(Modifier.fillMaxSize()) {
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

            // Export Dialog
            if (showExportDialog) {
                val allPresets = (FlagsWriter.PRESETS.map { it.first } + savedPresets.map { it.first }).distinct()
                if (allPresets.isEmpty()) {
                    // No presets - auto dismiss and show toast
                    LaunchedEffect(Unit) {
                        statusMsg = toastNoPresets
                        showExportDialog = false
                    }
                } else {
                    AlertDialog(
                        onDismissRequest = { showExportDialog = false },
                        title = { Text(dialogExportTitle) },
                        text = { Text(dialogExportSelect) },
                        confirmButton = {
                            // Handled by list items
                        },
                        dismissButton = {
                            Text(stringResource(android.R.string.cancel))
                        }
                    ) {
                        Column {
                            allPresets.forEach { name ->
                                Text(text = name, style = MaterialTheme.typography.bodyMedium, modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp)
                                    .fillMaxWidth()
                                    .clickable {
                                        (activity as MainActivity).exportPresets(context, name, FlagsWriter.PRESETS.find { it.first == name }?.second ?: savedPresets.find { it.first == name }?.second ?: "")
                                        showExportDialog = false
                                    }
                                    .padding(16.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Preset Menu (Export/Import)
            if (showPresetMenu) {
                AlertDialog(
                    onDismissRequest = { showPresetMenu = false },
                    title = { Text(menuPresets) },
                    confirmButton = {
                        Text(dialogExport).also {
                            it.setOnClickListener {
                                showPresetMenu = false
                                showExportDialog = true
                            }
                        }
                    },
                    dismissButton = {
                        Text(dialogImport).also {
                            it.setOnClickListener {
                                showPresetMenu = false
                                importLauncher.launch(arrayOf("application/json"))
                            }
                        }
                    }
                ) {
                    Text("Choose action", style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(16.dp))
                }
            }
        }
    }
}

private const val PERMISSION_REQUEST = 1001
private const val REPO_URL = "https://github.com/Kiberbunny/roblox-flags"