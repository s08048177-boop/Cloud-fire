package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CleaningServices
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.AppLanguage
import com.example.data.AppPreferences
import com.example.data.AppStrings
import com.example.data.MemoryMonitor
import com.example.data.MemorySnapshot
import com.example.ui.components.ArcGauge
import com.example.ui.components.MeterBar
import com.example.ui.components.SectionHeader
import com.example.ui.components.TacticalCard
import com.example.ui.theme.AlertAmber
import com.example.ui.theme.ShieldEmerald
import com.example.ui.theme.TacticalCyan

@Composable
fun MemoryVaultScreen(
    strings: AppStrings,
    memory: MemorySnapshot,
    preferences: AppPreferences,
    onRefresh: () -> Unit,
    onClearCache: () -> Unit,
    onCacheCapChange: (Int) -> Unit,
    onLanguageChange: (AppLanguage) -> Unit,
    onAutoClearChange: (Boolean) -> Unit,
    onDesktopDefaultChange: (Boolean) -> Unit,
    onLandscapeDefaultChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    val cacheCapBytes = preferences.cacheCapMb * 1024L * 1024L
    val vaultFraction = if (cacheCapBytes > 0L) {
        (memory.appTotalCacheBytes.toFloat() / cacheCapBytes.toFloat()).coerceIn(0f, 1f)
    } else 0f
    val capOptions = listOf(16, 32, 64, 128)

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = strings.memoryTitle,
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.onBackground,
                        )
                        Text(
                            text = strings.memorySubtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    IconButton(
                        onClick = onRefresh,
                        modifier = Modifier.testTag("refresh_memory_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Refresh,
                            contentDescription = stringResource(R.string.desc_refresh_memory),
                            tint = TacticalCyan,
                        )
                    }
                }
            }

            // Dual Phone Storage & RAM Gauges
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    TacticalCard(
                        modifier = Modifier.weight(1f),
                        borderColor = ShieldEmerald.copy(alpha = 0.35f),
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Text(
                                text = strings.phoneStorageTitle,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            ArcGauge(
                                fraction = memory.phoneStorageUsedFraction,
                                color = ShieldEmerald,
                                centerLabel = "${(memory.phoneStorageUsedFraction * 100).toInt()}%",
                                centerSubLabel = strings.usedLabel,
                                size = 104.dp,
                            )
                            Text(
                                text = "${strings.freeLabel}: ${MemoryMonitor.formatBytes(memory.phoneStorageAvailableBytes)}",
                                style = MaterialTheme.typography.labelSmall,
                                color = ShieldEmerald,
                                fontWeight = FontWeight.SemiBold,
                            )
                            Text(
                                text = "${strings.totalLabel}: ${MemoryMonitor.formatBytes(memory.phoneStorageTotalBytes)}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }

                    TacticalCard(
                        modifier = Modifier.weight(1f),
                        borderColor = TacticalCyan.copy(alpha = 0.35f),
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Text(
                                text = strings.phoneRamTitle,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            ArcGauge(
                                fraction = memory.phoneRamUsedFraction,
                                color = TacticalCyan,
                                centerLabel = "${(memory.phoneRamUsedFraction * 100).toInt()}%",
                                centerSubLabel = strings.usedLabel,
                                size = 104.dp,
                            )
                            Text(
                                text = "${strings.freeLabel}: ${MemoryMonitor.formatBytes(memory.phoneRamAvailableBytes)}",
                                style = MaterialTheme.typography.labelSmall,
                                color = TacticalCyan,
                                fontWeight = FontWeight.SemiBold,
                            )
                            Text(
                                text = "${strings.totalLabel}: ${MemoryMonitor.formatBytes(memory.phoneRamTotalBytes)}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }

            // App Memory Vault Card
            item {
                TacticalCard(borderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Memory,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(22.dp),
                            )
                            Text(
                                text = strings.appVaultTitle,
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                        Text(
                            text = strings.appVaultDesc,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )

                        MeterBar(
                            label = strings.appVaultLabel,
                            valueText = strings.vaultUsageOfCap(
                                MemoryMonitor.formatBytes(memory.appTotalCacheBytes),
                                "${preferences.cacheCapMb} MB",
                            ),
                            fraction = vaultFraction,
                            color = MaterialTheme.colorScheme.primary,
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            StatTile(
                                label = strings.vaultCacheLabel,
                                value = MemoryMonitor.formatBytes(memory.appCacheBytes),
                                modifier = Modifier.weight(1f),
                            )
                            StatTile(
                                label = strings.vaultCodeCacheLabel,
                                value = MemoryMonitor.formatBytes(memory.appCodeCacheBytes),
                                modifier = Modifier.weight(1f),
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            StatTile(
                                label = strings.vaultFilesLabel,
                                value = MemoryMonitor.formatBytes(memory.appFilesBytes),
                                modifier = Modifier.weight(1f),
                            )
                            StatTile(
                                label = strings.vaultHeapLabel,
                                value = MemoryMonitor.formatBytes(memory.jvmHeapUsedBytes),
                                modifier = Modifier.weight(1f),
                            )
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = strings.vaultLimitLabel,
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Text(
                                text = strings.vaultLimitHint,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                capOptions.forEach { cap ->
                                    val selected = preferences.cacheCapMb == cap
                                    FilterChip(
                                        selected = selected,
                                        onClick = { onCacheCapChange(cap) },
                                        label = { Text("$cap MB") },
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("cache_cap_${cap}_chip"),
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.2f),
                                            selectedLabelColor = MaterialTheme.colorScheme.primary,
                                        ),
                                        border = BorderStroke(
                                            1.dp,
                                            if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
                                        ),
                                    )
                                }
                            }
                        }

                        Button(
                            onClick = onClearCache,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("vault_clear_cache_button"),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primary,
                                contentColor = Color(0xFF1A0900),
                            ),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CleaningServices,
                                contentDescription = stringResource(R.string.desc_clear_cache),
                                modifier = Modifier.size(18.dp),
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = strings.clearCacheBtn,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }
                }
            }

            // Settings Card
            item {
                SectionHeader(
                    title = strings.settingsTitle,
                    accentColor = TacticalCyan,
                )
            }

            item {
                TacticalCard {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Settings,
                                    contentDescription = null,
                                    tint = TacticalCyan,
                                    modifier = Modifier.size(18.dp),
                                )
                                Text(
                                    text = strings.languageLabel,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.SemiBold,
                                )
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                AppLanguage.entries.forEach { lang ->
                                    val selected = preferences.language == lang
                                    FilterChip(
                                        selected = selected,
                                        onClick = { onLanguageChange(lang) },
                                        label = { Text(lang.displayName) },
                                        modifier = Modifier.testTag("lang_${lang.code}_chip"),
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = TacticalCyan.copy(alpha = 0.2f),
                                            selectedLabelColor = TacticalCyan,
                                        ),
                                    )
                                }
                            }
                        }

                        SettingSwitchRow(
                            title = strings.autoClearExitLabel,
                            subtitle = strings.autoClearExitDesc,
                            checked = preferences.autoClearOnExit,
                            onCheckedChange = onAutoClearChange,
                            testTag = "switch_auto_clear",
                        )
                        SettingSwitchRow(
                            title = strings.landscapeDefaultLabel,
                            subtitle = strings.landscapeDefaultDesc,
                            checked = preferences.landscapeDefault,
                            onCheckedChange = onLandscapeDefaultChange,
                            testTag = "switch_landscape_default",
                        )
                        SettingSwitchRow(
                            title = strings.desktopDefaultLabel,
                            subtitle = strings.desktopDefaultDesc,
                            checked = preferences.desktopModeDefault,
                            onCheckedChange = onDesktopDefaultChange,
                            testTag = "switch_desktop_default",
                        )
                    }
                }
            }

            // Honest Facts Card
            item {
                TacticalCard(
                    containerColor = AlertAmber.copy(alpha = 0.08f),
                    borderColor = AlertAmber.copy(alpha = 0.4f),
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Info,
                                contentDescription = null,
                                tint = AlertAmber,
                                modifier = Modifier.size(20.dp),
                            )
                            Text(
                                text = strings.truthCardTitle,
                                style = MaterialTheme.typography.titleMedium,
                                color = AlertAmber,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                        strings.truthCardPoints.forEach { (heading, body) ->
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = heading,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    fontWeight = FontWeight.Bold,
                                )
                                Text(
                                    text = body,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(18.dp)) }
        }
    }
}

@Composable
private fun StatTile(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f))
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            text = value,
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurface,
            fontWeight = FontWeight.Bold,
        )
    }
}

@Composable
private fun SettingSwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.SemiBold,
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = Modifier.testTag(testTag),
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color(0xFF1A0900),
                checkedTrackColor = MaterialTheme.colorScheme.primary,
            ),
        )
    }
}
