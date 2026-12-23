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
@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)

package com.android.axion.sandbox.ui

import android.app.AxSandboxManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.LauncherApps
import android.graphics.Bitmap
import android.graphics.drawable.Animatable
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.ColorDrawable
import android.graphics.drawable.Drawable
import android.net.Uri
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.os.UserHandle
import android.provider.Settings
import android.text.format.DateUtils
import android.util.IconDrawableFactory
import android.util.Log
import android.util.LruCache
import android.view.View
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Accessibility
import androidx.compose.material.icons.rounded.Adb
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Android
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.DeveloperMode
import androidx.compose.material.icons.rounded.EnhancedEncryption
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.FolderOff
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.HideSource
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.NotificationsNone
import androidx.compose.material.icons.rounded.PublicOff
import androidx.compose.material.icons.rounded.Restore
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Usb
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledIconToggleButton
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.LargeFlexibleTopAppBar
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberTopAppBarState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.RememberObserver
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.asAndroidColorFilter
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.painter.BitmapPainter
import androidx.compose.ui.graphics.painter.ColorPainter
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.withSave
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.core.graphics.drawable.toBitmap
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import com.android.axion.sandbox.R
import com.android.axion.sandbox.ui.components.ClickablePreference
import com.android.axion.sandbox.ui.components.CountChip
import com.android.axion.sandbox.ui.components.EmptyState
import com.android.axion.sandbox.ui.components.PreferenceGroup
import com.android.axion.sandbox.ui.components.ProvideIconStyle
import com.android.axion.sandbox.ui.components.SandboxBottomSheet
import com.android.axion.sandbox.ui.components.SandboxIconButton
import com.android.axion.sandbox.ui.components.SandboxSwitch
import com.android.axion.sandbox.ui.components.SandboxTextButton
import com.android.axion.sandbox.ui.components.SandboxTonalButton
import com.android.axion.sandbox.ui.components.SearchField
import com.android.axion.sandbox.ui.components.SwitchPreference
import com.android.axion.sandbox.ui.components.rememberClickSound
import com.android.axion.sandbox.ui.theme.segmented
import com.android.internal.app.HiddenNotificationInfo
import com.android.internal.app.IHiddenNotificationListener
import kotlin.OptIn
import kotlin.math.roundToInt
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

private const val TAG = "SandboxApp"
private const val SANDBOX_CONFIG_KEY = "sandbox_config"

data class AppInfo(
    val packageName: String,
    val label: String,
    val iconPainter: Painter = EmptyPainter,
    val uid: Int,
    val isLocked: Boolean,
    val isHidden: Boolean,
    val isLauncherHidden: Boolean,
    val isSandboxed: Boolean,
    val isSystem: Boolean = false,
    val userId: Int = 0,
    val isClone: Boolean = false
) {
    val key: String get() = "${packageName}_$userId"
}

private data class UserSandboxPackages(
    val locked: Set<String> = emptySet(),
    val hidden: Set<String> = emptySet(),
    val launcherHidden: Set<String> = emptySet(),
    val sandboxed: Set<String> = emptySet()
)

private fun AxSandboxManager?.getUserPackages(userId: Int): UserSandboxPackages {
    if (this == null) return UserSandboxPackages()
    try {
        val locked = getLockedPackages(userId)?.toSet() ?: emptySet()
        val hidden = getHiddenPackages(userId)?.toSet() ?: emptySet()
        val launcherHidden = getHiddenFromLauncherPackages(userId)?.toSet() ?: emptySet()
        val sandboxed = getSandboxedPackages(userId)?.toSet() ?: emptySet()
        return UserSandboxPackages(locked, hidden, launcherHidden, sandboxed)
    } catch (e: Exception) {
        return UserSandboxPackages()
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun SandboxApp(
    onSettingsClick: () -> Unit = {},
    isSearchExpanded: Boolean = false,
    onSearchExpandedChange: (Boolean) -> Unit = {},
    isPrivateUnlocked: Boolean = false,
    onUnlockRequest: () -> Unit = {},
    isPrivateAreaExpanded: Boolean = false,
    onPrivateAreaExpandChange: (Boolean) -> Unit = {},
    isSecuritySetup: Boolean = false,
    onSetupSecurity: () -> Unit = {},
    selectedTabIndex: Int = 0,
    onTabIndexChange: (Int) -> Unit = {},
    isPickingFiles: Boolean = false,
    onPickingFilesChange: (Boolean) -> Unit = {}
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val lifecycleOwner = LocalLifecycleOwner.current

    val appsState = rememberAppList()
    var refreshKey by remember { mutableStateOf(0) }
    val sandboxManager = remember { context.getSystemService(Context.AX_SANDBOX_SERVICE) as? AxSandboxManager }

    val density = LocalDensity.current
    val iconTargetPx = remember(density) { with(density) { 52.dp.roundToPx() } }

    val apps by produceState<List<AppInfo>>(initialValue = emptyList(), appsState.value, refreshKey) {
        if (appsState.value.isEmpty()) {
            value = emptyList()
            return@produceState
        }
        withContext(Dispatchers.Default) {
            val userPackagesMap = appsState.value
                .map { it.userId }
                .distinct()
                .associateWith { userId -> sandboxManager.getUserPackages(userId) }

            val iconDrawableFactory = IconDrawableFactory.newInstance(context)

            suspend fun processEntries(entries: List<AppEntry>): List<AppInfo> = coroutineScope {
                // chunked(0) throws; a list with no user (or no system) apps is valid.
                if (entries.isEmpty()) return@coroutineScope emptyList()
                val parallelism = Runtime.getRuntime().availableProcessors().coerceIn(2, 6)
                val chunkSize = (entries.size + parallelism - 1) / parallelism
                entries.chunked(chunkSize).map { chunk ->
                    async(Dispatchers.Default) {
                        chunk.map { entry ->
                            val userPkgs = userPackagesMap[entry.userId] ?: UserSandboxPackages()
                            val painter = AppIconCache.loadIconPainter(
                                packageName = entry.packageName,
                                userId = entry.userId,
                                icon = entry.icon,
                                iconDrawableFactory = iconDrawableFactory,
                                targetPx = iconTargetPx
                            )
                            AppInfo(
                                packageName = entry.packageName,
                                label = entry.label,
                                iconPainter = painter,
                                uid = 0,
                                isLocked = userPkgs.locked.contains(entry.packageName),
                                isHidden = userPkgs.hidden.contains(entry.packageName),
                                isLauncherHidden = userPkgs.launcherHidden.contains(entry.packageName),
                                isSandboxed = userPkgs.sandboxed.contains(entry.packageName),
                                isSystem = entry.isSystem,
                                userId = entry.userId,
                                isClone = entry.isClone
                            )
                        }
                    }
                }.awaitAll().flatten()
            }

            val (regularEntries, systemEntries) = appsState.value.partition { !it.isSystem }
            val regularApps = processEntries(regularEntries)
            value = regularApps

            val systemApps = processEntries(systemEntries)
            value = (regularApps + systemApps).sortedBy { it.label.lowercase() }
        }
    }
    val isLoading = apps.isEmpty()
    var searchQuery by rememberSaveable { mutableStateOf("") }

    val pagerState = rememberPagerState(
        initialPage = selectedTabIndex,
        pageCount = { 3 }
    )
    val vaultToolbarState = remember { VaultToolbarState() }
    val isVaultPage = pagerState.currentPage == 2 && isPrivateUnlocked
    val isVaultMultiSelect = isVaultPage && vaultToolbarState.isMultiSelectMode

    LaunchedEffect(pagerState.currentPage) {
        onTabIndexChange(pagerState.currentPage)
        if (pagerState.currentPage != 2) {
            vaultToolbarState.clearSelection()
        }
    }

    BackHandler(enabled = isVaultMultiSelect) {
        vaultToolbarState.clearSelection()
    }
    val reloadApps: () -> Unit = { refreshKey++ }

    ObserveSecureSetting(SANDBOX_CONFIG_KEY) { reloadApps() }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                reloadApps()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    val filteredApps = remember(apps, searchQuery) {
        if (searchQuery.isEmpty()) apps
        else apps.filter {
            it.label.contains(searchQuery, ignoreCase = true) ||
            it.packageName.contains(searchQuery, ignoreCase = true)
        }
    }

    var notificationCount by remember { mutableStateOf(0) }

    DisposableEffect(Unit) {
        val sandboxManager = context.getSystemService(Context.AX_SANDBOX_SERVICE) as? android.app.AxSandboxManager
        val activeKeys = HashSet<String>()

        val listener = object : IHiddenNotificationListener.Stub() {
            override fun onHiddenNotificationPosted(info: HiddenNotificationInfo) {
                val key = info.key ?: return
                scope.launch(Dispatchers.Main) {
                    if (activeKeys.add(key)) {
                        notificationCount = activeKeys.size
                    }
                }
            }

            override fun onHiddenNotificationRemoved(key: String) {
                scope.launch(Dispatchers.Main) {
                    if (activeKeys.remove(key)) {
                        notificationCount = activeKeys.size
                    }
                }
            }
        }

        try {
            sandboxManager?.registerHiddenNotificationListener(listener)
            scope.launch(Dispatchers.IO) {
                val keys = sandboxManager?.hiddenNotifications?.mapNotNull { it.key } ?: emptyList()
                withContext(Dispatchers.Main) {
                    activeKeys.clear()
                    activeKeys.addAll(keys)
                    notificationCount = activeKeys.size
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Failed to register notification listener", e)
        }

        onDispose {
            try {
                sandboxManager?.unregisterHiddenNotificationListener(listener)
            } catch (e: Exception) {
                Log.e(TAG, "Failed to unregister notification listener", e)
            }
        }
    }

    ProvideIconStyle {
        run {
            val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior(rememberTopAppBarState())
            val container = MaterialTheme.colorScheme.surfaceContainer
            val clickSound = rememberClickSound()

            Scaffold(
                modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
                containerColor = container,
                topBar = {
                    LargeFlexibleTopAppBar(
                        title = {
                            if (isSearchExpanded) {
                                SearchField(
                                    query = searchQuery,
                                    onQueryChange = { searchQuery = it },
                                    placeholder = stringResource(R.string.search_hint),
                                    modifier = Modifier.padding(end = 8.dp)
                                )
                            } else {
                                Text(
                                    text = stringResource(R.string.sandbox_title),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        },
                        actions = {
                            FilledIconToggleButton(
                                checked = isSearchExpanded,
                                onCheckedChange = {
                                    clickSound()
                                    onSearchExpandedChange(it)
                                    if (!it) searchQuery = ""
                                },
                                shape = IconButtonDefaults.smallRoundShape,
                                colors = IconButtonDefaults.filledIconToggleButtonColors(
                                    containerColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                                    contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    checkedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                    checkedContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            ) {
                                Icon(
                                    imageVector = if (isSearchExpanded) Icons.Rounded.Close else Icons.Rounded.Search,
                                    contentDescription = stringResource(R.string.action_search)
                                )
                            }

                            BadgedBox(
                                badge = {
                                    if (notificationCount > 0) {
                                        Badge(modifier = Modifier.offset(x = (-6).dp, y = 6.dp)) {
                                            Text(if (notificationCount > 9) "9+" else notificationCount.toString())
                                        }
                                    }
                                }
                            ) {
                                SandboxIconButton(
                                    icon = if (notificationCount > 0) Icons.Rounded.Notifications else Icons.Rounded.NotificationsNone,
                                    contentDescription = stringResource(R.string.action_notifications),
                                    onClick = { scope.launch { pagerState.animateScrollToPage(1) } },
                                    colors = IconButtonDefaults.filledTonalIconButtonColors(
                                        containerColor = if (notificationCount > 0)
                                            MaterialTheme.colorScheme.primaryContainer
                                        else
                                            MaterialTheme.colorScheme.surfaceContainerHighest,
                                        contentColor = if (notificationCount > 0)
                                            MaterialTheme.colorScheme.onPrimaryContainer
                                        else
                                            MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                )
                            }

                            SandboxIconButton(
                                icon = Icons.Rounded.Settings,
                                contentDescription = stringResource(R.string.action_settings),
                                onClick = onSettingsClick,
                                modifier = Modifier.padding(end = 4.dp)
                            )
                        },
                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor = container,
                            scrolledContainerColor = container
                        ),
                        scrollBehavior = scrollBehavior
                    )
                }
            ) { paddingValues ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(top = paddingValues.calculateTopPadding())
                ) {
                    HorizontalPager(
                        state = pagerState,
                        userScrollEnabled = !isVaultMultiSelect,
                        modifier = Modifier.fillMaxSize()
                    ) { page ->
                        when (page) {
                            0 -> AppsTab(
                                apps = filteredApps,
                                isLoading = isLoading,
                                isPrivateAreaExpanded = isPrivateAreaExpanded,
                                onPrivateAreaExpandChange = onPrivateAreaExpandChange,
                                onUnlockRequest = onUnlockRequest,
                                isPrivateUnlocked = isPrivateUnlocked,
                                isSecuritySetup = isSecuritySetup,
                                onSetupSecurity = onSetupSecurity
                            )
                            1 -> NotificationsTab(
                                isUnlocked = isPrivateUnlocked,
                                onUnlockRequest = onUnlockRequest
                            )
                            2 -> VaultTab(
                                isUnlocked = isPrivateUnlocked,
                                onUnlockRequest = onUnlockRequest,
                                onPickingFilesChange = onPickingFilesChange,
                                toolbarState = vaultToolbarState
                            )
                        }
                    }

                    SandboxBottomFloatingBar(
                        selectedTab = pagerState.currentPage,
                        onTabSelected = { index ->
                            scope.launch { pagerState.animateScrollToPage(index) }
                        },
                        notificationCount = notificationCount,
                        showVaultImportFab = isVaultPage && !isVaultMultiSelect,
                        onVaultImportClick = { vaultToolbarState.triggerImport() },
                        isVaultMultiSelect = isVaultMultiSelect,
                        vaultSelectedCount = vaultToolbarState.selectedCount,
                        onClearVaultSelection = { vaultToolbarState.clearSelection() },
                        onRestoreVaultSelection = { vaultToolbarState.requestRestore() },
                        onDeleteVaultSelection = { vaultToolbarState.requestDelete() },
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .navigationBarsPadding()
                            .padding(horizontal = 16.dp)
                            .padding(bottom = 16.dp)
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun SandboxBottomFloatingBar(
    selectedTab: Int,
    onTabSelected: (Int) -> Unit,
    notificationCount: Int,
    showVaultImportFab: Boolean,
    onVaultImportClick: () -> Unit,
    isVaultMultiSelect: Boolean,
    vaultSelectedCount: Int,
    onClearVaultSelection: () -> Unit,
    onRestoreVaultSelection: () -> Unit,
    onDeleteVaultSelection: () -> Unit,
    modifier: Modifier = Modifier
) {
    val motionScheme = MaterialTheme.motionScheme
    val clickSound = rememberClickSound()
    val visibleState = remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        visibleState.value = true
    }

    val offsetY by animateFloatAsState(
        targetValue = if (visibleState.value) 0f else 120f,
        animationSpec = tween(
            durationMillis = 500,
            easing = CubicBezierEasing(0.34f, 1.56f, 0.64f, 1f)
        ),
        label = "m3eToolbarSlideUp"
    )
    val alpha by animateFloatAsState(
        targetValue = if (visibleState.value) 1f else 0f,
        animationSpec = tween(durationMillis = 350),
        label = "m3eToolbarFadeIn"
    )
    var displayedSelectedCount by remember { mutableIntStateOf(vaultSelectedCount.coerceAtLeast(1)) }
    if (vaultSelectedCount > 0) {
        displayedSelectedCount = vaultSelectedCount
    }

    AnimatedContent(
        targetState = isVaultMultiSelect,
        transitionSpec = {
            (fadeIn(motionScheme.defaultEffectsSpec()) +
                scaleIn(initialScale = 0.92f, animationSpec = motionScheme.defaultSpatialSpec()))
                .togetherWith(
                    fadeOut(motionScheme.fastEffectsSpec()) +
                        scaleOut(targetScale = 0.92f, animationSpec = motionScheme.fastSpatialSpec())
                )
        },
        contentAlignment = Alignment.Center,
        label = "sandboxBottomBarMode",
        modifier = modifier.graphicsLayer {
            translationY = offsetY
            this.alpha = alpha
        }
    ) { multiSelect ->
        if (multiSelect) {
            VaultSelectionFloatingToolbar(
                selectedCount = displayedSelectedCount,
                onClearSelection = onClearVaultSelection,
                onRestoreClick = onRestoreVaultSelection,
                onDeleteClick = onDeleteVaultSelection
            )
        } else {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                FloatingTabToolbar(
                    selectedTab = selectedTab,
                    onTabSelected = { index ->
                        if (index != selectedTab) clickSound()
                        onTabSelected(index)
                    },
                    notificationCount = notificationCount
                )
                AnimatedVisibility(
                    visible = showVaultImportFab,
                    enter = fadeIn(motionScheme.defaultEffectsSpec()) +
                        scaleIn(initialScale = 0.8f, animationSpec = motionScheme.defaultSpatialSpec()) +
                        expandHorizontally(
                            animationSpec = motionScheme.defaultSpatialSpec(),
                            expandFrom = Alignment.Start
                        ),
                    exit = fadeOut(motionScheme.fastEffectsSpec()) +
                        scaleOut(targetScale = 0.8f, animationSpec = motionScheme.fastSpatialSpec()) +
                        shrinkHorizontally(
                            animationSpec = motionScheme.fastSpatialSpec(),
                            shrinkTowards = Alignment.Start
                        )
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Spacer(modifier = Modifier.width(12.dp))
                        FloatingActionButton(
                            onClick = {
                                clickSound()
                                onVaultImportClick()
                            },
                            containerColor = MaterialTheme.colorScheme.primaryContainer,
                            contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                            shape = MaterialTheme.shapes.large,
                            elevation = FloatingActionButtonDefaults.elevation(
                                defaultElevation = 3.dp,
                                pressedElevation = 6.dp
                            )
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Add,
                                contentDescription = stringResource(R.string.action_import_vault)
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun VaultSelectionFloatingToolbar(
    selectedCount: Int,
    onClearSelection: () -> Unit,
    onRestoreClick: () -> Unit,
    onDeleteClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = CircleShape,
        color = MaterialTheme.colorScheme.surfaceContainerHighest,
        shadowElevation = 3.dp,
        modifier = modifier.height(64.dp)
    ) {
        Row(
            modifier = Modifier
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            SandboxIconButton(
                icon = Icons.Rounded.Close,
                contentDescription = stringResource(R.string.action_cancel),
                onClick = onClearSelection,
                colors = IconButtonDefaults.filledTonalIconButtonColors(
                    containerColor = MaterialTheme.colorScheme.surfaceBright,
                    contentColor = MaterialTheme.colorScheme.onSurface
                ),
                modifier = Modifier.size(48.dp)
            )

            Text(
                text = selectedCount.toString(),
                style = MaterialTheme.typography.titleMediumEmphasized,
                color = MaterialTheme.colorScheme.primary,
                maxLines = 1,
                modifier = Modifier.padding(horizontal = 6.dp)
            )

            SandboxTonalButton(
                text = stringResource(R.string.action_restore),
                icon = Icons.Rounded.Restore,
                onClick = onRestoreClick,
                contentPadding = PaddingValues(horizontal = 16.dp),
                colors = ButtonDefaults.filledTonalButtonColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                ),
                modifier = Modifier.height(48.dp)
            )

            SandboxTonalButton(
                text = stringResource(R.string.action_delete),
                icon = Icons.Rounded.Delete,
                onClick = onDeleteClick,
                contentPadding = PaddingValues(horizontal = 16.dp),
                colors = ButtonDefaults.filledTonalButtonColors(
                    containerColor = MaterialTheme.colorScheme.errorContainer,
                    contentColor = MaterialTheme.colorScheme.onErrorContainer
                ),
                modifier = Modifier.height(48.dp)
            )
        }
    }
}

@Composable
private fun FloatingTabToolbar(
    selectedTab: Int,
    onTabSelected: (Int) -> Unit,
    notificationCount: Int,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = CircleShape,
        color = MaterialTheme.colorScheme.surfaceContainerHighest,
        shadowElevation = 3.dp,
        modifier = modifier.height(64.dp)
    ) {
        Row(
            modifier = Modifier.padding(8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            FloatingTabItem(
                selected = selectedTab == 0,
                onClick = { onTabSelected(0) },
                icon = Icons.Rounded.Apps,
                contentDescription = stringResource(R.string.tab_apps)
            )
            FloatingTabItem(
                selected = selectedTab == 1,
                onClick = { onTabSelected(1) },
                icon = Icons.Rounded.Notifications,
                contentDescription = stringResource(R.string.tab_notifications),
                badgeCount = notificationCount
            )
            FloatingTabItem(
                selected = selectedTab == 2,
                onClick = { onTabSelected(2) },
                icon = Icons.Rounded.FolderOpen,
                contentDescription = stringResource(R.string.tab_vault)
            )
        }
    }
}

@Composable
private fun FloatingTabItem(
    selected: Boolean,
    onClick: () -> Unit,
    icon: ImageVector,
    contentDescription: String,
    badgeCount: Int = 0
) {
    val width by animateFloatAsState(
        targetValue = if (selected) 64f else 48f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "tabItemWidth"
    )
    val containerColor by animateColorAsState(
        targetValue = if (selected) MaterialTheme.colorScheme.primary else Color.Transparent,
        animationSpec = spring(stiffness = Spring.StiffnessMedium),
        label = "tabItemContainer"
    )
    val contentColor by animateColorAsState(
        targetValue = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
        animationSpec = spring(stiffness = Spring.StiffnessMedium),
        label = "tabItemContent"
    )

    Box(
        modifier = Modifier
            .height(48.dp)
            .width(width.dp)
            .clip(CircleShape)
            .background(containerColor)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        BadgedBox(
            badge = {
                if (badgeCount > 0) {
                    Badge(
                        containerColor = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.error,
                        contentColor = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onError
                    ) {
                        Text(if (badgeCount > 9) "9+" else badgeCount.toString())
                    }
                }
            }
        ) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = contentColor,
                modifier = Modifier.size(24.dp)
            )
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun SandboxOptionsDropdown(
    app: AppInfo,
    sandboxManager: AxSandboxManager?,
    onSandboxToggle: (AppInfo) -> Unit
) {
    val scope = rememberCoroutineScope()
    val expanded by rememberSaveable { mutableStateOf(app.isSandboxed) }

    var restrictInternet by remember(app.packageName, app.userId) { mutableStateOf(false) }
    var restrictStorage by remember(app.packageName, app.userId) { mutableStateOf(false) }
    var dataIsolation by remember(app.packageName, app.userId) { mutableStateOf(false) }

    LaunchedEffect(app.packageName, app.userId) {
        if (sandboxManager == null) return@LaunchedEffect
        val (gids, isolation) = withContext(Dispatchers.IO) {
            sandboxManager.getRestrictedGids(app.packageName, app.userId) to
                sandboxManager.isSandboxDataIsolationEnabled(app.packageName, app.userId)
        }
        restrictInternet = gids != null && gids.contains(AxSandboxManager.GID_INET)
        restrictStorage = gids != null && AxSandboxManager.STORAGE_GIDS.any { gids.contains(it) }
        dataIsolation = isolation
    }

    PreferenceGroup(
        title = stringResource(R.string.sandbox_options_title),
        collapsible = true,
        initiallyExpanded = expanded,
    ) {
        item {
            SwitchPreference(
                title = stringResource(R.string.action_isolate),
                summary = stringResource(R.string.isolate_app_description),
                icon = Icons.Rounded.Shield,
                checked = app.isSandboxed,
                onCheckedChange = { onSandboxToggle(app) },
            )
        }
        item {
            SwitchPreference(
                title = stringResource(R.string.restrict_internet_title),
                summary = stringResource(R.string.restrict_internet_description),
                icon = Icons.Rounded.PublicOff,
                checked = restrictInternet,
                onCheckedChange = {
                    if (sandboxManager == null) return@SwitchPreference
                    val restrict = !restrictInternet
                    restrictInternet = restrict
                    scope.launch(Dispatchers.IO) { gidUpdateMutex.withLock {
                        val current = sandboxManager.getRestrictedGids(app.packageName, app.userId)
                                ?.toMutableList() ?: mutableListOf()
                        if (restrict) {
                            if (!current.contains(AxSandboxManager.GID_INET))
                                current.add(AxSandboxManager.GID_INET)
                        } else {
                            current.remove(AxSandboxManager.GID_INET)
                        }
                        sandboxManager.setRestrictedGids(app.packageName,
                                current.toIntArray(), app.userId)
                    } }
                },
            )
        }
        item {
            SwitchPreference(
                title = stringResource(R.string.restrict_storage_title),
                summary = stringResource(R.string.restrict_storage_description),
                icon = Icons.Rounded.FolderOff,
                checked = restrictStorage,
                onCheckedChange = {
                    if (sandboxManager == null) return@SwitchPreference
                    val restrict = !restrictStorage
                    restrictStorage = restrict
                    scope.launch(Dispatchers.IO) { gidUpdateMutex.withLock {
                        val current = sandboxManager.getRestrictedGids(app.packageName, app.userId)
                                ?.toMutableList() ?: mutableListOf()
                        val storageGids = AxSandboxManager.STORAGE_GIDS
                        if (restrict) {
                            for (gid in storageGids) {
                                if (!current.contains(gid)) current.add(gid)
                            }
                        } else {
                            current.removeAll(storageGids.toSet())
                        }
                        sandboxManager.setRestrictedGids(app.packageName,
                                current.toIntArray(), app.userId)
                    } }
                },
            )
        }
        item {
            SwitchPreference(
                title = stringResource(R.string.data_isolation_title),
                summary = stringResource(R.string.data_isolation_description),
                icon = Icons.Rounded.EnhancedEncryption,
                checked = dataIsolation,
                onCheckedChange = {
                    if (sandboxManager == null) return@SwitchPreference
                    val isolate = !dataIsolation
                    dataIsolation = isolate
                    scope.launch(Dispatchers.IO) {
                        sandboxManager.setSandboxDataIsolationEnabled(
                                app.packageName, isolate, app.userId)
                    }
                },
            )
        }
    }
}

// Both GID switches read-modify-write the same list; serialize them so neither update is lost.
private val gidUpdateMutex = Mutex()

private data class SpoofSettingEntry(
    val key: String,
    val titleRes: Int,
    val descriptionRes: Int,
    val icon: ImageVector
)

private val SPOOF_SETTINGS = listOf(
    SpoofSettingEntry("adb_enabled",
            R.string.spoof_adb_enabled, R.string.spoof_adb_enabled_description, Icons.Rounded.Adb),
    SpoofSettingEntry("development_settings_enabled",
            R.string.spoof_dev_settings_enabled, R.string.spoof_dev_settings_enabled_description,
            Icons.Rounded.DeveloperMode),
    SpoofSettingEntry("adb_wifi_enabled",
            R.string.spoof_adb_wifi_enabled, R.string.spoof_adb_wifi_enabled_description, Icons.Rounded.Wifi),
    SpoofSettingEntry("package_verifier_user_consent",
            R.string.spoof_package_verifier, R.string.spoof_package_verifier_description,
            Icons.Rounded.VerifiedUser),
    SpoofSettingEntry("verify_apps_over_usb",
            R.string.spoof_verify_apps_usb, R.string.spoof_verify_apps_usb_description, Icons.Rounded.Usb)
)

private val SPOOF_ACCESSIBILITY_KEYS = listOf(
    "accessibility_enabled",
    "enabled_accessibility_services",
    "accessibility_display_inversion_enabled"
)

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun SpoofSettingsDropdown(
    app: AppInfo,
    sandboxManager: AxSandboxManager?
) {
    if (sandboxManager == null) return

    val scope = rememberCoroutineScope()

    val enabledSettings = remember(app.packageName, app.userId) {
        mutableStateMapOf<String, Boolean>()
    }

    LaunchedEffect(app.packageName, app.userId) {
        val loaded = withContext(Dispatchers.IO) {
            SPOOF_SETTINGS.associate { entry ->
                entry.key to sandboxManager.isSpoofSettingEnabled(
                        app.packageName, entry.key, app.userId)
            } + ("accessibility_spoof" to SPOOF_ACCESSIBILITY_KEYS.all { key ->
                sandboxManager.isSpoofSettingEnabled(app.packageName, key, app.userId)
            })
        }
        enabledSettings.putAll(loaded)
    }

    PreferenceGroup(
        title = stringResource(R.string.spoof_settings_title),
        collapsible = true,
        initiallyExpanded = false,
    ) {
        SPOOF_SETTINGS.forEach { entry ->
            item {
                val isEnabled = enabledSettings[entry.key] ?: false
                SwitchPreference(
                    title = stringResource(entry.titleRes),
                    summary = stringResource(entry.descriptionRes),
                    icon = entry.icon,
                    checked = isEnabled,
                    onCheckedChange = {
                        val newValue = !isEnabled
                        enabledSettings[entry.key] = newValue
                        scope.launch(Dispatchers.IO) {
                            sandboxManager.setSpoofSettingEnabled(
                                    app.packageName, entry.key, newValue, app.userId)
                        }
                    },
                )
            }
        }
        item {
            val accessibilityEnabled = enabledSettings["accessibility_spoof"] ?: false
            SwitchPreference(
                title = stringResource(R.string.spoof_accessibility),
                summary = stringResource(R.string.spoof_accessibility_description),
                icon = Icons.Rounded.Accessibility,
                checked = accessibilityEnabled,
                onCheckedChange = {
                    val newValue = !accessibilityEnabled
                    enabledSettings["accessibility_spoof"] = newValue
                    scope.launch(Dispatchers.IO) {
                        SPOOF_ACCESSIBILITY_KEYS.forEach { key ->
                            sandboxManager.setSpoofSettingEnabled(
                                    app.packageName, key, newValue, app.userId)
                        }
                    }
                },
            )
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun LockOptions(
    app: AppInfo,
    onLockToggle: (AppInfo) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val sandboxManager = remember { context.getSystemService(AxSandboxManager::class.java) }
    var lockNotifications by remember(app.packageName, app.userId) { mutableStateOf(false) }

    LaunchedEffect(app.packageName, app.userId, app.isLocked) {
        if (sandboxManager == null) return@LaunchedEffect
        lockNotifications = withContext(Dispatchers.IO) {
            sandboxManager.isNotificationLocked(app.packageName, app.userId)
        }
    }

    PreferenceGroup(title = stringResource(R.string.lock_options_title)) {
        item {
            SwitchPreference(
                title = stringResource(R.string.lock_app_title),
                summary = stringResource(R.string.lock_app_description),
                icon = if (app.isLocked) Icons.Rounded.Lock else Icons.Rounded.LockOpen,
                checked = app.isLocked,
                onCheckedChange = { onLockToggle(app) },
            )
        }
        if (sandboxManager != null) {
            item {
                SwitchPreference(
                    title = stringResource(R.string.lock_notifications_title),
                    summary = stringResource(
                        if (app.isLocked) R.string.lock_notifications_description
                        else R.string.lock_notifications_requires_lock
                    ),
                    icon = Icons.Rounded.Notifications,
                    checked = app.isLocked && lockNotifications,
                    enabled = app.isLocked,
                    onCheckedChange = {
                        val lock = !lockNotifications
                        lockNotifications = lock
                        scope.launch(Dispatchers.IO) {
                            sandboxManager.setNotificationLocked(app.packageName, lock, app.userId)
                        }
                    },
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun HideOptions(
    app: AppInfo,
    onHideToggle: (AppInfo) -> Unit,
    onLauncherHideToggle: (AppInfo) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val sandboxManager = remember { context.getSystemService(AxSandboxManager::class.java) }
    var keepNotifications by remember(app.packageName, app.userId) { mutableStateOf(false) }

    LaunchedEffect(app.packageName, app.userId) {
        if (sandboxManager == null) return@LaunchedEffect
        keepNotifications = withContext(Dispatchers.IO) {
            sandboxManager.isNotificationShownWhileHidden(app.packageName, app.userId)
        }
    }

    PreferenceGroup(title = stringResource(R.string.hide_settings_title)) {
        item {
            // Hiding from other apps takes the icon off the launcher as well.
            SwitchPreference(
                title = stringResource(R.string.hide_from_launcher_title),
                summary = stringResource(
                    if (app.isHidden) R.string.hide_from_launcher_included
                    else R.string.hide_from_launcher_description
                ),
                icon = Icons.Rounded.HideSource,
                checked = app.isLauncherHidden || app.isHidden,
                enabled = !app.isHidden,
                onCheckedChange = { onLauncherHideToggle(app) },
            )
        }
        item {
            SwitchPreference(
                title = stringResource(R.string.hide_app_title),
                summary = stringResource(R.string.hide_app_description),
                icon = Icons.Rounded.VisibilityOff,
                checked = app.isHidden,
                onCheckedChange = { onHideToggle(app) },
            )
        }
        if (app.isHidden && sandboxManager != null) {
            item {
                SwitchPreference(
                    title = stringResource(R.string.hide_keep_notifications_title),
                    summary = stringResource(R.string.hide_keep_notifications_description),
                    icon = Icons.Rounded.Notifications,
                    checked = keepNotifications,
                    onCheckedChange = {
                        val keep = !keepNotifications
                        keepNotifications = keep
                        scope.launch(Dispatchers.IO) {
                            sandboxManager.setNotificationShownWhileHidden(
                                    app.packageName, keep, app.userId)
                        }
                    },
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun AppHeader(
    app: AppInfo,
    onLaunch: (AppInfo) -> Unit,
    onOpenAppInfo: (AppInfo) -> Unit
) {
    Surface(
        shape = MaterialTheme.shapes.largeIncreased,
        color = MaterialTheme.colorScheme.surfaceBright,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Image(
                painter = app.iconPainter,
                contentDescription = null,
                modifier = Modifier.size(64.dp)
            )
            Spacer(Modifier.height(12.dp))
            Text(
                text = app.label,
                style = MaterialTheme.typography.titleLargeEmphasized,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center
            )
            Text(
                text = app.packageName,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(16.dp))
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                SandboxTonalButton(
                    text = stringResource(R.string.action_launch),
                    icon = Icons.AutoMirrored.Rounded.OpenInNew,
                    onClick = { onLaunch(app) },
                    modifier = Modifier.weight(1f)
                )
                SandboxTonalButton(
                    text = stringResource(R.string.action_app_info),
                    icon = Icons.Rounded.Info,
                    onClick = { onOpenAppInfo(app) },
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun AppsTab(
    apps: List<AppInfo>,
    isLoading: Boolean,
    isPrivateAreaExpanded: Boolean = false,
    onPrivateAreaExpandChange: (Boolean) -> Unit = {},
    onUnlockRequest: () -> Unit = {},
    isPrivateUnlocked: Boolean = false,
    isSecuritySetup: Boolean = false,
    onSetupSecurity: () -> Unit = {}
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val clickSound = rememberClickSound()
    var selectedApp by remember { mutableStateOf<AppInfo?>(null) }
    var showBottomSheet by remember { mutableStateOf(false) }
    var showSystemApps by rememberSaveable { mutableStateOf(false) }

    val privateApps = remember(apps) { apps.filter { it.isLocked || it.isHidden } }
    val sandboxedApps = remember(apps) { apps.filter { it.isSandboxed && !it.isLocked && !it.isHidden } }
    val regularApps = remember(apps) { apps.filter { !it.isLocked && !it.isHidden && !it.isSandboxed && !it.isSystem } }
    val systemApps = remember(apps) { apps.filter { !it.isLocked && !it.isHidden && !it.isSandboxed && it.isSystem } }

    val effectiveExpanded = isPrivateUnlocked && isPrivateAreaExpanded

    // Follow what the system reports after a toggle, e.g. when it refuses an app.
    LaunchedEffect(apps) {
        selectedApp = selectedApp?.let { selected -> apps.find { it.key == selected.key } ?: selected }
    }

    val onLockToggle: (AppInfo) -> Unit = { app ->
        scope.launch {
            toggleAppLock(context, app.packageName, app.userId, !app.isLocked)
            selectedApp = app.copy(isLocked = !app.isLocked)
        }
    }

    val onHideToggle: (AppInfo) -> Unit = { app ->
        scope.launch {
            toggleAppHidden(context, app.packageName, app.userId, !app.isHidden)
            selectedApp = app.copy(isHidden = !app.isHidden)
        }
    }

    val onLauncherHideToggle: (AppInfo) -> Unit = { app ->
        scope.launch {
            toggleAppLauncherHidden(context, app.packageName, app.userId, !app.isLauncherHidden)
            selectedApp = app.copy(isLauncherHidden = !app.isLauncherHidden)
        }
    }

    val onSandboxToggle: (AppInfo) -> Unit = { app ->
        scope.launch {
            toggleAppSandboxed(context, app.packageName, app.userId, !app.isSandboxed)
            selectedApp = app.copy(isSandboxed = !app.isSandboxed)
        }
    }

    val onSheetDismiss = {
        showBottomSheet = false
        selectedApp = null
    }

    val openSheet: (AppInfo) -> Unit = { app ->
        clickSound()
        selectedApp = app
        showBottomSheet = true
    }

    if (showBottomSheet && selectedApp != null) {
        SandboxBottomSheet(onDismiss = onSheetDismiss) {
            AppOptionsSheet(
                app = selectedApp!!,
                isSecuritySetup = isSecuritySetup,
                onLockToggle = onLockToggle,
                onHideToggle = onHideToggle,
                onLauncherHideToggle = onLauncherHideToggle,
                onSandboxToggle = onSandboxToggle,
                onLaunch = { app -> launchApp(context, app.packageName, app.userId) },
                onOpenAppInfo = { app -> openAppInfo(context, app.packageName, app.userId) },
                onSetupSecurity = {
                    onSheetDismiss()
                    onSetupSecurity()
                },
            )
        }
    }

    if (isLoading) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            LoadingIndicator()
        }
    } else if (apps.isEmpty()) {
        EmptyState(
            icon = Icons.Rounded.Apps,
            title = stringResource(R.string.no_apps_found),
            description = null,
            iconContainer = MaterialTheme.colorScheme.surfaceContainerHighest,
            iconTint = MaterialTheme.colorScheme.onSurfaceVariant
        )
    } else {
        val scrollState = rememberScrollState()
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            if (!isSecuritySetup) {
                PreferenceGroup {
                    item {
                        ClickablePreference(
                            title = stringResource(R.string.setup_private_apps_title),
                            summary = stringResource(R.string.setup_private_apps_description),
                            icon = Icons.Rounded.Lock,
                            onClick = onSetupSecurity
                        )
                    }
                }
            } else if (privateApps.isNotEmpty()) {
                AppSection(
                    title = stringResource(R.string.section_private_apps),
                    icon = if (effectiveExpanded) Icons.Rounded.LockOpen else Icons.Rounded.Lock,
                    apps = privateApps,
                    keyPrefix = "private",
                    onAppClick = openSheet,
                    expanded = effectiveExpanded,
                    onHeaderClick = {
                        clickSound()
                        if (!effectiveExpanded && !isPrivateUnlocked) {
                            onUnlockRequest()
                        } else {
                            onPrivateAreaExpandChange(!effectiveExpanded)
                        }
                    }
                )
            }

            if (sandboxedApps.isNotEmpty()) {
                AppSection(
                    title = stringResource(R.string.section_isolated_apps),
                    icon = Icons.Rounded.Shield,
                    apps = sandboxedApps,
                    keyPrefix = "sandboxed",
                    onAppClick = openSheet,
                    accent = MaterialTheme.colorScheme.secondary
                )
            }

            AppSection(
                title = stringResource(R.string.section_all_apps),
                icon = Icons.Rounded.Apps,
                apps = regularApps,
                keyPrefix = "regular",
                onAppClick = openSheet,
                footer = {
                    ShowSystemAppsRow(
                        checked = showSystemApps,
                        onCheckedChange = {
                            clickSound()
                            showSystemApps = it
                        }
                    )
                }
            )

            AnimatedVisibility(
                visible = showSystemApps && systemApps.isNotEmpty(),
                enter = expandVertically(MaterialTheme.motionScheme.defaultSpatialSpec()) +
                    fadeIn(MaterialTheme.motionScheme.defaultEffectsSpec()),
                exit = shrinkVertically(MaterialTheme.motionScheme.fastSpatialSpec()) +
                    fadeOut(MaterialTheme.motionScheme.fastEffectsSpec())
            ) {
                AppSection(
                    title = stringResource(R.string.section_system_apps),
                    icon = Icons.Rounded.Android,
                    apps = systemApps,
                    keyPrefix = "system",
                    onAppClick = openSheet,
                    accent = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(modifier = Modifier.height(88.dp))
        }
    }
}

/**
 * A card with an app grid under a header showing the section's icon, title and app count.
 * Every section on the apps tab uses it, so they look alike.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun AppSection(
    title: String,
    icon: ImageVector,
    apps: List<AppInfo>,
    keyPrefix: String,
    onAppClick: (AppInfo) -> Unit,
    accent: Color = MaterialTheme.colorScheme.primary,
    expanded: Boolean = true,
    onHeaderClick: (() -> Unit)? = null,
    footer: (@Composable () -> Unit)? = null
) {
    val motionScheme = MaterialTheme.motionScheme
    Surface(
        shape = MaterialTheme.shapes.largeIncreased,
        color = MaterialTheme.colorScheme.surfaceBright,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 56.dp)
                    .then(
                        if (onHeaderClick != null) Modifier.clickable(onClick = onHeaderClick)
                        else Modifier
                    )
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(Modifier.width(16.dp))
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Spacer(Modifier.width(8.dp))
                CountChip(count = apps.size)
                if (onHeaderClick != null) {
                    val rotation by animateFloatAsState(
                        targetValue = if (expanded) 180f else 0f,
                        animationSpec = motionScheme.defaultSpatialSpec(),
                        label = "sectionChevron"
                    )
                    Spacer(Modifier.width(8.dp))
                    Icon(
                        imageVector = Icons.Rounded.ExpandMore,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.graphicsLayer { rotationZ = rotation }
                    )
                }
            }
            AnimatedVisibility(
                visible = expanded && apps.isNotEmpty(),
                enter = expandVertically(motionScheme.defaultSpatialSpec()) + fadeIn(motionScheme.defaultEffectsSpec()),
                exit = shrinkVertically(motionScheme.fastSpatialSpec()) + fadeOut(motionScheme.fastEffectsSpec())
            ) {
                NonLazyAppGrid(
                    apps = apps,
                    keyPrefix = keyPrefix,
                    onAppClick = onAppClick,
                    modifier = Modifier.padding(start = 8.dp, end = 8.dp, bottom = 8.dp)
                )
            }
            footer?.invoke()
        }
    }
}

@Composable
private fun ShowSystemAppsRow(checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .toggleable(value = checked, role = Role.Switch, onValueChange = onCheckedChange)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = stringResource(R.string.show_system_apps),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f)
        )
        Spacer(Modifier.width(16.dp))
        SandboxSwitch(checked = checked, onCheckedChange = null)
    }
}

@Composable
private fun NonLazyAppGrid(
    apps: List<AppInfo>,
    modifier: Modifier = Modifier,
    columns: Int = 4,
    horizontalSpacing: Dp = 4.dp,
    verticalSpacing: Dp = 4.dp,
    keyPrefix: String = "",
    onAppClick: (AppInfo) -> Unit
) {
    val chunkedApps = remember(apps, columns) { apps.chunked(columns) }
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(verticalSpacing)
    ) {
        for (row in chunkedApps) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(horizontalSpacing)
            ) {
                for (app in row) {
                    Box(modifier = Modifier.weight(1f)) {
                        key("${keyPrefix}_${app.key}") {
                            AppGridItem(
                                app = app,
                                onClick = { onAppClick(app) }
                            )
                        }
                    }
                }
                val remainder = columns - row.size
                if (remainder > 0) {
                    repeat(remainder) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

@Composable
private fun AppGridItem(
    app: AppInfo,
    onClick: () -> Unit
) {
    val primaryColor = MaterialTheme.colorScheme.primary
    val tertiaryColor = MaterialTheme.colorScheme.tertiary
    val secondaryColor = MaterialTheme.colorScheme.secondary
    val protectionStates = remember(app.isLocked, app.isHidden, app.isSandboxed, primaryColor, tertiaryColor, secondaryColor) {
        listOfNotNull(
            if (app.isLocked) Pair(Icons.Rounded.Lock, primaryColor) else null,
            if (app.isHidden) Pair(Icons.Rounded.VisibilityOff, tertiaryColor) else null,
            if (app.isSandboxed) Pair(Icons.Rounded.Shield, secondaryColor) else null
        )
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.large)
            .clickable(onClick = onClick)
            .padding(horizontal = 4.dp, vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box {
            Image(
                painter = app.iconPainter,
                contentDescription = app.label,
                modifier = Modifier.size(52.dp)
            )

            if (protectionStates.size == 1) {
                val (badgeIcon, badgeColor) = protectionStates[0]
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .offset(x = 2.dp, y = 2.dp)
                        .size(20.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.surfaceBright)
                        .padding(2.dp)
                        .clip(CircleShape)
                        .background(badgeColor),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = badgeIcon,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.surfaceBright,
                        modifier = Modifier.size(11.dp)
                    )
                }
            } else if (protectionStates.size > 1) {
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .offset(x = 2.dp, y = 2.dp)
                        .size(20.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.surfaceBright)
                        .padding(2.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primaryContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "${protectionStates.size}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
                Row(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .offset(x = 2.dp, y = 2.dp),
                    horizontalArrangement = Arrangement.spacedBy((-2).dp)
                ) {
                    protectionStates.take(3).forEach { (_, color) ->
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(color)
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = app.label,
            style = MaterialTheme.typography.labelMedium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun AppOptionsSheet(
    app: AppInfo,
    isSecuritySetup: Boolean,
    onLockToggle: (AppInfo) -> Unit,
    onHideToggle: (AppInfo) -> Unit,
    onLauncherHideToggle: (AppInfo) -> Unit,
    onSandboxToggle: (AppInfo) -> Unit,
    onLaunch: (AppInfo) -> Unit,
    onOpenAppInfo: (AppInfo) -> Unit,
    onSetupSecurity: () -> Unit
) {
    val context = LocalContext.current
    val sandboxManager = remember {
        context.getSystemService(AxSandboxManager::class.java)
    }

    LazyColumn(
        modifier = Modifier.fillMaxWidth(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item { AppHeader(app = app, onLaunch = onLaunch, onOpenAppInfo = onOpenAppInfo) }

        if (isSecuritySetup) {
            item { LockOptions(app = app, onLockToggle = onLockToggle) }
            item {
                HideOptions(
                    app = app,
                    onHideToggle = onHideToggle,
                    onLauncherHideToggle = onLauncherHideToggle
                )
            }
        } else {
            // Locking and hiding are only useful behind a credential.
            item {
                PreferenceGroup {
                    item {
                        ClickablePreference(
                            title = stringResource(R.string.setup_private_apps_title),
                            summary = stringResource(R.string.setup_private_apps_description),
                            icon = Icons.Rounded.Lock,
                            onClick = onSetupSecurity
                        )
                    }
                }
            }
        }

        item {
            SandboxOptionsDropdown(
                app = app,
                sandboxManager = sandboxManager,
                onSandboxToggle = onSandboxToggle
            )
        }

        item {
            SpoofSettingsDropdown(
                app = app,
                sandboxManager = sandboxManager
            )
        }
    }
}

data class HiddenNotification(
    val key: String,
    val packageName: String,
    val appLabel: String,
    val title: String?,
    val text: String?,
    val timestamp: Long,
    val icon: Drawable? = null,
    val contentIntent: PendingIntent? = null,
    val userId: Int = 0
)

/** Loads what an inbox row shows; entries restored after a reboot have no icon or intent. */
private fun HiddenNotificationInfo.toHiddenNotification(context: Context): HiddenNotification {
    val pm = context.packageManager
    val appInfo = try {
        pm.getApplicationInfoAsUser(packageName, 0, userId)
    } catch (e: Exception) {
        null
    }
    return HiddenNotification(
        key = key,
        packageName = packageName,
        appLabel = appInfo?.loadLabel(pm)?.toString() ?: packageName,
        title = title?.toString(),
        text = text?.toString(),
        timestamp = postTime,
        icon = appIcon?.loadDrawable(context) ?: appInfo?.loadIcon(pm),
        contentIntent = contentIntent,
        userId = userId
    )
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun NotificationsTab(
    isUnlocked: Boolean = false,
    onUnlockRequest: () -> Unit = {}
) {
    if (!isUnlocked) {
        EmptyState(
            icon = Icons.Rounded.Lock,
            title = stringResource(R.string.notifications_locked_title),
            description = stringResource(R.string.notifications_locked_description),
            modifier = Modifier.padding(bottom = 80.dp),
            action = {
                SandboxTonalButton(
                    text = stringResource(R.string.action_unlock),
                    icon = Icons.Rounded.LockOpen,
                    onClick = onUnlockRequest
                )
            }
        )
        return
    }

    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var notifications by remember { mutableStateOf<List<HiddenNotification>>(emptyList()) }

    DisposableEffect(Unit) {
        val sandboxManager = context.getSystemService(Context.AX_SANDBOX_SERVICE) as? android.app.AxSandboxManager

        val listener = object : IHiddenNotificationListener.Stub() {
            override fun onHiddenNotificationPosted(info: HiddenNotificationInfo) {
                scope.launch(Dispatchers.IO) {
                    val notif = info.toHiddenNotification(context)
                    withContext(Dispatchers.Main) {
                        notifications = listOf(notif) + notifications.filter { it.key != info.key }
                    }
                }
            }

            override fun onHiddenNotificationRemoved(key: String) {
                scope.launch(Dispatchers.Main) {
                    notifications = notifications.filter { it.key != key }
                }
            }
        }

        try {
            sandboxManager?.registerHiddenNotificationListener(listener)
            scope.launch(Dispatchers.IO) {
                val current = (sandboxManager?.hiddenNotifications ?: emptyList())
                    .map { it.toHiddenNotification(context) }
                    .sortedByDescending { it.timestamp }
                withContext(Dispatchers.Main) {
                    notifications = current
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Failed to register notification listener", e)
        }

        onDispose {
            try {
                sandboxManager?.unregisterHiddenNotificationListener(listener)
            } catch (e: Exception) {
                Log.e(TAG, "Failed to unregister notification listener", e)
            }
        }
    }

    if (notifications.isEmpty()) {
        EmptyState(
            icon = Icons.Rounded.NotificationsNone,
            title = stringResource(R.string.no_private_notifications_title),
            description = stringResource(R.string.no_private_notifications_description),
            modifier = Modifier.padding(bottom = 80.dp)
        )
    } else {
        // Removes entries here and in the system inbox, or they come back on the next load.
        val dismiss: (List<String>) -> Unit = { keys ->
            notifications = notifications.filter { it.key !in keys }
            scope.launch(Dispatchers.IO) {
                val manager = context.getSystemService(AxSandboxManager::class.java)
                keys.forEach { key ->
                    try {
                        manager?.onHiddenNotificationRemoved(key)
                    } catch (e: Exception) {
                        Log.e(TAG, "Failed to dismiss hidden notification", e)
                    }
                }
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 100.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            item(key = "header") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 16.dp, bottom = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(R.string.notifications_inbox_summary),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(Modifier.width(8.dp))
                    SandboxTextButton(onClick = { dismiss(notifications.map { it.key }) }) {
                        Text(stringResource(R.string.action_clear_all))
                    }
                }
            }
            itemsIndexed(notifications, key = { _, item -> item.key }) { index, notification ->
                NotificationItem(
                    notification = notification,
                    first = index == 0,
                    last = index == notifications.lastIndex,
                    onLaunch = {
                        try {
                            notification.contentIntent?.send()
                                ?: launchApp(context, notification.packageName, notification.userId)
                        } catch (e: Exception) {
                            launchApp(context, notification.packageName, notification.userId)
                        }
                        // Opening clears the entry, like tapping a notification in the shade.
                        dismiss(listOf(notification.key))
                    },
                    onDismiss = { dismiss(listOf(notification.key)) }
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun NotificationItem(
    notification: HiddenNotification,
    first: Boolean,
    last: Boolean,
    onLaunch: () -> Unit = {},
    onDismiss: () -> Unit = {}
) {
    val clickSound = rememberClickSound()
    Surface(
        color = MaterialTheme.colorScheme.surfaceBright,
        shape = MaterialTheme.shapes.segmented(first, last),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .clickable {
                    clickSound()
                    onLaunch()
                }
                .padding(16.dp)
                .fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.secondaryContainer),
                    contentAlignment = Alignment.Center
                ) {
                    if (notification.icon != null) {
                        Icon(
                            painter = rememberDrawablePainter(notification.icon),
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.size(22.dp)
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Rounded.Notifications,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.width(16.dp))

                Column(modifier = Modifier.weight(1f)) {
                    val context = LocalContext.current
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = notification.appLabel,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = formatNotificationTime(context, notification.timestamp),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Text(
                        text = notification.title ?: notification.appLabel,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )

                    if (!notification.text.isNullOrEmpty()) {
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = notification.text,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End),
                verticalAlignment = Alignment.CenterVertically
            ) {
                SandboxTextButton(onClick = onDismiss) {
                    Text(stringResource(R.string.action_dismiss))
                }
                SandboxTonalButton(
                    text = stringResource(R.string.action_open),
                    icon = Icons.AutoMirrored.Rounded.OpenInNew,
                    onClick = onLaunch
                )
            }
        }
    }
}

/** Shows the time for today's entries and adds the date for older ones. */
private fun formatNotificationTime(context: Context, timestamp: Long): String {
    val flags = if (DateUtils.isToday(timestamp)) {
        DateUtils.FORMAT_SHOW_TIME
    } else {
        DateUtils.FORMAT_SHOW_DATE or DateUtils.FORMAT_ABBREV_MONTH or DateUtils.FORMAT_SHOW_TIME
    }
    return DateUtils.formatDateTime(context, timestamp, flags)
}

private suspend fun toggleAppLock(context: Context, packageName: String, userId: Int, lock: Boolean) = withContext(Dispatchers.IO) {
    try {
        val sandboxManager = context.getSystemService(Context.AX_SANDBOX_SERVICE) as? AxSandboxManager ?: return@withContext
        if (lock) sandboxManager.addLockedApp(packageName, userId) else sandboxManager.removeLockedApp(packageName, userId)
    } catch (e: Exception) {
        Log.e(TAG, "Error toggling app lock for $packageName", e)
    }
}

private suspend fun toggleAppHidden(context: Context, packageName: String, userId: Int, hidden: Boolean) = withContext(Dispatchers.IO) {
    try {
        val sandboxManager = context.getSystemService(Context.AX_SANDBOX_SERVICE) as? AxSandboxManager ?: return@withContext
        sandboxManager.setPackageHidden(packageName, hidden, userId)
    } catch (e: Exception) {
        Log.e(TAG, "Error toggling app hidden for $packageName", e)
    }
}

private suspend fun toggleAppLauncherHidden(context: Context, packageName: String, userId: Int, hidden: Boolean) = withContext(Dispatchers.IO) {
    try {
        val sandboxManager = context.getSystemService(Context.AX_SANDBOX_SERVICE) as? AxSandboxManager ?: return@withContext
        sandboxManager.setPackageHiddenFromLauncher(packageName, hidden, userId)
    } catch (e: Exception) {
        Log.e(TAG, "Error toggling app launcher hidden for $packageName", e)
    }
}

private suspend fun toggleAppSandboxed(context: Context, packageName: String, userId: Int, sandboxed: Boolean) = withContext(Dispatchers.IO) {
    try {
        val sandboxManager = context.getSystemService(Context.AX_SANDBOX_SERVICE) as? AxSandboxManager ?: return@withContext
        if (sandboxed) sandboxManager.addSandboxedPackage(packageName, userId) else sandboxManager.removeSandboxedPackage(packageName, userId)
    } catch (e: Exception) {
        Log.e(TAG, "Error toggling app sandboxed for $packageName", e)
    }
}

/** Opens the system app info page, where permissions and notification settings live. */
private fun openAppInfo(context: Context, packageName: String, userId: Int) {
    val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS)
        .setData(Uri.fromParts("package", packageName, null))
        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    try {
        context.startActivityAsUser(intent, UserHandle.of(userId))
    } catch (e: Exception) {
        Log.e(TAG, "Error opening app info for $packageName", e)
    }
}

private fun launchApp(context: Context, packageName: String, userId: Int = 0) {
    try {
        if (userId != 0) {
            val launcherApps = context.getSystemService(LauncherApps::class.java)
            val activities = launcherApps?.getActivityList(packageName, UserHandle.of(userId))
            if (!activities.isNullOrEmpty()) {
                launcherApps.startMainActivity(activities[0].componentName, UserHandle.of(userId), null, null)
                return
            }
        }
        val intent = context.packageManager.getLaunchIntentForPackage(packageName)
        if (intent != null) {
            intent.addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(intent)
        }
    } catch (e: Exception) {
        Log.e(TAG, "Error launching $packageName", e)
    }
}

private object AppIconCache {
    private val cache = LruCache<String, Painter>(320)

    fun loadIconPainter(
        packageName: String,
        userId: Int,
        icon: Drawable,
        iconDrawableFactory: IconDrawableFactory,
        targetPx: Int
    ): Painter {
        val key = "${packageName}_$userId"
        cache.get(key)?.let { return it }

        val shadowedDrawable = try {
            iconDrawableFactory.getShadowedIcon(icon)
        } catch (e: Exception) {
            icon
        }

        val maxPx = (targetPx * 2).coerceIn(64, 256)
        val bitmapWidth = if (shadowedDrawable.intrinsicWidth > 0) {
            shadowedDrawable.intrinsicWidth.coerceAtMost(maxPx)
        } else {
            maxPx
        }
        val bitmapHeight = if (shadowedDrawable.intrinsicHeight > 0) {
            shadowedDrawable.intrinsicHeight.coerceAtMost(maxPx)
        } else {
            maxPx
        }
        val bitmap = shadowedDrawable.toBitmap(bitmapWidth, bitmapHeight, Bitmap.Config.ARGB_8888)
        val painter = BitmapPainter(bitmap.asImageBitmap(), filterQuality = FilterQuality.High)
        cache.put(key, painter)
        return painter
    }
}

@Composable
internal fun rememberAppIconPainter(app: AppInfo): Painter = app.iconPainter

@Composable
internal fun rememberDrawablePainter(drawable: Drawable?): Painter = remember(drawable) {
    when (drawable) {
        null -> EmptyPainter
        is BitmapDrawable -> {
            drawable.isFilterBitmap = true
            BitmapPainter(drawable.bitmap.asImageBitmap(), filterQuality = FilterQuality.High)
        }
        is ColorDrawable -> ColorPainter(Color(drawable.color))
        else -> DrawablePainter(drawable.mutate())
    }
}

internal class DrawablePainter(
    val drawable: Drawable
) : Painter(), RememberObserver {
    private val drawInvalidateTick = mutableStateOf(0)
    private val drawableIntrinsicSize = mutableStateOf(drawable.intrinsicSize)

    private val callback: Drawable.Callback by lazy {
        object : Drawable.Callback {
            override fun invalidateDrawable(d: Drawable) {
                drawInvalidateTick.value++
                drawableIntrinsicSize.value = drawable.intrinsicSize
            }

            override fun scheduleDrawable(d: Drawable, what: Runnable, time: Long) {
                MAIN_HANDLER.postAtTime(what, time)
            }

            override fun unscheduleDrawable(d: Drawable, what: Runnable) {
                MAIN_HANDLER.removeCallbacks(what)
            }
        }
    }

    init {
        if (drawable.intrinsicWidth >= 0 && drawable.intrinsicHeight >= 0) {
            drawable.setBounds(0, 0, drawable.intrinsicWidth, drawable.intrinsicHeight)
        }
    }

    override fun onRemembered() {
        drawable.callback = callback
        drawable.setVisible(true, true)
        if (drawable is Animatable) drawable.start()
    }

    override fun onAbandoned() = onForgotten()

    override fun onForgotten() {
        if (drawable is Animatable) drawable.stop()
        drawable.setVisible(false, false)
        drawable.callback = null
    }

    override fun applyAlpha(alpha: Float): Boolean {
        drawable.alpha = (alpha * 255).roundToInt().coerceIn(0, 255)
        return true
    }

    override fun applyColorFilter(colorFilter: ColorFilter?): Boolean {
        drawable.colorFilter = colorFilter?.asAndroidColorFilter()
        return true
    }

    override fun applyLayoutDirection(layoutDirection: LayoutDirection): Boolean {
        if (Build.VERSION.SDK_INT >= 23) {
            return drawable.setLayoutDirection(
                when (layoutDirection) {
                    LayoutDirection.Ltr -> View.LAYOUT_DIRECTION_LTR
                    LayoutDirection.Rtl -> View.LAYOUT_DIRECTION_RTL
                }
            )
        }
        return false
    }

    override val intrinsicSize: Size get() = drawableIntrinsicSize.value

    override fun DrawScope.onDraw() {
        drawIntoCanvas { canvas ->
            drawInvalidateTick.value

            drawable.setBounds(0, 0, size.width.roundToInt(), size.height.roundToInt())

            canvas.withSave {
                drawable.draw(canvas.nativeCanvas)
            }
        }
    }
}

private val MAIN_HANDLER by lazy(LazyThreadSafetyMode.NONE) {
    Handler(Looper.getMainLooper())
}

private val Drawable.intrinsicSize: Size
    get() = when {
        intrinsicWidth >= 0 && intrinsicHeight >= 0 -> {
            Size(width = intrinsicWidth.toFloat(), height = intrinsicHeight.toFloat())
        }
        else -> Size.Unspecified
    }

internal object EmptyPainter : Painter() {
    override val intrinsicSize: Size get() = Size.Unspecified
    override fun DrawScope.onDraw() {}
}
