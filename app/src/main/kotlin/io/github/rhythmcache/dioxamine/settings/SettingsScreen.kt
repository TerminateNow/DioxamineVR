package io.github.rhythmcache.dioxamine.settings

import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.semantics.Role
import androidx.compose.foundation.selection.toggleable
import io.github.rhythmcache.dioxamine.ui.tv.Button
import io.github.rhythmcache.dioxamine.ui.tv.IconButton
import io.github.rhythmcache.dioxamine.ui.tv.OutlinedButton
import io.github.rhythmcache.dioxamine.ui.tv.Switch
import io.github.rhythmcache.dioxamine.ui.tv.TextButton
import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.PowerManager
import android.provider.Settings
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatDelegate
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Article
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.automirrored.filled.ScreenShare
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Extension
import androidx.compose.material.icons.filled.FileDownload
import androidx.compose.material.icons.filled.FileUpload
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.core.os.LocaleListCompat
import io.github.rhythmcache.dioxamine.BuildConfig
import io.github.rhythmcache.dioxamine.R
import io.github.rhythmcache.dioxamine.adb.AdbViewModel
import io.github.rhythmcache.dioxamine.adb.PREF_AUTOCONNECT_WIRELESS
import io.github.rhythmcache.dioxamine.core.AppLogger
import io.github.rhythmcache.dioxamine.core.AppReleaseInfo
import io.github.rhythmcache.dioxamine.core.AppTheme
import io.github.rhythmcache.dioxamine.core.DioxForegroundService
import io.github.rhythmcache.dioxamine.core.DeviceInfoCollector
import io.github.rhythmcache.dioxamine.core.UpdateChecker
import io.github.rhythmcache.dioxamine.wirelessdebug.WirelessDebugging
import io.github.rhythmcache.dioxamine.ui.visibility.UiVisibility
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.res.pluralStringResource
import io.github.rhythmcache.dioxamine.plugin.PermissionPolicy
import io.github.rhythmcache.dioxamine.plugin.PluginManifest
import io.github.rhythmcache.dioxamine.plugin.PluginPermission
import io.github.rhythmcache.dioxamine.plugin.PluginPermissionStore
import io.github.rhythmcache.dioxamine.plugin.PluginPermissionTile
import io.github.rhythmcache.dioxamine.plugin.PluginRepository
import kotlinx.coroutines.launch
import java.util.zip.ZipOutputStream

@Composable
fun SettingsScreen(vm: AdbViewModel) {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("settings", Context.MODE_PRIVATE) }

    var themeMode by remember {
        mutableStateOf(
            runCatching { AppTheme.valueOf(prefs.getString("theme_mode", "SYSTEM") ?: "SYSTEM") }
                .getOrDefault(AppTheme.SYSTEM)
        )
    }

    var useMonet by remember {
        mutableStateOf(prefs.getBoolean("use_monet", false))
    }

    var loggingEnabled by remember {
        mutableStateOf(prefs.getBoolean("app_logging_enabled", true))
    }

    LaunchedEffect(loggingEnabled) {
        AppLogger.enabled = loggingEnabled
    }

    var allowCustomValues by remember {
        mutableStateOf(prefs.getBoolean("scrcpy_allow_custom_values", false))
    }
    var autoRecord by remember {
        mutableStateOf(prefs.getBoolean("scrcpy_auto_record", false))
    }
    var autoStartMirroring by remember {
        mutableStateOf(prefs.getBoolean("scrcpy_auto_start", false))
    }

    var themeExpanded by remember { mutableStateOf(false) }
    var scrcpyExpanded by remember { mutableStateOf(false) }
    var languageExpanded by remember { mutableStateOf(false) }
    var keyExpanded by remember { mutableStateOf(false) }
    var logsExpanded by remember { mutableStateOf(false) }
    var pluginExpanded by remember { mutableStateOf(false) }
    var miscExpanded by remember { mutableStateOf(false) }
    var aboutExpanded by remember { mutableStateOf(false) }
    var keepAlive by remember {
        mutableStateOf(prefs.getBoolean("keep_alive_enabled", false))
    }
    var detectLocalhost by remember {
        mutableStateOf(prefs.getBoolean("adb_detect_localhost", true))
    }
    var autoConnectLocalhost by remember {
        mutableStateOf(prefs.getBoolean("adb_autoconnect_localhost", false))
    }
    var autoConnectWireless by remember {
        mutableStateOf(prefs.getBoolean(PREF_AUTOCONNECT_WIRELESS, true))
    }
    var wirelessOnBoot by remember {
        mutableStateOf(prefs.getBoolean(WirelessDebugging.PREF_ENABLE_ON_BOOT, false))
    }
    var secureSettingsGranted by remember {
        mutableStateOf(WirelessDebugging.hasPermission(context))
    }
    // The grant button disappears once the permission is granted; if it held D-pad focus,
    // focus would be lost. Move it onto the now-enabled toggle row instead.
    val wirelessRowFocusRequester = remember { FocusRequester() }
    var refocusWirelessRow by remember { mutableStateOf(false) }
    LaunchedEffect(refocusWirelessRow, secureSettingsGranted) {
        if (refocusWirelessRow && secureSettingsGranted) {
            withFrameNanos { } // wait one frame so the row is enabled and focusable
            runCatching { wirelessRowFocusRequester.requestFocus() }
            refocusWirelessRow = false
        }
    }

    DisposableEffect(Unit) {
        val listener = android.content.SharedPreferences.OnSharedPreferenceChangeListener { p, key ->
            if (key == "keep_alive_enabled") {
                keepAlive = p.getBoolean("keep_alive_enabled", false)
            } else if (key == "adb_detect_localhost") {
                detectLocalhost = p.getBoolean("adb_detect_localhost", true)
            } else if (key == "adb_autoconnect_localhost") {
                autoConnectLocalhost = p.getBoolean("adb_autoconnect_localhost", false)
            }
        }
        prefs.registerOnSharedPreferenceChangeListener(listener)
        onDispose { prefs.unregisterOnSharedPreferenceChangeListener(listener) }
    }

    var pluginWebViewDebug by remember {
        mutableStateOf(prefs.getBoolean("plugin_webview_debug", false))
    }
    var showPluginPermissionsDialog by remember { mutableStateOf(false) }

    val scope = rememberCoroutineScope()
    val permissionStore = remember { PluginPermissionStore(context.applicationContext) }
    val pluginRepo = remember { PluginRepository(context.applicationContext, scope) }
    val installedPlugins by pluginRepo.installedPlugins.collectAsState()

    var showRegenDialog by remember { mutableStateOf(false) }
    var showClearLogsDialog by remember { mutableStateOf(false) }
    var isCheckingUpdate by remember { mutableStateOf(false) }
    var updateDialogRelease by remember { mutableStateOf<AppReleaseInfo?>(null) }

    val openUrl = { url: String ->
        if (url.isNotBlank()) {
            runCatching {
                val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
                context.startActivity(intent)
            }.onFailure { e ->
                AppLogger.e("SettingsScreen", "Failed to open URL $url", e)
            }
        }
    }

    val filePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            val bytes = context.contentResolver.openInputStream(uri)?.use { it.readBytes() }
            if (bytes != null) vm.loadCustomKey(bytes)
        }
    }

    val exportKeyLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("*/*")
    ) { uri ->
        if (uri != null) {
            runCatching {
                val pemText = vm.getPrivateKeyPem()
                    ?: throw Exception(context.getString(R.string.err_no_adb_key_file))
                context.contentResolver.openOutputStream(uri)?.use { out ->
                    out.write(pemText.toByteArray(Charsets.US_ASCII))
                }
            }.onSuccess {
                Toast.makeText(context, context.getString(R.string.msg_key_exported), Toast.LENGTH_SHORT).show()
            }.onFailure { e ->
                Toast.makeText(context, context.getString(R.string.msg_export_failed, e.message ?: ""), Toast.LENGTH_LONG).show()
            }
        }
    }

    val exportLogsLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/zip")
    ) { uri ->
        if (uri != null) {
            runCatching {
                context.contentResolver.openOutputStream(uri)?.use { out ->
                    ZipOutputStream(out).use { zos ->
                        AppLogger.writePersistedLogsToZip(
                            zos,
                            DeviceInfoCollector.collect(includeTargetDevice = false),
                        )
                    }
                }
            }.onSuccess {
                Toast.makeText(context, context.getString(R.string.msg_logs_exported), Toast.LENGTH_SHORT).show()
            }.onFailure { e ->
                Toast.makeText(context, context.getString(R.string.msg_export_failed, e.message ?: ""), Toast.LENGTH_LONG).show()
            }
        }
    }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            AppLogger.i("SettingsScreen", "Notification permission granted")
        } else {
            AppLogger.w("SettingsScreen", "Notification permission denied")
            Toast.makeText(context, context.getString(R.string.settings_notif_perm_denied_warning), Toast.LENGTH_LONG).show()
        }
    }

    val batteryOptLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { _ ->
        val powerManager = context.getSystemService(Context.POWER_SERVICE) as? PowerManager
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && powerManager != null) {
            val isIgnoring = powerManager.isIgnoringBatteryOptimizations(context.packageName)
            AppLogger.i("SettingsScreen", "Battery optimization ignoring: $isIgnoring")
            if (!isIgnoring) {
                Toast.makeText(context, context.getString(R.string.settings_battery_opt_denied_warning), Toast.LENGTH_LONG).show()
            }
        }
    }

    val onToggleKeepAlive = { enable: Boolean ->
        if (enable) {
            // 1. Check and request notification permission (Android 13+)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                if (ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                    notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                }
            }
            // 2. Check and request battery optimization exemption (Android 6.0+)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                val powerManager = context.getSystemService(Context.POWER_SERVICE) as? PowerManager
                if (powerManager != null && !powerManager.isIgnoringBatteryOptimizations(context.packageName)) {
                    runCatching {
                        val intent = Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS).apply {
                            data = Uri.parse("package:${context.packageName}")
                        }
                        batteryOptLauncher.launch(intent)
                    }.onFailure { e ->
                        AppLogger.e("SettingsScreen", "Failed to launch battery optimization intent", e)
                    }
                }
            }
            keepAlive = true
            prefs.edit().putBoolean("keep_alive_enabled", true).apply()
            DioxForegroundService.start(context)
        } else {
            keepAlive = false
            prefs.edit().putBoolean("keep_alive_enabled", false).apply()
            DioxForegroundService.stop(context)
        }
    }

    val currentAppLocales = AppCompatDelegate.getApplicationLocales()
    val currentTag = if (currentAppLocales.isEmpty) null else currentAppLocales.toLanguageTags()
    val currentSelectedLanguage = supportedLanguages.find { it.languageTag == currentTag } ?: supportedLanguages.first()

    val isMonetSupported = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S

    // Appearance > Hide/Show Sections opens as its own page in place of the settings list.
    var showHideShowPage by rememberSaveable { mutableStateOf(false) }
    if (showHideShowPage) {
        HideShowSectionsScreen(onBack = { showHideShowPage = false })
        return
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Text(stringResource(R.string.settings_title), style = MaterialTheme.typography.headlineSmall)
        Spacer(Modifier.height(16.dp))

        // -- Appearance Card (Expandable): Hide/Show Sections + theme ----
        ExpandableSettingsCard(
            title = stringResource(R.string.settings_appearance_title),
            subtitle = stringResource(themeMode.labelRes),
            icon = Icons.Filled.Palette,
            expanded = themeExpanded,
            onToggle = { themeExpanded = !themeExpanded }
        ) {
                        // Hide/Show Sections: opens the full list of app sections and settings.
                        val hiddenCount = UiVisibility.hiddenCount()
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { showHideShowPage = true }
                                .padding(vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                Icons.Filled.VisibilityOff,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(stringResource(R.string.vis_hide_show_title), fontWeight = FontWeight.Medium)
                                Text(
                                    if (hiddenCount == 0) {
                                        stringResource(R.string.vis_none_hidden)
                                    } else {
                                        pluralStringResource(R.plurals.vis_hidden_count, hiddenCount, hiddenCount)
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Icon(
                                Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
                        Text(
                            stringResource(R.string.settings_theme_title),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier.padding(bottom = 4.dp)
                        )

                        // Monet / Dynamic Colors Option
                        // Row is the D-pad stop; its focus shows as an oval ring on the switch only.
                        val switchRowFocus1 = remember { androidx.compose.foundation.interaction.MutableInteractionSource() }
                        Row(
                            modifier = Modifier.toggleable(
            value = useMonet && isMonetSupported,
            enabled = isMonetSupported,
            role = Role.Switch,
            interactionSource = switchRowFocus1,
            indication = null,
            onValueChange = { checked ->
                                    useMonet = checked
                                    prefs.edit().putBoolean("use_monet", checked).apply()
                                }
        )
                                .fillMaxWidth()
                                .padding(vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f).padding(end = 16.dp)) {
                                Text(
                                    stringResource(R.string.settings_theme_dynamic_title),
                                    fontWeight = FontWeight.Medium,
                                    color = if (isMonetSupported) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.38f)
                                )
                                Text(
                                    if (isMonetSupported) stringResource(R.string.settings_theme_dynamic_desc) else stringResource(R.string.settings_theme_dynamic_req),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = if (isMonetSupported) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.38f)
                                )
                            }
                            Switch(
                                checked = useMonet && isMonetSupported,
                                enabled = isMonetSupported,
                                interactionSource = switchRowFocus1,
                                onCheckedChange = null)
                        }

                        Spacer(Modifier.height(8.dp))
                        Text(
                            stringResource(R.string.settings_theme_mode_header),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(Modifier.height(4.dp))

                        // Theme Mode Options
                        AppTheme.entries.forEach { option ->
                            val isSelected = option == themeMode
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        themeMode = option
                                        prefs.edit().putString("theme_mode", option.name).apply()
                                    }
                                    .padding(vertical = 10.dp, horizontal = 4.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    stringResource(option.labelRes),
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                )
                                if (isSelected) {
                                    Icon(
                                        Icons.Filled.Check,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                        }
        }

        Spacer(Modifier.height(16.dp))

        // -- Language Settings Card (Expandable) ---------------------
        ExpandableSettingsCard(
            title = stringResource(R.string.settings_language_title),
            subtitle = stringResource(currentSelectedLanguage.nameRes),
            icon = Icons.Filled.Language,
            expanded = languageExpanded,
            onToggle = { languageExpanded = !languageExpanded }
        ) {
                        supportedLanguages.forEach { option ->
                            val isSelected = option.languageTag == currentTag
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        val newLocales = if (option.languageTag == null) {
                                            LocaleListCompat.getEmptyLocaleList()
                                        } else {
                                            LocaleListCompat.forLanguageTags(option.languageTag)
                                        }
                                        AppCompatDelegate.setApplicationLocales(newLocales)
                                    }
                                    .padding(vertical = 10.dp, horizontal = 4.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    stringResource(option.nameRes),
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                )
                                if (isSelected) {
                                    Icon(
                                        Icons.Filled.Check,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                        }

                        HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { openUrl(BuildConfig.TRANSLATION_URL) }
                                .padding(vertical = 6.dp, horizontal = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                Icons.AutoMirrored.Filled.OpenInNew,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp),
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                stringResource(R.string.settings_language_contribute),
                                style = MaterialTheme.typography.bodySmall.copy(
                                    textDecoration = TextDecoration.Underline
                                ),
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
        }

        Spacer(Modifier.height(16.dp))

        // -- ADB Key Card (Expandable) ------------------------------
        ExpandableSettingsCard(
            title = stringResource(R.string.settings_key_title),
            subtitle = stringResource(R.string.settings_adb_subtitle),
            icon = Icons.Filled.Refresh,
            expanded = keyExpanded,
            onToggle = { keyExpanded = !keyExpanded }
        ) {
                        // Row is the D-pad stop; its focus shows as an oval ring on the switch only.
                        val switchRowFocus2 = remember { androidx.compose.foundation.interaction.MutableInteractionSource() }
                        Row(
                            modifier = Modifier.toggleable(
            value = detectLocalhost,
            enabled = true,
            role = Role.Switch,
            interactionSource = switchRowFocus2,
            indication = null,
            onValueChange = { checked ->
                                    detectLocalhost = checked
                                    prefs.edit().putBoolean("adb_detect_localhost", checked).apply()
                                    if (checked) {
                                        vm.triggerLocalAdbCheck()
                                    }
                                }
        )
                                .fillMaxWidth()
                                .padding(vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f).padding(end = 16.dp)) {
                                Text(
                                    stringResource(R.string.settings_adb_detect_localhost_title),
                                    fontWeight = FontWeight.Medium
                                )
                                Text(
                                    stringResource(R.string.settings_adb_detect_localhost_subtitle),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Switch(
                                checked = detectLocalhost,
                                interactionSource = switchRowFocus2,
                                onCheckedChange = null)
                        }

                        Spacer(Modifier.height(4.dp))

                        // Row is the D-pad stop; its focus shows as an oval ring on the switch only.
                        val switchRowFocus3 = remember { androidx.compose.foundation.interaction.MutableInteractionSource() }
                        Row(
                            modifier = Modifier.toggleable(
            value = autoConnectLocalhost,
            enabled = detectLocalhost,
            role = Role.Switch,
            interactionSource = switchRowFocus3,
            indication = null,
            onValueChange = { checked ->
                                    autoConnectLocalhost = checked
                                    prefs.edit().putBoolean("adb_autoconnect_localhost", checked).apply()
                                    if (checked) {
                                        vm.triggerLocalAdbCheck()
                                    }
                                }
        )
                                .fillMaxWidth()
                                .alpha(if (detectLocalhost) 1f else 0.38f)
                                .padding(vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f).padding(end = 16.dp)) {
                                Text(
                                    stringResource(R.string.settings_adb_autoconnect_localhost_title),
                                    fontWeight = FontWeight.Medium
                                )
                                Text(
                                    stringResource(R.string.settings_adb_autoconnect_localhost_subtitle),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Switch(
                                checked = autoConnectLocalhost,
                                enabled = detectLocalhost,
                                interactionSource = switchRowFocus3,
                                onCheckedChange = null)
                        }

                        Spacer(Modifier.height(4.dp))

                        val autoWirelessRowFocus = remember { androidx.compose.foundation.interaction.MutableInteractionSource() }
                        Row(
                            modifier = Modifier
                                .toggleable(
                                    value = autoConnectWireless,
                                    role = Role.Switch,
                                    interactionSource = autoWirelessRowFocus,
                                    indication = null,
                                    onValueChange = { checked ->
                                        autoConnectWireless = checked
                                        prefs.edit().putBoolean(PREF_AUTOCONNECT_WIRELESS, checked).apply()
                                        if (checked) vm.startWirelessAutoConnect()
                                    }
                                )
                                .fillMaxWidth()
                                .padding(vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f).padding(end = 16.dp)) {
                                Text(
                                    stringResource(R.string.settings_adb_autoconnect_wireless_title),
                                    fontWeight = FontWeight.Medium
                                )
                                Text(
                                    stringResource(R.string.settings_adb_autoconnect_wireless_subtitle),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Switch(
                                checked = autoConnectWireless,
                                interactionSource = autoWirelessRowFocus,
                                onCheckedChange = null)
                        }

                        if (WirelessDebugging.isSupported) {
                            Spacer(Modifier.height(4.dp))

                            val wirelessRowFocus = remember { androidx.compose.foundation.interaction.MutableInteractionSource() }
                            Row(
                                modifier = Modifier
                                    .focusRequester(wirelessRowFocusRequester)
                                    .toggleable(
                                        value = wirelessOnBoot,
                                        enabled = secureSettingsGranted,
                                        role = Role.Switch,
                                        interactionSource = wirelessRowFocus,
                                        indication = null,
                                        onValueChange = { checked ->
                                            wirelessOnBoot = checked
                                            prefs.edit()
                                                .putBoolean(WirelessDebugging.PREF_ENABLE_ON_BOOT, checked)
                                                .apply()
                                            if (checked) {
                                                WirelessDebugging.enable(context)
                                            }
                                        }
                                    )
                                    .fillMaxWidth()
                                    .alpha(if (secureSettingsGranted) 1f else 0.38f)
                                    .padding(vertical = 8.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f).padding(end = 16.dp)) {
                                    Text(
                                        stringResource(R.string.settings_wireless_on_boot_title),
                                        fontWeight = FontWeight.Medium
                                    )
                                    Text(
                                        stringResource(
                                            if (secureSettingsGranted) {
                                                R.string.settings_wireless_on_boot_subtitle
                                            } else {
                                                R.string.settings_wireless_on_boot_needs_permission
                                            }
                                        ),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Switch(
                                    checked = wirelessOnBoot && secureSettingsGranted,
                                    enabled = secureSettingsGranted,
                                    interactionSource = wirelessRowFocus,
                                    onCheckedChange = null)
                            }

                            if (!secureSettingsGranted) {
                                OutlinedButton(
                                    onClick = {
                                        vm.grantWriteSecureSettings(context) { ok, message ->
                                            secureSettingsGranted = WirelessDebugging.hasPermission(context)
                                            if (secureSettingsGranted) refocusWirelessRow = true
                                            Toast.makeText(
                                                context,
                                                if (ok) {
                                                    context.getString(R.string.settings_wireless_grant_success)
                                                } else {
                                                    message
                                                },
                                                Toast.LENGTH_LONG
                                            ).show()
                                        }
                                    },
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(stringResource(R.string.settings_wireless_grant_button))
                                }
                                Text(
                                    stringResource(R.string.settings_wireless_grant_hint),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(top = 4.dp)
                                )
                            }
                        }

                        Spacer(Modifier.height(8.dp))
                        HorizontalDivider()
                        Spacer(Modifier.height(12.dp))

                        Text(
                            stringResource(R.string.settings_adb_auth_section),
                            fontWeight = FontWeight.Medium,
                            style = MaterialTheme.typography.titleSmall
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            stringResource(R.string.settings_key_desc),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(Modifier.height(12.dp))

                        if (vm.keyFingerprint != null) {
                            Text(stringResource(R.string.settings_fingerprint_label), style = MaterialTheme.typography.labelMedium)
                            Text(
                                vm.keyFingerprint!!,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(Modifier.height(12.dp))
                        } else {
                            Text(
                                stringResource(R.string.settings_no_key),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(Modifier.height(12.dp))
                        }

                        OutlinedButton(
                            onClick = { showRegenDialog = true },
                            modifier = Modifier.fillMaxWidth(),
                            shape = androidx.compose.foundation.shape.RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Filled.Refresh, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text(stringResource(R.string.settings_btn_regen_key))
                        }

                        Spacer(Modifier.height(8.dp))

                        OutlinedButton(
                            onClick = { filePickerLauncher.launch(arrayOf("*/*")) },
                            modifier = Modifier.fillMaxWidth(),
                            shape = androidx.compose.foundation.shape.RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Filled.FileUpload, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text(stringResource(R.string.settings_btn_load_custom_key))
                        }

                        Spacer(Modifier.height(8.dp))

                        OutlinedButton(
                            onClick = { exportKeyLauncher.launch("adbkey") },
                            modifier = Modifier.fillMaxWidth(),
                            shape = androidx.compose.foundation.shape.RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Filled.FileDownload, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text(stringResource(R.string.settings_btn_export_key))
                        }

                        if (vm.keyMessage != null) {
                            Spacer(Modifier.height(8.dp))
                            Text(
                                vm.keyMessage!!,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
        }

        Spacer(Modifier.height(16.dp))

        // -- scrcpy Settings Card (Expandable) -----------------------
        ExpandableSettingsCard(
            title = stringResource(R.string.settings_scrcpy_title),
            subtitle = stringResource(R.string.settings_scrcpy_subtitle),
            icon = Icons.AutoMirrored.Filled.ScreenShare,
            expanded = scrcpyExpanded,
            onToggle = { scrcpyExpanded = !scrcpyExpanded }
        ) {
                        // Row is the D-pad stop; its focus shows as an oval ring on the switch only.
                        val switchRowFocus4 = remember { androidx.compose.foundation.interaction.MutableInteractionSource() }
                        Row(
                            modifier = Modifier.toggleable(
            value = allowCustomValues,
            enabled = true,
            role = Role.Switch,
            interactionSource = switchRowFocus4,
            indication = null,
            onValueChange = { checked ->
                                    allowCustomValues = checked
                                    prefs.edit().putBoolean("scrcpy_allow_custom_values", checked).apply()
                                }
        )
                                .fillMaxWidth()
                                .padding(vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f).padding(end = 16.dp)) {
                                Text(
                                    stringResource(R.string.settings_scrcpy_allow_custom_title),
                                    fontWeight = FontWeight.Medium
                                )
                                Text(
                                    stringResource(R.string.settings_scrcpy_allow_custom_subtitle),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Switch(
                                checked = allowCustomValues,
                                interactionSource = switchRowFocus4,
                                onCheckedChange = null)
                        }

                        Spacer(Modifier.height(4.dp))

                        // Row is the D-pad stop; its focus shows as an oval ring on the switch only.
                        val switchRowFocus5 = remember { androidx.compose.foundation.interaction.MutableInteractionSource() }
                        Row(
                            modifier = Modifier.toggleable(
            value = autoRecord,
            enabled = true,
            role = Role.Switch,
            interactionSource = switchRowFocus5,
            indication = null,
            onValueChange = { checked ->
                                    autoRecord = checked
                                    prefs.edit().putBoolean("scrcpy_auto_record", checked).apply()
                                }
        )
                                .fillMaxWidth()
                                .padding(vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f).padding(end = 16.dp)) {
                                Text(
                                    stringResource(R.string.settings_scrcpy_auto_record_title),
                                    fontWeight = FontWeight.Medium
                                )
                                Text(
                                    stringResource(R.string.settings_scrcpy_auto_record_subtitle),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Switch(
                                checked = autoRecord,
                                interactionSource = switchRowFocus5,
                                onCheckedChange = null)
                        }

                        Spacer(Modifier.height(4.dp))

                        // Auto-start mirroring on connect / reconnect (handled in MainActivity + ScrcpyScreen).
                        val autoStartRowFocus = remember { androidx.compose.foundation.interaction.MutableInteractionSource() }
                        Row(
                            modifier = Modifier
                                .toggleable(
                                    value = autoStartMirroring,
                                    role = Role.Switch,
                                    interactionSource = autoStartRowFocus,
                                    indication = null,
                                    onValueChange = { checked ->
                                        autoStartMirroring = checked
                                        prefs.edit().putBoolean("scrcpy_auto_start", checked).apply()
                                    }
                                )
                                .fillMaxWidth()
                                .padding(vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f).padding(end = 16.dp)) {
                                Text(
                                    stringResource(R.string.settings_scrcpy_auto_start_title),
                                    fontWeight = FontWeight.Medium
                                )
                                Text(
                                    stringResource(R.string.settings_scrcpy_auto_start_subtitle),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Switch(
                                checked = autoStartMirroring,
                                interactionSource = autoStartRowFocus,
                                onCheckedChange = null)
                        }
        }

        Spacer(Modifier.height(16.dp))

        // -- Logs Settings Card (Expandable) -------------------------
        ExpandableSettingsCard(
            title = stringResource(R.string.settings_logs_title),
            subtitle = stringResource(R.string.settings_logs_subtitle),
            icon = Icons.AutoMirrored.Filled.Article,
            expanded = logsExpanded,
            onToggle = { logsExpanded = !logsExpanded }
        ) {
                        // Row is the D-pad stop; its focus shows as an oval ring on the switch only.
                        val switchRowFocus6 = remember { androidx.compose.foundation.interaction.MutableInteractionSource() }
                        Row(
                            modifier = Modifier.toggleable(
            value = loggingEnabled,
            enabled = true,
            role = Role.Switch,
            interactionSource = switchRowFocus6,
            indication = null,
            onValueChange = { checked ->
                                    loggingEnabled = checked
                                    AppLogger.enabled = checked
                                    prefs.edit().putBoolean("app_logging_enabled", checked).apply()
                                }
        )
                                .fillMaxWidth()
                                .padding(vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f).padding(end = 16.dp)) {
                                Text(
                                    stringResource(R.string.settings_enable_logging_title),
                                    fontWeight = FontWeight.Medium
                                )
                                Text(
                                    stringResource(R.string.settings_enable_logging_subtitle),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Switch(
                                checked = loggingEnabled,
                                interactionSource = switchRowFocus6,
                                onCheckedChange = null)
                        }

                        Spacer(Modifier.height(12.dp))

                        OutlinedButton(
                            onClick = {
                                val filename = "dioxamine_logs_${System.currentTimeMillis()}.zip"
                                exportLogsLauncher.launch(filename)
                            },
                            modifier = Modifier.fillMaxWidth(),
                            shape = androidx.compose.foundation.shape.RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Filled.FileDownload, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text(stringResource(R.string.settings_btn_export_all_logs))
                        }

                        Spacer(Modifier.height(8.dp))

                        OutlinedButton(
                            onClick = { showClearLogsDialog = true },
                            modifier = Modifier.fillMaxWidth(),
                            shape = androidx.compose.foundation.shape.RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.outlinedButtonColors(
                                contentColor = MaterialTheme.colorScheme.error
                            )
                        ) {
                            Icon(Icons.Filled.Delete, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text(stringResource(R.string.settings_btn_clear_logs))
                        }
        }

        Spacer(Modifier.height(16.dp))

        // -- Plugin Settings Card (Expandable) -----------------------
        ExpandableSettingsCard(
            title = stringResource(R.string.settings_plugins_title),
            subtitle = stringResource(R.string.settings_plugins_desc),
            icon = Icons.Filled.Extension,
            expanded = pluginExpanded,
            onToggle = { pluginExpanded = !pluginExpanded }
        ) {
                        // WebView Debugging Toggle
                        // Row is the D-pad stop; its focus shows as an oval ring on the switch only.
                        val switchRowFocus7 = remember { androidx.compose.foundation.interaction.MutableInteractionSource() }
                        Row(
                            modifier = Modifier.toggleable(
            value = pluginWebViewDebug,
            enabled = true,
            role = Role.Switch,
            interactionSource = switchRowFocus7,
            indication = null,
            onValueChange = { checked ->
                                    pluginWebViewDebug = checked
                                    prefs.edit().putBoolean("plugin_webview_debug", checked).apply()
                                }
        )
                                .fillMaxWidth()
                                .padding(vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f).padding(end = 16.dp)) {
                                Text(
                                    stringResource(R.string.settings_plugins_webview_debug_title),
                                    fontWeight = FontWeight.Medium
                                )
                                Text(
                                    stringResource(R.string.settings_plugins_webview_debug_desc),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Switch(
                                checked = pluginWebViewDebug,
                                interactionSource = switchRowFocus7,
                                onCheckedChange = null)
                        }

                        Text(
                            stringResource(R.string.settings_plugins_take_effect_hint),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.outline,
                            modifier = Modifier.padding(top = 4.dp)
                        )

                        HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp))

                        // Plugin Permissions Manager Tile
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    scope.launch { pluginRepo.refresh() }
                                    showPluginPermissionsDialog = true
                                }
                                .padding(vertical = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                modifier = Modifier.weight(1f).padding(end = 12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    Icons.Filled.Security,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(24.dp)
                                )
                                Spacer(Modifier.width(12.dp))
                                Column {
                                    Text(
                                        stringResource(R.string.settings_plugins_permissions_title),
                                        fontWeight = FontWeight.Medium
                                    )
                                    Text(
                                        stringResource(R.string.settings_plugins_permissions_desc),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            Button(
                                onClick = {
                                    scope.launch { pluginRepo.refresh() }
                                    showPluginPermissionsDialog = true
                                },
                                shape = androidx.compose.foundation.shape.RoundedCornerShape(8.dp),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                                // The whole row is already clickable/focusable; avoid a second D-pad stop.
                                modifier = Modifier.height(36.dp).focusProperties { canFocus = false }
                            ) {
                                Text(stringResource(R.string.settings_plugins_btn_manage), style = MaterialTheme.typography.bodySmall)
                            }
                        }
        }

        Spacer(Modifier.height(16.dp))

        // -- Miscellaneous Settings Card (Expandable) ----------------
        ExpandableSettingsCard(
            title = stringResource(R.string.settings_misc_title),
            subtitle = stringResource(R.string.settings_misc_desc),
            icon = Icons.Filled.Tune,
            expanded = miscExpanded,
            onToggle = { miscExpanded = !miscExpanded }
        ) {
                        // Row is the D-pad stop; its focus shows as an oval ring on the switch only.
                        val switchRowFocus8 = remember { androidx.compose.foundation.interaction.MutableInteractionSource() }
                        Row(
                            modifier = Modifier.toggleable(
            value = keepAlive,
            enabled = true,
            role = Role.Switch,
            interactionSource = switchRowFocus8,
            indication = null,
            onValueChange = { checked ->
                                    onToggleKeepAlive(checked)
                                }
        )
                                .fillMaxWidth()
                                .padding(vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f).padding(end = 16.dp)) {
                                Text(
                                    stringResource(R.string.settings_keep_alive_title),
                                    fontWeight = FontWeight.Medium
                                )
                                Text(
                                    stringResource(R.string.settings_keep_alive_desc),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Switch(
                                checked = keepAlive,
                                interactionSource = switchRowFocus8,
                                onCheckedChange = null)
                        }
        }

        Spacer(Modifier.height(16.dp))

        // -- About Card (Expandable) --------------------------------
        ExpandableSettingsCard(
            title = stringResource(R.string.settings_about_title),
            subtitle = stringResource(R.string.settings_about_desc),
            icon = Icons.Filled.Info,
            expanded = aboutExpanded,
            onToggle = { aboutExpanded = !aboutExpanded },
            contentHorizontalAlignment = Alignment.CenterHorizontally
        ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = "VIEWPORT",
                                style = MaterialTheme.typography.headlineMedium.copy(letterSpacing = 3.sp),
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = "VR",
                                style = MaterialTheme.typography.headlineMedium.copy(letterSpacing = 3.sp),
                                fontWeight = FontWeight.Light,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }

                        Spacer(Modifier.height(8.dp))

                        // Credit to the original app this is built on (Apache-2.0, see NOTICE).
                        Text(
                            text = stringResource(R.string.settings_about_based_on),
                            style = MaterialTheme.typography.bodyMedium.copy(
                                textDecoration = TextDecoration.Underline
                            ),
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.clickable { openUrl(BuildConfig.ORIGINAL_PROJECT_URL) }
                        )

                        Spacer(Modifier.height(4.dp))

                        Text(
                            text = "© ${BuildConfig.COPYRIGHT_YEAR} ${BuildConfig.AUTHOR}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        Spacer(Modifier.height(12.dp))

                        Row(
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IconButton(onClick = { openUrl(BuildConfig.GITHUB_URL) }) {
                                Icon(
                                    painter = painterResource(R.drawable.ic_gh),
                                    contentDescription = stringResource(R.string.cd_github),
                                    modifier = Modifier.size(24.dp),
                                    tint = MaterialTheme.colorScheme.onSurface
                                )
                            }
                            Spacer(Modifier.width(16.dp))
                            IconButton(onClick = { openUrl(BuildConfig.TELEGRAM_URL) }) {
                                Icon(
                                    painter = painterResource(R.drawable.ic_tg),
                                    contentDescription = stringResource(R.string.cd_telegram),
                                    modifier = Modifier.size(24.dp),
                                    tint = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }

                        Spacer(Modifier.height(12.dp))

                        Text(
                            text = stringResource(R.string.settings_about_version, BuildConfig.VERSION_NAME),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        Spacer(Modifier.height(8.dp))

                        Text(
                            text = stringResource(R.string.settings_about_donate),
                            style = MaterialTheme.typography.bodyMedium.copy(
                                textDecoration = TextDecoration.Underline
                            ),
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.clickable { openUrl(BuildConfig.DONATE_URL) }
                        )

                        Spacer(Modifier.height(8.dp))

                        Text(
                            text = stringResource(R.string.settings_about_source_code),
                            style = MaterialTheme.typography.bodyMedium.copy(
                                textDecoration = TextDecoration.Underline
                            ),
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.clickable { openUrl(BuildConfig.SOURCE_CODE_URL) }
                        )

                        Spacer(Modifier.height(8.dp))

                        Text(
                            text = stringResource(R.string.settings_about_documentation),
                            style = MaterialTheme.typography.bodyMedium.copy(
                                textDecoration = TextDecoration.Underline
                            ),
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.clickable { openUrl(BuildConfig.DOCUMENTATION_URL) }
                        )

                        Spacer(Modifier.height(8.dp))

                        Text(
                            text = if (isCheckingUpdate) {
                                stringResource(R.string.settings_about_checking_updates)
                            } else {
                                stringResource(R.string.settings_about_check_updates)
                            },
                            style = MaterialTheme.typography.bodyMedium.copy(
                                textDecoration = TextDecoration.Underline
                            ),
                            fontWeight = FontWeight.Bold,
                            color = if (isCheckingUpdate) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.primary,
                            modifier = Modifier.clickable(enabled = !isCheckingUpdate) {
                                isCheckingUpdate = true
                                Toast.makeText(context, context.getString(R.string.update_checking), Toast.LENGTH_SHORT).show()
                                scope.launch {
                                    val result = UpdateChecker.fetchLatestRelease()
                                    isCheckingUpdate = false
                                    result.onSuccess { release ->
                                        if (release.isNewer) {
                                            updateDialogRelease = release
                                        } else {
                                            Toast.makeText(context, context.getString(R.string.update_already_latest), Toast.LENGTH_SHORT).show()
                                        }
                                    }.onFailure { err ->
                                        val errorMsg = err.localizedMessage ?: "Unknown error"
                                        Toast.makeText(context, context.getString(R.string.update_check_failed, errorMsg), Toast.LENGTH_LONG).show()
                                    }
                                }
                            }
                        )
        }
    }

    if (showRegenDialog) {
        AlertDialog(
            onDismissRequest = { showRegenDialog = false },
            title = { Text(stringResource(R.string.dialog_regen_key_title)) },
            text = { Text(stringResource(R.string.dialog_regen_key_msg)) },
            confirmButton = {
                TextButton(onClick = {
                    vm.regenerateKey()
                    showRegenDialog = false
                }) { Text(stringResource(R.string.btn_regenerate)) }
            },
            dismissButton = {
                TextButton(onClick = { showRegenDialog = false }) { Text(stringResource(R.string.btn_cancel)) }
            }
        )
    }

    if (showClearLogsDialog) {
        AlertDialog(
            onDismissRequest = { showClearLogsDialog = false },
            title = { Text(stringResource(R.string.dialog_clear_logs_title)) },
            text = { Text(stringResource(R.string.dialog_clear_logs_msg)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        AppLogger.clearPersistedLogs()
                        showClearLogsDialog = false
                        Toast.makeText(context, context.getString(R.string.msg_logs_cleared), Toast.LENGTH_SHORT).show()
                    },
                    colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)
                ) { Text(stringResource(R.string.btn_clear)) }
            },
            dismissButton = {
                TextButton(onClick = { showClearLogsDialog = false }) { Text(stringResource(R.string.btn_cancel)) }
            }
        )
    }

    updateDialogRelease?.let { release ->
        AlertDialog(
            onDismissRequest = { updateDialogRelease = null },
            title = { Text(stringResource(R.string.update_dialog_title)) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = stringResource(
                            R.string.update_dialog_msg,
                            release.versionName,
                            BuildConfig.VERSION_NAME
                        ),
                        style = MaterialTheme.typography.bodyMedium
                    )
                    if (release.releaseNotes.isNotBlank()) {
                        Text(
                            text = release.releaseNotes.take(300).trim() + if (release.releaseNotes.length > 300) "…" else "",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    val url = release.downloadUrl
                    updateDialogRelease = null
                    openUrl(url)
                }) {
                    Text(stringResource(R.string.update_btn_download))
                }
            },
            dismissButton = {
                TextButton(onClick = { updateDialogRelease = null }) {
                    Text(stringResource(R.string.btn_cancel))
                }
            }
        )
    }

    if (showPluginPermissionsDialog) {
        PluginPermissionsDialog(
            plugins = installedPlugins,
            permissionStore = permissionStore,
            onDismiss = { showPluginPermissionsDialog = false }
        )
    }
}

@Composable
private fun PluginPermissionsDialog(
    plugins: List<PluginManifest>,
    permissionStore: PluginPermissionStore,
    onDismiss: () -> Unit
) {
    var triggerUpdate by remember { mutableStateOf(0) }

    AlertDialog(
        onDismissRequest = onDismiss,
        icon = {
            Icon(
                imageVector = Icons.Filled.Security,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(32.dp),
            )
        },
        title = {
            Text(
                stringResource(R.string.settings_plugins_permissions_title),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
            )
        },
        text = {
            if (plugins.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        stringResource(R.string.plugins_no_plugins),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 450.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    plugins.forEach { plugin ->
                        PluginPermissionItemCard(
                            plugin = plugin,
                            permissionStore = permissionStore,
                            triggerUpdate = triggerUpdate,
                            onPolicyChange = { triggerUpdate++ }
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.btn_done))
            }
        },
        dismissButton = {
            if (plugins.isNotEmpty()) {
                TextButton(
                    onClick = {
                        permissionStore.resetAll()
                        triggerUpdate++
                    }
                ) {
                    Text(stringResource(R.string.btn_reset_all), color = MaterialTheme.colorScheme.error)
                }
            }
        }
    )
}

@Composable
private fun PluginPermissionItemCard(
    plugin: PluginManifest,
    permissionStore: PluginPermissionStore,
    triggerUpdate: Int,
    onPolicyChange: () -> Unit
) {
    var expanded by remember(plugin.id) { mutableStateOf(false) }
    val declaredPermissions = remember(plugin.id) {
        plugin.permissions.allList().mapNotNull { PluginPermission.fromManifestString(it) }
    }

    Card(
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
        ),
        shape = androidx.compose.foundation.shape.RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { expanded = !expanded }
                    .padding(14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = plugin.name,
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        text = plugin.id,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Spacer(Modifier.width(8.dp))

                Icon(
                    imageVector = if (expanded) Icons.Filled.KeyboardArrowUp else Icons.Filled.KeyboardArrowDown,
                    contentDescription = stringResource(if (expanded) R.string.cd_collapse else R.string.cd_expand),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            AnimatedVisibility(visible = expanded) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    HorizontalDivider(
                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f),
                        modifier = Modifier.padding(horizontal = 14.dp)
                    )

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        if (declaredPermissions.isEmpty()) {
                            Text(
                                stringResource(R.string.settings_plugins_no_permissions),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.outline
                            )
                        } else {
                            declaredPermissions.forEachIndexed { index, perm ->
                                key(triggerUpdate, plugin.id, perm) {
                                    val currentPolicy = permissionStore.getPolicy(plugin.id, perm)

                                    PluginPermissionTile(
                                        permission = perm,
                                        currentPolicy = currentPolicy,
                                        onPolicyChange = { newPolicy ->
                                            permissionStore.setPolicy(plugin.id, perm, newPolicy)
                                            onPolicyChange()
                                        }
                                    )

                                    if (index < declaredPermissions.lastIndex) {
                                        HorizontalDivider(
                                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.25f),
                                            modifier = Modifier.padding(vertical = 4.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ExpandableSettingsCard(
    title: String,
    subtitle: String?,
    icon: ImageVector,
    expanded: Boolean,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier,
    contentHorizontalAlignment: Alignment.Horizontal = Alignment.Start,
    content: @Composable ColumnScope.() -> Unit
) {
    Card(modifier = modifier.fillMaxWidth()) {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onToggle)
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text(title, fontWeight = FontWeight.Bold)
                        if (subtitle != null) {
                            Text(
                                subtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
                val arrowRotation by androidx.compose.animation.core.animateFloatAsState(
                    targetValue = if (expanded) 180f else 0f,
                    animationSpec = androidx.compose.animation.core.tween(200, easing = androidx.compose.animation.core.FastOutSlowInEasing),
                    label = "expandArrow"
                )
                Icon(
                    imageVector = Icons.Filled.KeyboardArrowDown,
                    contentDescription = stringResource(if (expanded) R.string.cd_collapse else R.string.cd_expand),
                    modifier = Modifier.graphicsLayer { rotationZ = arrowRotation }
                )
            }

            AnimatedVisibility(
                visible = expanded,
                enter = androidx.compose.animation.expandVertically(
                    animationSpec = androidx.compose.animation.core.tween(220, easing = androidx.compose.animation.core.FastOutSlowInEasing)
                ) + androidx.compose.animation.fadeIn(androidx.compose.animation.core.tween(180, delayMillis = 40)),
                exit = androidx.compose.animation.shrinkVertically(
                    animationSpec = androidx.compose.animation.core.tween(180, easing = androidx.compose.animation.core.FastOutSlowInEasing)
                ) + androidx.compose.animation.fadeOut(androidx.compose.animation.core.tween(120))
            ) {
                Column {
                    HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp))

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalAlignment = contentHorizontalAlignment,
                        content = content
                    )
                }
            }
        }
    }
}
