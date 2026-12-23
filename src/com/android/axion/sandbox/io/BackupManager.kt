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
package com.android.axion.sandbox.io

import android.app.AxSandboxManager
import android.content.Context
import android.net.Uri
import android.os.UserManager
import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import kotlin.IntArray

class BackupManager(private val context: Context) {
    private val TAG = "BackupManager"
    private val VERSION = 1

    private val sandboxManager = context.getSystemService(AxSandboxManager::class.java)

    companion object {
        val SPOOF_KEYS = listOf(
            "adb_enabled",
            "development_settings_enabled",
            "adb_wifi_enabled",
            "package_verifier_user_consent",
            "verify_apps_over_usb",
            "accessibility_enabled",
            "enabled_accessibility_services",
            "accessibility_display_inversion_enabled"
        )
    }

    suspend fun exportConfig(uri: Uri): Boolean = withContext(Dispatchers.IO) {
        if (sandboxManager == null) return@withContext false

        try {
            val root = JSONObject()
            root.put("version", VERSION)
            root.put("timestamp", System.currentTimeMillis())

            val appsArray = JSONArray()
            // The current user and its clone, work and private profiles.
            val userIds = context.getSystemService(UserManager::class.java).userProfiles
                .map { it.identifier }
            for (userId in userIds) {
                val allPackages = (sandboxManager.getLockablePackages(userId) +
                        sandboxManager.getHiddenPackages(userId) +
                        sandboxManager.getHiddenFromLauncherPackages(userId) +
                        sandboxManager.getSandboxedPackages(userId)).toSet()

                for (packageName in allPackages) {
                    val appObj = JSONObject()
                    appObj.put("packageName", packageName)
                    appObj.put("userId", userId)

                    val isLocked = try { sandboxManager.getAppLockState(packageName, userId).hasAppLock() } catch (e: Exception) { false }
                    val isHidden = try { sandboxManager.isPackageHidden(packageName, userId) } catch (e: Exception) { false }
                    val isSandboxed = try { sandboxManager.isPackageSandboxed(packageName, userId) } catch (e: Exception) { false }

                    appObj.put("isLocked", isLocked)
                    appObj.put("isHidden", isHidden)
                    appObj.put("isSandboxed", isSandboxed)
                    appObj.put("isLauncherHidden",
                            sandboxManager.isPackageHiddenFromLauncher(packageName, userId))
                    appObj.put("lockNotifications",
                            sandboxManager.isNotificationLocked(packageName, userId))
                    appObj.put("keepNotifications",
                            sandboxManager.isNotificationShownWhileHidden(packageName, userId))

                    // These can be set without isolating the app, so always save them.
                    val gidsArray = JSONArray()
                    sandboxManager.getRestrictedGids(packageName, userId)?.forEach { gidsArray.put(it) }
                    appObj.put("restrictedGids", gidsArray)

                    appObj.put("dataIsolation",
                            sandboxManager.isSandboxDataIsolationEnabled(packageName, userId))

                    val spoofObj = JSONObject()
                    for (key in SPOOF_KEYS) {
                        if (sandboxManager.isSpoofSettingEnabled(packageName, key, userId)) {
                            spoofObj.put(key, true)
                        }
                    }
                    appObj.put("spoofSettings", spoofObj)
                    appsArray.put(appObj)
                }
            }

            root.put("apps", appsArray)
            root.put("visibilityAllowlist", JSONArray(sandboxManager.visibilityAllowlist))

            context.contentResolver.openOutputStream(uri)?.use { os ->
                os.write(root.toString(2).toByteArray())
            } ?: return@withContext false

            true
        } catch (e: Exception) {
            Log.e(TAG, "Error exporting config", e)
            false
        }
    }

    suspend fun importConfig(uri: Uri): Boolean = withContext(Dispatchers.IO) {
        if (sandboxManager == null) return@withContext false

        try {
            val content = StringBuilder()
            context.contentResolver.openInputStream(uri)?.use { isStream ->
                BufferedReader(InputStreamReader(isStream)).use { reader ->
                    var line: String?
                    while (reader.readLine().also { line = it } != null) {
                        content.append(line)
                    }
                }
            } ?: return@withContext false

            val root = JSONObject(content.toString())
            val appsArray = root.optJSONArray("apps") ?: return@withContext false

            root.optJSONArray("visibilityAllowlist")?.let { allowlist ->
                sandboxManager.setVisibilityAllowlist(List(allowlist.length()) { allowlist.getString(it) })
            }

            val pm = context.packageManager

            for (i in 0 until appsArray.length()) {
                try {
                    val appObj = appsArray.getJSONObject(i)
                    val packageName = appObj.getString("packageName")
                    val userId = appObj.optInt("userId", 0)

                    // Skip packages that are not installed for that user on this device
                    try {
                        pm.getPackageInfoAsUser(packageName, 0, userId)
                    } catch (e: Exception) {
                        Log.w(TAG, "Skipping config for $packageName, not installed for user $userId")
                        continue
                    }

                    val isLocked = appObj.optBoolean("isLocked", false)
                    val isHidden = appObj.optBoolean("isHidden", false)
                    val isSandboxed = appObj.optBoolean("isSandboxed", false)

                    if (isLocked) {
                        sandboxManager.addLockedApp(packageName, userId)
                    } else {
                        sandboxManager.removeLockedApp(packageName, userId)
                    }

                    sandboxManager.setPackageHidden(packageName, isHidden, userId)
                    // Older backups lack these fields; leave the current state alone then.
                    if (appObj.has("isLauncherHidden")) {
                        sandboxManager.setPackageHiddenFromLauncher(packageName,
                                appObj.optBoolean("isLauncherHidden"), userId)
                    }
                    if (appObj.has("lockNotifications")) {
                        sandboxManager.setNotificationLocked(packageName,
                                appObj.optBoolean("lockNotifications"), userId)
                    }
                    if (appObj.has("keepNotifications")) {
                        sandboxManager.setNotificationShownWhileHidden(packageName,
                                appObj.optBoolean("keepNotifications"), userId)
                    }

                    if (isSandboxed) {
                        sandboxManager.addSandboxedPackage(packageName, userId)
                    } else {
                        sandboxManager.removeSandboxedPackage(packageName, userId)
                    }

                    // Older backups only saved these for isolated apps.
                    if (isSandboxed || appObj.has("restrictedGids")) {
                        val gidsArray = appObj.optJSONArray("restrictedGids")
                        val gids = IntArray(gidsArray?.length() ?: 0) { gidsArray!!.getInt(it) }
                        sandboxManager.setRestrictedGids(packageName, gids, userId)
                    }
                    if (isSandboxed || appObj.has("dataIsolation")) {
                        sandboxManager.setSandboxDataIsolationEnabled(packageName,
                                appObj.optBoolean("dataIsolation", false), userId)
                    }
                    if (isSandboxed || appObj.has("spoofSettings")) {
                        val spoofObj = appObj.optJSONObject("spoofSettings")
                        for (key in SPOOF_KEYS) {
                            val enabled = spoofObj?.optBoolean(key, false) ?: false
                            sandboxManager.setSpoofSettingEnabled(packageName, key, enabled, userId)
                        }
                    }
                } catch (e: Throwable) {
                    Log.e(TAG, "Error importing config for an app entry", e)
                    // Continue with the next app
                }
            }

            true
        } catch (e: Exception) {
            Log.e(TAG, "Error importing config", e)
            false
        }
    }
}
