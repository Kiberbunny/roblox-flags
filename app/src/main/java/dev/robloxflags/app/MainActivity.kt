package dev.robloxflags.app

import android.app.Activity
import android.content.ContentResolver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.provider.MediaStore
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialogDefaults
import androidx.compose.material3.BasicAlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Divider
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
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

private const val PERMISSION_REQUEST = 1001
private const val REPO_URL = "https://github.com/Kiberbunny/roblox-flags"
private const val TELEGRAM_URL = "https://t.me/QRCor"

class MainActivity : ComponentActivity() {

    private val permissionListener = Shizuku.OnRequestPermissionResultListener { requestCode, grantResult ->
        if (requestCode == PERMISSION_REQUEST) {
            if (grantResult == PackageManager.PERMISSION_GRANTED) {
                ShizukuState.markReady(true)
            }
        }
    }

    // Shizuku binder listeners for auto-refresh on service start/stop
    private val binderReceivedListener = Shizuku.OnBinderReceivedListener {
        ShizukuState.refresh()
    }

    private val binderDeadListener = Shizuku.OnBinderDeadListener {
        ShizukuState.markReady(false)
    }

    // File picker for import (defined at class level)
    private val importLauncher = registerForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        uri?.let { importPresetsFromUri(it) }
    }

    // File picker for export destination
    private val exportDestinationLauncher = registerForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri ->
        uri?.let {
            if (pendingExportName != null && pendingExportJson != null) {
                writeExportToUri(it, pendingExportName!!, pendingExportJson!!)
            }
        }
    }

    // Pending export data
    private var pendingExportName: String? = null
    private var pendingExportJson: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Shizuku binder listeners for auto-refresh on service start/stop
        Shizuku.addBinderReceivedListenerSticky(binderReceivedListener)
        Shizuku.addBinderDeadListener(binderDeadListener)
        
        ShizukuState.refresh()
        setContent {
            AppTheme {
                FlagsScreen(
                    onExportPreset = { name, json -> requestExportDestination(name, json) },
                    onImportClick = { importLauncher.launch(arrayOf<String>("application/json")) }
                )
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

    override fun onDestroy() {
        super.onDestroy()
        // Remove Shizuku binder listeners to avoid leaks
        try {
            Shizuku.removeBinderReceivedListener(binderReceivedListener)
            Shizuku.removeBinderDeadListener(binderDeadListener)
        } catch (e: Exception) {
            // ignore
        }
    }

    private fun requestExportDestination(presetName: String, presetJson: String) {
        pendingExportName = presetName
        pendingExportJson = presetJson
        val fileName = "rbflags_${presetName.replace(" ", "_").lowercase()}.json"
        exportDestinationLauncher.launch(fileName)
    }

    private fun writeExportToUri(uri: Uri, presetName: String, presetJson: String) {
        val exportObj = JSONObject().apply {
            put("n", presetName)
            put("j", presetJson)
        }
        val exportArray = JSONArray().put(exportObj)

        val resolver: ContentResolver = contentResolver
        resolver.openOutputStream(uri).use { it?.write(exportArray.toString(2).toByteArray()) }
        runOnUiThread { Toast.makeText(this, getString(R.string.toast_export_success, uri.lastPathSegment ?: "file"), Toast.LENGTH_SHORT).show() }
    }

    private fun exportPreset(context: Context, presetName: String, presetJson: String) {
        val exportObj = JSONObject().apply {
            put("n", presetName)
            put("j", presetJson)
        }
        val exportArray = JSONArray().put(exportObj)

        val fileName = "rbflags_${presetName.replace(" ", "_").lowercase()}.json"
        val contentValues = android.content.ContentValues().apply {
            put(MediaStore.MediaColumns.DISPLAY_NAME, fileName)
            put(MediaStore.MediaColumns.MIME_TYPE, "application/json")
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS)
            }
        }
        val resolver: ContentResolver = context.contentResolver
        val uri = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            resolver.insert(MediaStore.Files.getContentUri("external"), contentValues)
        } else {
            resolver.insert(MediaStore.Files.getContentUri("external"), contentValues)
        }

        uri?.let {
            resolver.openOutputStream(it).use { it?.write(exportArray.toString(2).toByteArray()) }
            runOnUiThread { Toast.makeText(this, getString(R.string.toast_export_success, fileName), Toast.LENGTH_SHORT).show() }
        } ?: run {
            runOnUiThread { Toast.makeText(this, getString(R.string.toast_export_failed, "No storage access"), Toast.LENGTH_SHORT).show() }
        }
    }

    private fun importPresetsFromUri(uri: Uri) {
        try {
            val resolver: ContentResolver = contentResolver
            val jsonString = resolver.openInputStream(uri).use { it?.bufferedReader()?.readText() } ?: return
            val array = JSONArray(jsonString)
            var imported = 0
            for (i in 0 until array.length()) {
                val obj = array.getJSONObject(i)
                val name = obj.getString("n")
                val json = obj.getString("j")
                JSONObject(json) // validate
                FlagPrefs.save(this, name, json)
                imported++
            }
            runOnUiThread {
                Toast.makeText(this, getString(R.string.toast_import_success, imported), Toast.LENGTH_SHORT).show()
            }
        } catch (e: Exception) {
            runOnUiThread {
                Toast.makeText(this, getString(R.string.toast_import_failed, e.message ?: "Invalid file"), Toast.LENGTH_SHORT).show()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExportDialog(
    onExport: (String, String) -> Unit,
    onDismiss: () -> Unit,
    flagsWriterPresets: List<Pair<String, String>>,
    savedPresets: List<Pair<String, String>>
) {
    // Only show user-created presets (savedPresets), not built-in ones
    val userPresets = savedPresets.map { it.first }.distinct()
    if (userPresets.isEmpty()) return

    BasicAlertDialog(
        onDismissRequest = onDismiss,
        modifier = Modifier,
        properties = androidx.compose.ui.window.DialogProperties(),
        content = {
            Surface(
                modifier = Modifier.padding(24.dp),
                shape = RoundedCornerShape(28.dp),
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                tonalElevation = 6.dp
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(stringResource(R.string.dialog_export_title), style = MaterialTheme.typography.titleMedium)
                    Text(stringResource(R.string.dialog_export_select), style = MaterialTheme.typography.bodyMedium)
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(200.dp)
                            .verticalScroll(rememberScrollState())
                    ) {
                        userPresets.forEach { name ->
                            val presetJson = savedPresets.find { it.first == name }?.second ?: ""
                            Text(
                                text = name,
                                style = MaterialTheme.typography.bodyMedium,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp)
                                    .clickable {
                                        onExport(name, presetJson)
                                        onDismiss()
                                    }
                            )
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        TextButton(onClick = onDismiss) {
                            Text(stringResource(android.R.string.cancel))
                        }
                    }
                }
            }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PresetMenuDialog(
    onExportClick: () -> Unit,
    onImportClick: () -> Unit,
    onDismiss: () -> Unit
) {
    BasicAlertDialog(
        onDismissRequest = onDismiss,
        modifier = Modifier,
        properties = androidx.compose.ui.window.DialogProperties(),
        content = {
            Surface(
                modifier = Modifier.padding(24.dp),
                shape = RoundedCornerShape(28.dp),
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                tonalElevation = 6.dp
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(stringResource(R.string.menu_presets), style = MaterialTheme.typography.titleMedium)
                    Text(stringResource(R.string.dialog_choose_action), style = MaterialTheme.typography.bodyMedium)
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = { onDismiss(); onExportClick() },
                            modifier = Modifier.weight(1f)
                        ) { Text(stringResource(R.string.dialog_export)) }
                        Button(
                            onClick = { onDismiss(); onImportClick() },
                            modifier = Modifier.weight(1f)
                        ) { Text(stringResource(R.string.dialog_import)) }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        TextButton(onClick = onDismiss) {
                            Text(stringResource(android.R.string.cancel))
                        }
                    }
                }
            }
        }
    )
}



@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FlagsScreen(
    onExportPreset: (String, String) -> Unit,
    onImportClick: () -> Unit
) {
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
    val shizukuPreV11 = stringResource(R.string.shizuku_pre_v11)
    val shizukuUnavailableFmt = stringResource(R.string.shizuku_unavailable)
    val shizukuServiceNotRunning = stringResource(R.string.shizuku_service_not_running)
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
    val resetToStock = stringResource(R.string.reset_to_stock)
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
    // Реактивное чтение пресетов через FlagPrefs.revision — обновляется автоматически после save/remove/import
    val savedPresets = remember(FlagPrefs.revision) { FlagPrefs.load(context) }
    var presetsOpen by remember { mutableStateOf(false) }
    var myPresetsOpen by remember { mutableStateOf(false) }
    var statusMsg by remember { mutableStateOf<String?>(null) }
    var applying by remember { mutableStateOf(false) }
    var showPresetMenu by remember { mutableStateOf(false) }
    var showExportDialog by remember { mutableStateOf(false) }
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
                    IconButton(onClick = { showPresetMenu = true }) {
                        Icon(
                            painter = painterResource(R.drawable.ic_menu_import_export),
                            contentDescription = stringResource(R.string.menu_presets),
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    IconButton(onClick = {
                        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(TELEGRAM_URL)))
                    }) {
                        Icon(
                            painter = painterResource(R.drawable.ic_telegram),
                            contentDescription = stringResource(R.string.telegram_desc),
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                    }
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
                .padding(16.dp)
                .verticalScroll(rememberScrollState())
                .imePadding(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Root + Shizuku в одну строку
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Root Card
                Card(Modifier.weight(1f)) {
                    Column(Modifier.padding(10.dp)) {
                        Text(rootTitle, style = MaterialTheme.typography.titleSmall)
                        Spacer(Modifier.height(2.dp))
                        Text(
                            if (rootReady) rootAvailable else rootUnavailable,
                            style = MaterialTheme.typography.bodySmall
                        )
                        Spacer(Modifier.height(6.dp))
                        OutlinedButton(
                            onClick = {
                                scope.launch {
                                    rootReady = withContext(Dispatchers.IO) { RootSupport.request() }
                                }
                            },
                            modifier = Modifier.fillMaxWidth().height(36.dp)
                        ) { Text(rootRequest) }
                    }
                }
                // Shizuku Card
                Card(Modifier.weight(1f)) {
                    Column(Modifier.padding(10.dp)) {
                        Text(shizukuTitle, style = MaterialTheme.typography.titleSmall)
                        Spacer(Modifier.height(2.dp))
                        Text(
                            if (ShizukuState.ready) shizukuReady
                            else if (!ShizukuState.serviceRunning) shizukuServiceNotRunning
                            else shizukuNotReady,
                            style = MaterialTheme.typography.bodySmall,
                            color = if (ShizukuState.ready) MaterialTheme.colorScheme.onSurface
                            else if (!ShizukuState.serviceRunning) MaterialTheme.colorScheme.error
                            else MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(Modifier.height(6.dp))
                        OutlinedButton(
                            onClick = {
                                try {
                                    if (!Shizuku.pingBinder()) {
                                        statusMsg = shizukuServiceNotRunning
                                    } else if (!Shizuku.isPreV11()) {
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
                            modifier = Modifier.fillMaxWidth().height(36.dp)
                        ) { Text(shizukuRequest) }
                    }
                }
            }

            // Пресеты встроенные (шторка)
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(12.dp)) {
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
                            Spacer(Modifier.height(6.dp))
                            FlagsWriter.PRESETS.forEach { (name, presetJson) ->
                                OutlinedButton(
                                    onClick = {
                                        json = presetJson
                                        statusMsg = presetSelectedFmt.replace("%s", name)
                                    },
                                    modifier = Modifier.fillMaxWidth()
                                ) { Text(name) }
                                Spacer(Modifier.height(4.dp))
                            }
                        }
                    }
                }
            }

            // Мои пресеты
            if (savedPresets.isNotEmpty()) {
                Card(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(12.dp)) {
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
                                Spacer(Modifier.height(6.dp))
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
                                            }
                                        ) { Text(confirmDelete) }
                                    }
                                    Spacer(Modifier.height(4.dp))
                                }
                            }
                        }
                    }
                }
            }

            // JSON поле — фиксированная комфортная высота
            OutlinedTextField(
                value = json,
                onValueChange = { json = it },
                label = { Text(jsonLabel) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(150.dp)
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
                            statusMsg = presetSavedFmt.replace("%s", newName.trim())
                            newName = ""
                        }
                    }
                ) { Text(savePreset) }
            }

            // Применить — фиксированная высота 48.dp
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
                modifier = Modifier.fillMaxWidth().height(48.dp)
            ) {
                Text(if (applying) applyingStr else applyRestart)
            }

            // Очистить поле + Сбросить в сток — в одну строку
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedButton(
                    onClick = {
                        json = ""
                        statusMsg = statusCleared
                    },
                    modifier = Modifier.weight(1f).height(44.dp),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
                ) { Text(clearInput, maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis) }
                OutlinedButton(
                    onClick = {
                        scope.launch(Dispatchers.IO) {
                            val result = FlagsWriter.reset()
                            withContext(Dispatchers.Main) {
                                statusMsg = when {
                                    result.error != null -> statusErrorFmt.replace("%s", result.error)
                                    result.written && result.restarted -> statusAppliedRestarted
                                    result.written -> statusAppliedNotRestarted
                                    else -> statusFailedWrite
                                }
                            }
                        }
                    },
                    modifier = Modifier.weight(1f).height(44.dp),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
                ) { Text(resetToStock, maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis) }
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
            val userPresets = savedPresets.map { it.first }.distinct()
            if (userPresets.isNotEmpty()) {
                ExportDialog(
                    onExport = { name, presetJson ->
                        onExportPreset(name, presetJson)
                    },
                    onDismiss = { showExportDialog = false },
                    flagsWriterPresets = FlagsWriter.PRESETS,
                    savedPresets = savedPresets
                )
            }
        }

        // Preset Menu (Export/Import)
        if (showPresetMenu) {
            PresetMenuDialog(
                onExportClick = { showExportDialog = true },
                onImportClick = onImportClick,
                onDismiss = { showPresetMenu = false }
            )
        }
    }
}