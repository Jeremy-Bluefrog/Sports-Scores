package com.example.ui.screens

import android.app.NotificationManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.hardware.display.DisplayManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import android.view.Display
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CleaningServices
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.PrivacyTip
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Sports
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.BuildConfig
import com.example.data.model.SportLeague
import com.example.notifications.LiveNotificationHelper
import com.example.ui.components.leagueIcon
import com.example.ui.components.segmentedListItemShape
import com.example.ui.i18n.AppLanguage
import com.example.ui.i18n.localizedDisplayName
import com.example.ui.i18n.localizedLabel
import com.example.ui.i18n.localizedShortName
import java.io.File
import java.util.Locale

@Immutable
data class DeviceDiagnostics(
    val vulkanSummary: String,
    val vulkanLevelText: String,
    val vulkanComputeSupported: Boolean,
    val deviceModel: String,
    val hardwareChip: String,
    val cpuAbi: String,
    val androidVersion: String,
    val refreshRateHz: Int,
    val resolutionText: String,
    val memoryUsedMb: Long,
    val memoryMaxMb: Long,
    val scoresChannelLabel: String,
    val reminderChannelLabel: String,
    val systemNotifEnabled: Boolean
)

@Immutable
data class LocalStorageStats(
    val databaseBytes: Long,
    val cacheBytes: Long
)

fun collectDeviceDiagnostics(context: Context): DeviceDiagnostics {
    val pm = context.packageManager
    val features = runCatching { pm.systemAvailableFeatures }.getOrNull().orEmpty()
    val vkVersionFeature = features.firstOrNull {
        it.name == PackageManager.FEATURE_VULKAN_HARDWARE_VERSION
    }
    val vkLevelFeature = features.firstOrNull {
        it.name == PackageManager.FEATURE_VULKAN_HARDWARE_LEVEL
    }
    val vkCompute = pm.hasSystemFeature(PackageManager.FEATURE_VULKAN_HARDWARE_COMPUTE)

    val vulkanSummary = if (vkVersionFeature != null && vkVersionFeature.version > 0) {
        val raw = vkVersionFeature.version
        val major = (raw ushr 22) and 0x3FF
        val minor = (raw ushr 12) and 0x3FF
        val patch = raw and 0xFFF
        "Vulkan $major.$minor.$patch 硬體加速"
    } else if (pm.hasSystemFeature(PackageManager.FEATURE_VULKAN_HARDWARE_VERSION, 0x401000)) {
        "Vulkan 1.1 硬體加速"
    } else if (pm.hasSystemFeature(PackageManager.FEATURE_VULKAN_HARDWARE_VERSION, 0x400000)) {
        "Vulkan 1.0 硬體加速"
    } else {
        "硬體加速渲染"
    }
    val vkLevelText = when (vkLevelFeature?.version) {
        1 -> "Hardware Level 1 (完整支援)"
        0 -> "Hardware Level 0 (基礎支援)"
        else -> if (vkVersionFeature != null) "已偵測硬體支援" else "未回報"
    }

    val display = context.getSystemService(DisplayManager::class.java)
        ?.getDisplay(Display.DEFAULT_DISPLAY)
    val refreshRate = display?.refreshRate?.toInt()?.coerceAtLeast(1) ?: 60
    val dm = context.resources.displayMetrics
    val resolutionText = "${dm.widthPixels} × ${dm.heightPixels} (${dm.densityDpi} dpi)"

    val rt = Runtime.getRuntime()
    val usedMb = ((rt.totalMemory() - rt.freeMemory()) / (1024L * 1024L)).coerceAtLeast(1L)
    val maxMb = (rt.maxMemory() / (1024L * 1024L)).coerceAtLeast(usedMb)

    val nm = context.getSystemService(NotificationManager::class.java)
    val scoresChannel = nm?.getNotificationChannel(LiveNotificationHelper.CHANNEL_SCORES)
    val reminderChannel = nm?.getNotificationChannel(LiveNotificationHelper.CHANNEL_REMINDERS)

    val manufacturer = Build.MANUFACTURER.orEmpty().replaceFirstChar {
        if (it.isLowerCase()) it.titlecase(Locale.getDefault()) else it.toString()
    }
    val model = Build.MODEL.orEmpty()
    val fullDevice = if (model.startsWith(manufacturer, ignoreCase = true)) model else "$manufacturer $model".trim()

    return DeviceDiagnostics(
        vulkanSummary = vulkanSummary,
        vulkanLevelText = vkLevelText,
        vulkanComputeSupported = vkCompute,
        deviceModel = fullDevice.ifBlank { "Android 裝置" },
        hardwareChip = Build.HARDWARE.orEmpty().ifBlank { "Unknown" },
        cpuAbi = Build.SUPPORTED_ABIS.firstOrNull().orEmpty().ifBlank { "Unknown" },
        androidVersion = "Android ${Build.VERSION.RELEASE} (API ${Build.VERSION.SDK_INT})",
        refreshRateHz = refreshRate,
        resolutionText = resolutionText,
        memoryUsedMb = usedMb,
        memoryMaxMb = maxMb,
        scoresChannelLabel = formatImportanceLabel(scoresChannel?.importance, scoresChannel?.shouldVibrate()),
        reminderChannelLabel = formatImportanceLabel(reminderChannel?.importance, reminderChannel?.shouldVibrate()),
        systemNotifEnabled = nm?.areNotificationsEnabled() ?: false
    )
}

private fun formatImportanceLabel(importance: Int?, vibrate: Boolean?): String {
    val level = when (importance) {
        NotificationManager.IMPORTANCE_HIGH -> "高重要性・橫幅提醒"
        NotificationManager.IMPORTANCE_DEFAULT -> "標準・聲音提醒"
        NotificationManager.IMPORTANCE_LOW -> "低重要性・靜音"
        NotificationManager.IMPORTANCE_MIN -> "最低・僅顯示於通知欄"
        NotificationManager.IMPORTANCE_NONE -> "已關閉"
        else -> "等待建立"
    }
    return if (vibrate == true && importance != NotificationManager.IMPORTANCE_NONE) {
        "$level・震動"
    } else {
        level
    }
}

fun collectLocalStorageStats(context: Context): LocalStorageStats {
    val dbBase = context.getDatabasePath("pulsesport.db")
    val dbBytes = listOf(
        dbBase,
        File(dbBase.path + "-wal"),
        File(dbBase.path + "-shm")
    ).sumOf { if (it.exists()) it.length() else 0L }
    val cacheBytes = dirSizeBytes(context.cacheDir)
    return LocalStorageStats(
        databaseBytes = dbBytes,
        cacheBytes = cacheBytes
    )
}

private fun dirSizeBytes(dir: File?): Long {
    if (dir == null || !dir.exists()) return 0L
    if (dir.isFile) return dir.length()
    var total = 0L
    dir.listFiles()?.forEach { child ->
        total += dirSizeBytes(child)
    }
    return total
}

fun formatByteSize(bytes: Long): String = when {
    bytes >= 1024L * 1024L -> String.format(Locale.getDefault(), "%.2f MB", bytes / (1024.0 * 1024.0))
    bytes >= 1024L -> String.format(Locale.getDefault(), "%.1f KB", bytes / 1024.0)
    else -> "$bytes B"
}

fun openAppNotificationSettings(context: Context) {
    val intent = Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).apply {
        putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    val started = runCatching { context.startActivity(intent) }.isSuccess
    if (!started) {
        val fallback = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
            data = Uri.fromParts("package", context.packageName, null)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        runCatching { context.startActivity(fallback) }
    }
}

@Composable
fun NotificationChannelStatusCard(
    diagnostics: DeviceDiagnostics,
    shape: Shape,
    onOpenSystemSettings: () -> Unit
) {
    Surface(
        shape = shape,
        color = MaterialTheme.colorScheme.surfaceContainer,
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onOpenSystemSettings)
            .testTag("open_system_notification_settings")
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.14f),
                    modifier = Modifier.size(38.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.NotificationsActive,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = "系統通知通道狀態",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = if (diagnostics.systemNotifEnabled) "系統已允許通知・點擊管理音效與橫幅" else "系統已封鎖通知・點擊前往開啟",
                        style = MaterialTheme.typography.bodySmall,
                        color = if (diagnostics.systemNotifEnabled) {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        } else {
                            MaterialTheme.colorScheme.error
                        }
                    )
                }
                Icon(
                    imageVector = Icons.Rounded.OpenInNew,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.72f),
                    modifier = Modifier.size(18.dp)
                )
            }
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        color = MaterialTheme.colorScheme.surfaceContainerHigh,
                        shape = RoundedCornerShape(16.dp)
                    )
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                DiagnosticInlineRow(label = "即時比分通道", value = diagnostics.scoresChannelLabel)
                DiagnosticInlineRow(label = "開賽提醒通道", value = diagnostics.reminderChannelLabel)
            }
        }
    }
}

@Composable
fun StorageAndCacheCard(
    storage: LocalStorageStats,
    isClearing: Boolean,
    followedCount: Int,
    favoriteTeamCount: Int,
    pinnedLeagueCount: Int,
    logCount: Int,
    unreadCount: Int,
    shape: Shape,
    onClearCache: () -> Unit
) {
    Surface(
        shape = shape,
        color = MaterialTheme.colorScheme.surfaceContainer,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.14f),
                    modifier = Modifier.size(38.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.Storage,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = "本機儲存與快取",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "追蹤資料儲存在本機 Room 資料庫，圖片與回應會自動快取",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        color = MaterialTheme.colorScheme.surfaceContainerHigh,
                        shape = RoundedCornerShape(16.dp)
                    )
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                DiagnosticInlineRow(label = "資料庫大小 (pulsesport.db)", value = formatByteSize(storage.databaseBytes))
                DiagnosticInlineRow(label = "圖片與暫存快取", value = formatByteSize(storage.cacheBytes))
                DiagnosticInlineRow(label = "資料表版本", value = "Room v6 (本機)")
                DiagnosticInlineRow(
                    label = "已儲存紀錄",
                    value = "賽事 $followedCount · 球隊 $favoriteTeamCount · 聯盟 $pinnedLeagueCount · 通知 $logCount (未讀 $unreadCount)"
                )
            }
            FilledTonalButton(
                onClick = onClearCache,
                enabled = !isClearing,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("clear_cache_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.CleaningServices,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (isClearing) "正在清理快取…" else "清除圖片與暫存快取",
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun LeagueCoverageCard(
    language: AppLanguage,
    shape: Shape
) {
    var expanded by remember { mutableStateOf(false) }
    val grouped = remember {
        SportLeague.activeCategories.mapNotNull { cat ->
            val leagues = SportLeague.activeLeagues.filter { it.category == cat }
            if (leagues.isEmpty()) null else cat to leagues
        }
    }

    Surface(
        shape = shape,
        color = MaterialTheme.colorScheme.surfaceContainer,
        modifier = Modifier
            .fillMaxWidth()
            .clickable { expanded = !expanded }
            .testTag("league_coverage_toggle")
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    modifier = Modifier.size(38.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.Sports,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = "支援運動與聯賽覆蓋範圍",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "${SportLeague.activeCategories.size} 大運動 · ${SportLeague.scoreboardLeagues.size} 即時賽程 · ${SportLeague.standingLeagues.size} 戰績榜 · 點擊${if (expanded) "收合" else "展開"}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Icon(
                    imageVector = if (expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            AnimatedVisibility(
                visible = expanded,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically()
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            color = MaterialTheme.colorScheme.surfaceContainerHigh,
                            shape = RoundedCornerShape(18.dp)
                        )
                        .padding(12.dp)
                ) {
                    grouped.forEach { (category, leagues) ->
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = leagueIcon(leagues.first()),
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = "${category.localizedLabel(language)} (${leagues.size})",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                leagues.forEach { lg ->
                                    Surface(
                                        shape = CircleShape,
                                        color = if (lg.supportsStandings) {
                                            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.72f)
                                        } else {
                                            MaterialTheme.colorScheme.surfaceContainerHighest
                                        }
                                    ) {
                                        Text(
                                            text = buildString {
                                                append(lg.localizedShortName(language))
                                                if (!lg.supportsScoreboard) append(" · 快訊")
                                                else if (lg.supportsStandings) append(" · 榜")
                                            },
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (lg.supportsStandings) {
                                                MaterialTheme.colorScheme.onPrimaryContainer
                                            } else {
                                                MaterialTheme.colorScheme.onSurfaceVariant
                                            },
                                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                    Text(
                        text = "提示：「榜」代表同時提供即時賽程與完整戰績積分榜；「快訊」代表新聞影音來源。",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
fun DeviceAndAboutSection(
    appName: String,
    diagnostics: DeviceDiagnostics
) {
    // Card 0: App identity & core specs
    Surface(
        shape = segmentedListItemShape(0, 3),
        color = MaterialTheme.colorScheme.surfaceContainer,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.primaryContainer,
                    modifier = Modifier.size(48.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.Info,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = appName,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "多聯盟即時比分・戰績・快訊影音追蹤",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.primaryContainer
                ) {
                    Text(
                        text = "v${BuildConfig.VERSION_NAME}",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        color = MaterialTheme.colorScheme.surfaceContainerHigh,
                        shape = RoundedCornerShape(16.dp)
                    )
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                DiagnosticInlineRow(label = "組建版本", value = "v${BuildConfig.VERSION_NAME} (Build ${BuildConfig.VERSION_CODE})")
                DiagnosticInlineRow(label = "應用程式 ID", value = BuildConfig.APPLICATION_ID)
                DiagnosticInlineRow(label = "設計系統", value = "Material 3 Expressive · Google Sans Flex")
                DiagnosticInlineRow(label = "即時資料來源", value = "ESPN Public API (賽程 / 戰績 / 新聞)")
                DiagnosticInlineRow(label = "新聞翻譯服務", value = "Google Translate")
            }
        }
    }

    // Card 1: Device & Vulkan rendering diagnostics
    Surface(
        shape = segmentedListItemShape(1, 3),
        color = MaterialTheme.colorScheme.surfaceContainer,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Layers,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = "渲染引擎與裝置診斷",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        color = MaterialTheme.colorScheme.surfaceContainerHigh,
                        shape = RoundedCornerShape(16.dp)
                    )
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(7.dp)
            ) {
                IconDiagnosticRow(Icons.Rounded.GraphicEq, "Vulkan 狀態", diagnostics.vulkanSummary)
                IconDiagnosticRow(Icons.Rounded.Layers, "硬體層級", diagnostics.vulkanLevelText)
                IconDiagnosticRow(
                    Icons.Rounded.Memory,
                    "Vulkan Compute",
                    if (diagnostics.vulkanComputeSupported) "支援" else "未啟用"
                )
                IconDiagnosticRow(Icons.Rounded.PhoneAndroid, "裝置型號", diagnostics.deviceModel)
                IconDiagnosticRow(Icons.Rounded.Memory, "平台 / 架構", "${diagnostics.hardwareChip} · ${diagnostics.cpuAbi}")
                IconDiagnosticRow(Icons.Rounded.Info, "系統版本", diagnostics.androidVersion)
                IconDiagnosticRow(Icons.Rounded.GraphicEq, "螢幕顯示", "${diagnostics.refreshRateHz} Hz · ${diagnostics.resolutionText}")
                IconDiagnosticRow(
                    Icons.Rounded.Storage,
                    "App 記憶體",
                    "${diagnostics.memoryUsedMb} MB / ${diagnostics.memoryMaxMb} MB"
                )
            }
        }
    }

    // Card 2: Privacy & data sources note
    Surface(
        shape = segmentedListItemShape(2, 3),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.72f),
                modifier = Modifier.size(36.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Rounded.PrivacyTip,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onTertiaryContainer,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
            Column(verticalArrangement = Arrangement.spacedBy(4.dp), modifier = Modifier.weight(1f)) {
                Text(
                    text = "隱私與資料說明",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "所有個人設定、關注賽事、喜愛球隊、置頂聯盟與推播紀錄皆僅儲存在你的裝置本機資料庫，無需註冊帳號也不上傳個人追蹤清單。",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.padding(top = 4.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Icon(Icons.Rounded.Public, null, modifier = Modifier.size(13.dp), tint = MaterialTheme.colorScheme.primary)
                        Text("ESPN 即時數據", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Icon(Icons.Rounded.Translate, null, modifier = Modifier.size(13.dp), tint = MaterialTheme.colorScheme.primary)
                        Text("Google 翻譯", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
    }
}

@Composable
private fun DiagnosticInlineRow(
    label: String,
    value: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(end = 12.dp)
        )
        Text(
            text = value,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            textAlign = androidx.compose.ui.text.style.TextAlign.End,
            modifier = Modifier.weight(1f, fill = false)
        )
    }
}

@Composable
private fun IconDiagnosticRow(
    icon: ImageVector,
    label: String,
    value: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier.padding(end = 12.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.85f),
                modifier = Modifier.size(14.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Text(
            text = value,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            textAlign = androidx.compose.ui.text.style.TextAlign.End,
            modifier = Modifier.weight(1f, fill = false)
        )
    }
}
