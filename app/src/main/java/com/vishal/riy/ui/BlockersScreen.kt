package com.vishal.riy.ui

import android.app.TimePickerDialog
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import android.text.format.DateFormat
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme.colorScheme
import androidx.compose.material3.MaterialTheme.typography
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.vishal.riy.R
import com.vishal.riy.blocker.SiteAddResult
import com.vishal.riy.blocker.SiteBlockStore
import com.vishal.riy.blocker.appblock.AppBlockEnforcer
import com.vishal.riy.blocker.appblock.AppBlockSchedule
import com.vishal.riy.blocker.appblock.AppBlockScheduler
import com.vishal.riy.blocker.appblock.AppBlockSnapshot
import com.vishal.riy.blocker.appblock.AppBlockStore
import com.vishal.riy.blocker.appblock.AppCatalog
import com.vishal.riy.blocker.appblock.BlockableApp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * BLOCKERS — the two permanent, explicit choices in one calm screen.
 *
 * Websites are saved forever and enforced by the DNS filter. Apps use a daily
 * closed window enforced by Device Owner suspension. Neither feature pretends
 * to work when its underlying mechanism is unavailable.
 */
@Composable
fun BlockersScreen(
    protectionActive: Boolean,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val siteStore = remember { SiteBlockStore(context) }
    val appStore = remember { AppBlockStore(context) }

    var sites by remember { mutableStateOf(siteStore.sites()) }
    var siteInput by remember { mutableStateOf("") }
    var siteMessage by remember { mutableStateOf<String?>(null) }
    var siteError by remember { mutableStateOf(false) }

    var schedule by remember { mutableStateOf(appStore.schedule()) }
    var snapshot by remember { mutableStateOf<AppBlockSnapshot?>(null) }
    var catalog by remember { mutableStateOf<List<BlockableApp>>(emptyList()) }
    var catalogLoaded by remember { mutableStateOf(false) }
    var exactAllowed by remember { mutableStateOf(AppBlockScheduler.canScheduleExact(context)) }

    var showAppPicker by remember { mutableStateOf(false) }
    var pickerSelection by remember { mutableStateOf<Set<String>>(emptySet()) }
    var appQuery by remember { mutableStateOf("") }

    fun applySchedule(next: AppBlockSchedule) {
        val safeNext = if (next.packages.isEmpty() || !next.windowValid) {
            next.copy(enabled = false)
        } else {
            next
        }
        schedule = safeNext
        appStore.save(safeNext)
        scope.launch {
            val applied = withContext(Dispatchers.IO) {
                val result = AppBlockEnforcer.apply(context)
                AppBlockScheduler.schedule(context, safeNext)
                result
            }
            snapshot = applied
            exactAllowed = AppBlockScheduler.canScheduleExact(context)
        }
    }

    fun addSite() {
        when (val result = siteStore.add(siteInput)) {
            is SiteAddResult.Added -> {
                sites = siteStore.sites()
                siteInput = ""
                siteError = false
                siteMessage = context.getString(R.string.blockers_website_added, result.domain)
            }
            is SiteAddResult.AlreadyBlocked -> {
                siteError = false
                siteMessage = context.getString(R.string.blockers_website_exists, result.domain)
            }
            SiteAddResult.Invalid -> {
                siteError = true
                siteMessage = context.getString(R.string.blockers_website_invalid)
            }
        }
    }

    LaunchedEffect(Unit) {
        catalog = withContext(Dispatchers.IO) { AppCatalog.launchableApps(context) }
        catalogLoaded = true
        snapshot = withContext(Dispatchers.IO) { AppBlockEnforcer.apply(context) }
        exactAllowed = AppBlockScheduler.canScheduleExact(context)
    }

    fun openTimePicker(initialMinute: Int, onPicked: (Int) -> Unit) {
        TimePickerDialog(
            context,
            { _, hour, minute -> onPicked(hour * 60 + minute) },
            initialMinute / 60,
            initialMinute % 60,
            DateFormat.is24HourFormat(context),
        ).show()
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(SciFiColors.Void),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = AppUI.ScreenPadding, vertical = 24.dp),
            verticalArrangement = Arrangement.spacedBy(AppUI.SectionGap),
        ) {
            Text(
                text = stringResource(R.string.blockers_title),
                style = typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = SciFiColors.Telemetry,
            )
            Text(
                text = stringResource(R.string.blockers_subtitle),
                style = typography.bodyMedium,
                color = colorScheme.onSurfaceVariant,
            )

            WebsiteBlockerCard(
                sites = sites,
                input = siteInput,
                message = siteMessage,
                isError = siteError,
                protectionActive = protectionActive,
                onInputChange = {
                    siteInput = it
                    siteMessage = null
                    siteError = false
                },
                onAdd = ::addSite,
                onRemove = { domain ->
                    siteStore.remove(domain)
                    sites = siteStore.sites()
                    siteMessage = null
                },
            )

            AppBlockerCard(
                schedule = schedule,
                snapshot = snapshot,
                catalog = catalog,
                exactAllowed = exactAllowed,
                onToggle = { enabled -> applySchedule(schedule.copy(enabled = enabled)) },
                onAddApps = {
                    pickerSelection = schedule.packages.toSet()
                    appQuery = ""
                    showAppPicker = true
                },
                onRemoveApp = { packageName ->
                    applySchedule(schedule.copy(packages = schedule.packages - packageName))
                },
                onOpenExactAlarmSettings = {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                        runCatching {
                            context.startActivity(
                                Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM)
                                    .setData(Uri.parse("package:${context.packageName}")),
                            )
                        }
                    }
                },
                onPickStart = { openTimePicker(schedule.startMinute) { applySchedule(schedule.copy(startMinute = it)) } },
                onPickEnd = { openTimePicker(schedule.endMinute) { applySchedule(schedule.copy(endMinute = it)) } },
            )
        }
    }

    if (showAppPicker) {
        val filtered = catalog.filter {
            appQuery.isBlank() ||
                it.label.contains(appQuery, ignoreCase = true) ||
                it.packageName.contains(appQuery, ignoreCase = true)
        }
        AlertDialog(
            onDismissRequest = { showAppPicker = false },
            title = { Text(stringResource(R.string.blockers_apps_add_title)) },
            text = {
                Column {
                    OutlinedTextField(
                        value = appQuery,
                        onValueChange = { appQuery = it },
                        label = { Text(stringResource(R.string.blockers_apps_search)) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Spacer(Modifier.height(10.dp))
                    if (!catalogLoaded) {
                        Text(
                            text = stringResource(R.string.blockers_apps_loading),
                            style = typography.bodySmall,
                            color = colorScheme.onSurfaceVariant,
                        )
                    } else if (filtered.isEmpty()) {
                        Text(
                            text = stringResource(R.string.blockers_apps_empty_catalog),
                            style = typography.bodySmall,
                            color = colorScheme.onSurfaceVariant,
                        )
                    } else {
                        LazyColumn(modifier = Modifier.heightIn(max = 360.dp)) {
                            items(filtered, key = { it.packageName }) { app ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Checkbox(
                                        checked = app.packageName in pickerSelection,
                                        onCheckedChange = { checked ->
                                            pickerSelection = if (checked) {
                                                pickerSelection + app.packageName
                                            } else {
                                                pickerSelection - app.packageName
                                            }
                                        },
                                    )
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(text = app.label, style = typography.bodyMedium)
                                        Text(
                                            text = app.packageName,
                                            style = typography.labelSmall,
                                            color = colorScheme.onSurfaceVariant,
                                        )
                                    }
                                }
                            }
                        }
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = stringResource(R.string.blockers_apps_system_excluded),
                        style = typography.bodySmall,
                        color = colorScheme.onSurfaceVariant,
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    applySchedule(schedule.copy(packages = pickerSelection.toList().sorted()))
                    showAppPicker = false
                }) { Text(stringResource(R.string.blockers_apps_save)) }
            },
            dismissButton = {
                TextButton(onClick = { showAppPicker = false }) {
                    Text(stringResource(R.string.blockers_apps_cancel))
                }
            },
        )
    }
}

@Composable
private fun WebsiteBlockerCard(
    sites: List<String>,
    input: String,
    message: String?,
    isError: Boolean,
    protectionActive: Boolean,
    onInputChange: (String) -> Unit,
    onAdd: () -> Unit,
    onRemove: (String) -> Unit,
) {
    SectionCard(container = SciFiColors.Console) {
        SectionLabel(stringResource(R.string.blockers_websites_title))
        Spacer(Modifier.height(6.dp))
        Text(
            text = stringResource(R.string.blockers_websites_desc),
            style = typography.bodySmall,
            color = colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(12.dp))
        StatusDot(
            text = stringResource(
                if (protectionActive) R.string.blockers_website_active
                else R.string.blockers_website_inactive,
            ),
            color = if (protectionActive) SciFiColors.GoGreen else SciFiColors.SolarAmber,
        )
        Spacer(Modifier.height(12.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            OutlinedTextField(
                value = input,
                onValueChange = onInputChange,
                label = { Text(stringResource(R.string.blockers_website_hint)) },
                singleLine = true,
                isError = isError,
                modifier = Modifier.weight(1f),
            )
            Button(onClick = onAdd, enabled = input.isNotBlank()) {
                Text(stringResource(R.string.blockers_website_add))
            }
        }
        if (message != null) {
            Spacer(Modifier.height(6.dp))
            Text(
                text = message,
                style = typography.bodySmall,
                color = if (isError) colorScheme.error else SciFiColors.GoGreen,
            )
        }
        Spacer(Modifier.height(6.dp))
        Text(
            text = stringResource(R.string.blockers_website_subdomains),
            style = typography.labelSmall,
            color = colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(14.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            SectionLabel(stringResource(R.string.blockers_website_saved))
            Text(
                text = stringResource(R.string.blockers_website_count, sites.size),
                style = typography.labelSmall,
                color = colorScheme.onSurfaceVariant,
            )
        }
        Spacer(Modifier.height(4.dp))
        if (sites.isEmpty()) {
            Text(
                text = stringResource(R.string.blockers_website_empty),
                style = typography.bodySmall,
                color = colorScheme.onSurfaceVariant,
            )
        } else {
            sites.forEachIndexed { index, site ->
                if (index > 0) {
                    HorizontalDivider(
                        modifier = Modifier.padding(vertical = 2.dp),
                        color = colorScheme.onSurfaceVariant.copy(alpha = 0.15f),
                    )
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = site,
                        style = typography.bodyMedium,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.weight(1f),
                    )
                    TextButton(onClick = { onRemove(site) }) {
                        Text(
                            text = stringResource(R.string.blockers_website_remove),
                            style = typography.labelSmall,
                            color = colorScheme.error,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AppBlockerCard(
    schedule: AppBlockSchedule,
    snapshot: AppBlockSnapshot?,
    catalog: List<BlockableApp>,
    exactAllowed: Boolean,
    onToggle: (Boolean) -> Unit,
    onAddApps: () -> Unit,
    onRemoveApp: (String) -> Unit,
    onOpenExactAlarmSettings: () -> Unit,
    onPickStart: () -> Unit,
    onPickEnd: () -> Unit,
) {
    SectionCard(container = SciFiColors.Console) {
        SectionLabel(stringResource(R.string.blockers_apps_title))
        Spacer(Modifier.height(6.dp))
        Text(
            text = stringResource(R.string.blockers_apps_desc),
            style = typography.bodySmall,
            color = colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(12.dp))

        if (snapshot == null) {
            Text(
                text = stringResource(R.string.blockers_apps_loading),
                style = typography.bodySmall,
                color = colorScheme.onSurfaceVariant,
            )
            return@SectionCard
        }

        if (!snapshot.owner) {
            StatusLine(
                label = stringResource(R.string.blockers_apps_owner_required),
                detail = stringResource(R.string.blockers_apps_owner_detail),
                color = SciFiColors.SolarAmber,
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = stringResource(R.string.blockers_apps_owner_how),
                style = typography.bodySmall,
                color = colorScheme.onSurfaceVariant,
            )
            return@SectionCard
        }

        val safeActive = schedule.active
        val status = when {
            snapshot.restrictionActive -> Triple(
                stringResource(R.string.blockers_apps_restricted),
                stringResource(R.string.blockers_apps_restricted_detail),
                SciFiColors.SolarAmber,
            )
            !safeActive -> Triple(
                stringResource(R.string.blockers_apps_off),
                stringResource(R.string.blockers_apps_off_detail),
                colorScheme.onSurfaceVariant,
            )
            snapshot.blockedNow && snapshot.verified -> Triple(
                stringResource(R.string.blockers_apps_blocked_now),
                stringResource(R.string.blockers_apps_blocked_until, schedule.endLabel()),
                SciFiColors.GoGreen,
            )
            snapshot.blockedNow -> Triple(
                stringResource(R.string.blockers_apps_blocked_now),
                stringResource(R.string.blockers_apps_not_verified),
                SciFiColors.SolarAmber,
            )
            else -> Triple(
                stringResource(R.string.blockers_apps_allowed_now),
                stringResource(R.string.blockers_apps_allowed_until, schedule.startLabel()),
                SciFiColors.GoGreen,
            )
        }
        StatusLine(label = status.first, detail = status.second, color = status.third)

        if (snapshot.blockedNow && snapshot.verified) {
            Spacer(Modifier.height(4.dp))
            Text(
                text = stringResource(
                    R.string.blockers_apps_verified,
                    snapshot.suspended.size,
                    snapshot.schedule.packages.size,
                ),
                style = typography.labelSmall,
                color = colorScheme.onSurfaceVariant,
            )
        }

        Spacer(Modifier.height(16.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            SectionLabel(stringResource(R.string.blockers_apps_window_title))
            if (schedule.crossesMidnight()) {
                Text(
                    text = stringResource(R.string.blockers_apps_next_day),
                    style = typography.labelSmall,
                    color = colorScheme.onSurfaceVariant,
                )
            }
        }
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            TimeButton(
                label = stringResource(R.string.blockers_apps_from),
                time = schedule.startLabel(),
                onClick = onPickStart,
                modifier = Modifier.weight(1f),
            )
            TimeButton(
                label = stringResource(R.string.blockers_apps_to),
                time = schedule.endLabel(),
                onClick = onPickEnd,
                modifier = Modifier.weight(1f),
            )
        }
        if (!schedule.windowValid) {
            Spacer(Modifier.height(6.dp))
            Text(
                text = stringResource(R.string.blockers_apps_window_invalid),
                style = typography.bodySmall,
                color = colorScheme.error,
            )
        }

        Spacer(Modifier.height(16.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.blockers_apps_enabled),
                    style = typography.titleSmall,
                )
                Text(
                    text = stringResource(R.string.blockers_apps_count, schedule.packages.size),
                    style = typography.bodySmall,
                    color = colorScheme.onSurfaceVariant,
                )
            }
            Switch(
                checked = schedule.enabled && schedule.active,
                onCheckedChange = onToggle,
                enabled = schedule.packages.isNotEmpty() && schedule.windowValid,
            )
        }

        Spacer(Modifier.height(10.dp))
        if (schedule.packages.isEmpty()) {
            Text(
                text = stringResource(R.string.blockers_apps_no_apps),
                style = typography.bodySmall,
                color = colorScheme.onSurfaceVariant,
            )
        } else {
            schedule.packages.forEach { packageName ->
                val label = catalog.firstOrNull { it.packageName == packageName }?.label ?: packageName
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = label,
                        style = typography.bodyMedium,
                        modifier = Modifier.weight(1f),
                    )
                    TextButton(onClick = { onRemoveApp(packageName) }) {
                        Text(
                            text = stringResource(R.string.blockers_apps_remove),
                            style = typography.labelSmall,
                            color = colorScheme.error,
                        )
                    }
                }
            }
        }
        Spacer(Modifier.height(6.dp))
        OutlinedButton(onClick = onAddApps, modifier = Modifier.fillMaxWidth()) {
            Text(stringResource(R.string.blockers_apps_add))
        }

        if (schedule.active && !exactAllowed) {
            Spacer(Modifier.height(12.dp))
            Text(
                text = stringResource(R.string.blockers_apps_exact_delayed),
                style = typography.bodySmall,
                color = SciFiColors.SolarAmber,
            )
            TextButton(onClick = onOpenExactAlarmSettings) {
                Text(stringResource(R.string.blockers_apps_exact_allow))
            }
        }
    }
}

@Composable
private fun TimeButton(
    label: String,
    time: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    OutlinedButton(onClick = onClick, modifier = modifier) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = label,
                style = typography.labelSmall,
                color = colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = time,
                style = typography.titleMedium,
                fontWeight = FontWeight.Bold,
            )
        }
    }
}

@Composable
private fun StatusDot(text: String, color: Color) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(8.dp).background(color, CircleShape))
        Spacer(Modifier.width(8.dp))
        Text(
            text = text,
            style = typography.bodySmall,
            color = colorScheme.onSurfaceVariant,
        )
    }
}
