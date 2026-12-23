/*
 * Copyright (C) 2025-2026 AxionOS Project
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.android.axion.sandbox.ui

import android.app.AxSandboxManager
import android.content.Context
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.graphics.drawable.Drawable
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Restore
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.android.axion.sandbox.R
import com.android.axion.sandbox.ui.components.BasePreference
import com.android.axion.sandbox.ui.components.PreferenceGroup
import com.android.axion.sandbox.ui.components.SandboxBottomSheet
import com.android.axion.sandbox.ui.components.SandboxIconButton
import com.android.axion.sandbox.ui.components.SandboxTonalButton
import com.android.axion.sandbox.ui.components.SearchField
import com.android.axion.sandbox.ui.components.SettingsList
import com.android.axion.sandbox.ui.components.SettingsScaffold
import com.android.axion.sandbox.ui.components.rememberClickSound
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private data class AllowlistEntry(
    val packageName: String,
    val label: String,
    val icon: Drawable?,
    val isInstalled: Boolean
)

private fun loadEntry(pm: PackageManager, packageName: String): AllowlistEntry = try {
    val info = pm.getApplicationInfo(packageName, PackageManager.MATCH_UNINSTALLED_PACKAGES)
    AllowlistEntry(packageName, info.loadLabel(pm).toString(), info.loadIcon(pm), true)
} catch (e: PackageManager.NameNotFoundException) {
    AllowlistEntry(packageName, packageName, null, false)
}

private suspend fun loadInstalledApps(context: Context): List<AllowlistEntry> =
    withContext(Dispatchers.IO) {
        val pm = context.packageManager
        pm.getInstalledApplications(0)
            .map { info: ApplicationInfo ->
                AllowlistEntry(info.packageName, info.loadLabel(pm).toString(), info.loadIcon(pm), true)
            }
            .sortedBy { it.label.lowercase() }
    }

/**
 * Lists the apps that see hidden apps everywhere, like Play services. Hidden apps are invisible
 * to every other user app, and other system apps only find them when they ask for them by name.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun VisibilityAllowlistScreen(onBackClick: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val sandboxManager = remember { context.getSystemService(AxSandboxManager::class.java) }
    var entries by remember { mutableStateOf<List<AllowlistEntry>?>(null) }
    var showPicker by rememberSaveable { mutableStateOf(false) }

    suspend fun reload() {
        val manager = sandboxManager ?: return
        entries = withContext(Dispatchers.IO) {
            val pm = context.packageManager
            manager.visibilityAllowlist.map { loadEntry(pm, it) }.sortedBy { it.label.lowercase() }
        }
    }

    fun update(packageNames: List<String>?) {
        val manager = sandboxManager ?: return
        scope.launch {
            withContext(Dispatchers.IO) { manager.setVisibilityAllowlist(packageNames) }
            reload()
        }
    }

    LaunchedEffect(Unit) { reload() }

    SettingsScaffold(
        title = stringResource(R.string.visibility_allowlist_title),
        onBack = onBackClick
    ) { paddingValues ->
        SettingsList(paddingValues) {
            item {
                Surface(
                    shape = MaterialTheme.shapes.largeIncreased,
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = stringResource(R.string.visibility_allowlist_explanation),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }

            item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    SandboxTonalButton(
                        text = stringResource(R.string.visibility_allowlist_add),
                        icon = Icons.Rounded.Add,
                        onClick = { showPicker = true },
                        modifier = Modifier.weight(1f)
                    )
                    SandboxTonalButton(
                        text = stringResource(R.string.visibility_allowlist_reset),
                        icon = Icons.Rounded.Restore,
                        onClick = { update(null) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            val current = entries
            if (current == null) {
                item {
                    Box(Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
                        LoadingIndicator()
                    }
                }
            } else if (current.isEmpty()) {
                item {
                    Text(
                        text = stringResource(R.string.visibility_allowlist_empty),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                }
            } else {
                item {
                    PreferenceGroup {
                        current.forEach { entry ->
                            item {
                                AllowlistRow(
                                    entry = entry,
                                    onRemove = {
                                        update(current.map { it.packageName } - entry.packageName)
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showPicker) {
        AllowlistPicker(
            excluded = entries.orEmpty().map { it.packageName }.toSet(),
            onPick = { packageName ->
                showPicker = false
                update(entries.orEmpty().map { it.packageName } + packageName)
            },
            onDismiss = { showPicker = false }
        )
    }
}

@Composable
private fun AllowlistRow(entry: AllowlistEntry, onRemove: () -> Unit) {
    BasePreference(
        title = entry.label,
        summary = if (entry.isInstalled) entry.packageName
            else stringResource(R.string.visibility_allowlist_not_installed, entry.packageName),
        leading = {
            Image(
                painter = rememberDrawablePainter(entry.icon),
                contentDescription = null,
                modifier = Modifier.size(40.dp)
            )
        },
        widget = {
            SandboxIconButton(
                icon = Icons.Rounded.Close,
                contentDescription = stringResource(R.string.visibility_allowlist_remove),
                onClick = onRemove
            )
        }
    )
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun AllowlistPicker(
    excluded: Set<String>,
    onPick: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val clickSound = rememberClickSound()
    var apps by remember { mutableStateOf<List<AllowlistEntry>?>(null) }
    var query by rememberSaveable { mutableStateOf("") }

    LaunchedEffect(Unit) { apps = loadInstalledApps(context) }

    SandboxBottomSheet(onDismiss = onDismiss) {
        Column(Modifier.fillMaxSize()) {
            SearchField(
                query = query,
                onQueryChange = { query = it },
                placeholder = stringResource(R.string.search_hint),
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
            )
            val loaded = apps
            if (loaded == null) {
                Box(Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
                    LoadingIndicator()
                }
            } else {
                val shown = loaded.filter {
                    it.packageName !in excluded && (query.isBlank() ||
                        it.label.contains(query, ignoreCase = true) ||
                        it.packageName.contains(query, ignoreCase = true))
                }
                LazyColumn(
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    items(shown, key = { it.packageName }) { entry ->
                        BasePreference(
                            title = entry.label,
                            summary = entry.packageName,
                            leading = {
                                Image(
                                    painter = rememberDrawablePainter(entry.icon),
                                    contentDescription = null,
                                    modifier = Modifier.size(40.dp)
                                )
                            },
                            modifier = Modifier.clickable {
                                clickSound()
                                onPick(entry.packageName)
                            }
                        )
                    }
                }
            }
        }
    }
}
