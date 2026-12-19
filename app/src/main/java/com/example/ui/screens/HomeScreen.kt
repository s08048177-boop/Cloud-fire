package com.example.ui.screens

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CleaningServices
import androidx.compose.material.icons.rounded.Cloud
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Shop
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.AppStrings
import com.example.data.CloudPortal
import com.example.data.MemoryMonitor
import com.example.data.MemorySnapshot
import com.example.data.NetworkState
import com.example.data.PreferencesRepository
import com.example.ui.components.BadgePill
import com.example.ui.components.MeterBar
import com.example.ui.components.NetworkStatusChip
import com.example.ui.components.SectionHeader
import com.example.ui.components.TacticalCard
import com.example.ui.theme.AlertAmber
import com.example.ui.theme.ShieldEmerald
import com.example.ui.theme.TacticalCyan

@Composable
fun HomeScreen(
    strings: AppStrings,
    memory: MemorySnapshot,
    cacheCapMb: Int,
    networkState: NetworkState,
    onOpenPortal: (CloudPortal) -> Unit,
    onOpenCloudTab: () -> Unit,
    onOpenMemoryTab: () -> Unit,
    onClearCache: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val googlePortals = remember(strings.isUrdu) { PreferencesRepository.googleDirectPortals(strings) }
    val ffPortals = remember(strings.isUrdu) { PreferencesRepository.freeFireCloudPortals(strings) }
    val primaryPortal = ffPortals.first()

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            // Top bar
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(
                                    Brush.linearGradient(
                                        listOf(
                                            MaterialTheme.colorScheme.primary,
                                            Color(0xFFFF9A3D),
                                        ),
                                    ),
                                ),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.LocalFireDepartment,
                                contentDescription = null,
                                tint = Color(0xFF1A0900),
                                modifier = Modifier.size(24.dp),
                            )
                        }
                        Column {
                            Text(
                                text = strings.appTitle,
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.onBackground,
                                fontWeight = FontWeight.Bold,
                            )
                            Text(
                                text = strings.appTagline,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                    NetworkStatusChip(networkState = networkState, strings = strings)
                }
            }

            // Hero Free Fire Cloud Launcher Card
            item {
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)),
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(250.dp),
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_hero_arena_1797662164924),
                            contentDescription = stringResource(R.string.desc_hero_banner),
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize(),
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        colors = listOf(
                                            Color(0x440B0E14),
                                            Color(0xBB0B0E14),
                                            Color(0xF50B0E14),
                                        ),
                                    ),
                                ),
                        )
                        Column(
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            BadgePill(
                                text = strings.heroBadge,
                                color = MaterialTheme.colorScheme.primary,
                                icon = Icons.Rounded.Cloud,
                            )
                            Text(
                                text = strings.heroTitle,
                                style = MaterialTheme.typography.headlineMedium,
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                            )
                            Text(
                                text = strings.heroSubtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFFD8DFEC),
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Button(
                                    onClick = { onOpenPortal(primaryPortal) },
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("hero_launch_cloud_button"),
                                    shape = RoundedCornerShape(14.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = MaterialTheme.colorScheme.primary,
                                        contentColor = Color(0xFF1A0900),
                                    ),
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.PlayArrow,
                                        contentDescription = null,
                                        modifier = Modifier.size(20.dp),
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = strings.launchPrimaryCta,
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold,
                                    )
                                }
                                OutlinedButton(
                                    onClick = onOpenCloudTab,
                                    modifier = Modifier
                                        .height(48.dp)
                                        .testTag("hero_all_portals_button"),
                                    shape = RoundedCornerShape(14.dp),
                                    border = BorderStroke(1.dp, TacticalCyan.copy(alpha = 0.7f)),
                                    colors = ButtonDefaults.outlinedButtonColors(
                                        contentColor = TacticalCyan,
                                    ),
                                ) {
                                    Text(
                                        text = strings.openAllPortalsCta,
                                        style = MaterialTheme.typography.labelLarge,
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Direct Google Connection (No Sign-In)
            item {
                TacticalCard(borderColor = ShieldEmerald.copy(alpha = 0.45f)) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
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
                                    imageVector = Icons.Rounded.Public,
                                    contentDescription = null,
                                    tint = ShieldEmerald,
                                    modifier = Modifier.size(20.dp),
                                )
                                Text(
                                    text = strings.googleDirectTitle,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                )
                            }
                            BadgePill(
                                text = strings.googleDirectBadge,
                                color = ShieldEmerald,
                            )
                        }
                        Text(
                            text = strings.googleDirectSubtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Button(
                                onClick = { onOpenPortal(googlePortals[0]) },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("home_open_google_button"),
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = ShieldEmerald,
                                    contentColor = Color(0xFF002112),
                                ),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Public,
                                    contentDescription = stringResource(R.string.desc_open_google),
                                    modifier = Modifier.size(18.dp),
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = strings.openGoogleBtn,
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                )
                            }
                            OutlinedButton(
                                onClick = { onOpenPortal(googlePortals[1]) },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("home_search_ff_google_button"),
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, TacticalCyan.copy(alpha = 0.7f)),
                                colors = ButtonDefaults.outlinedButtonColors(
                                    contentColor = TacticalCyan,
                                ),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Search,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp),
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = strings.searchFfCloudBtn,
                                    style = MaterialTheme.typography.labelLarge,
                                )
                            }
                        }
                    }
                }
            }

            // Live Memory & App Cache Vault Card
            item {
                val capBytes = cacheCapMb * 1024L * 1024L
                val vaultFraction = if (capBytes > 0L) {
                    (memory.appTotalCacheBytes.toFloat() / capBytes.toFloat()).coerceIn(0f, 1f)
                } else 0f

                TacticalCard(borderColor = TacticalCyan.copy(alpha = 0.35f)) {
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
                                    imageVector = Icons.Rounded.Memory,
                                    contentDescription = null,
                                    tint = TacticalCyan,
                                    modifier = Modifier.size(20.dp),
                                )
                                Text(
                                    text = strings.memoryCardTitle,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                )
                            }
                            TextButton(
                                onClick = onOpenMemoryTab,
                                modifier = Modifier.testTag("home_memory_details_button"),
                            ) {
                                Text(strings.openAllPortalsCta)
                            }
                        }

                        MeterBar(
                            label = strings.phoneRamLabel,
                            valueText = "${MemoryMonitor.formatBytes(memory.phoneRamUsedBytes)} / ${MemoryMonitor.formatBytes(memory.phoneRamTotalBytes)}",
                            fraction = memory.phoneRamUsedFraction,
                            color = TacticalCyan,
                        )
                        MeterBar(
                            label = strings.phoneStorageLabel,
                            valueText = "${MemoryMonitor.formatBytes(memory.phoneStorageUsedBytes)} / ${MemoryMonitor.formatBytes(memory.phoneStorageTotalBytes)}",
                            fraction = memory.phoneStorageUsedFraction,
                            color = ShieldEmerald,
                        )
                        MeterBar(
                            label = strings.appVaultLabel,
                            valueText = strings.vaultUsageOfCap(
                                MemoryMonitor.formatBytes(memory.appTotalCacheBytes),
                                "$cacheCapMb MB",
                            ),
                            fraction = vaultFraction,
                            color = MaterialTheme.colorScheme.primary,
                        )

                        Button(
                            onClick = onClearCache,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("home_clear_cache_button"),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.surfaceVariant,
                                contentColor = MaterialTheme.colorScheme.onSurface,
                            ),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CleaningServices,
                                contentDescription = stringResource(R.string.desc_clear_cache),
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp),
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = strings.clearCacheBtn,
                                style = MaterialTheme.typography.labelLarge,
                            )
                        }
                    }
                }
            }

            // Free Fire Cloud Servers Section
            item {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    SectionHeader(
                        title = strings.freeFireCloudTitle,
                        accentColor = MaterialTheme.colorScheme.primary,
                    )
                    Text(
                        text = strings.freeFireCloudSubtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            items(ffPortals, key = { it.id }) { portal ->
                CloudPortalCard(
                    portal = portal,
                    strings = strings,
                    onOpenInApp = { onOpenPortal(portal) },
                    onOpenExternal = { openHttpsExternally(context, portal.url) },
                    onDelete = null,
                )
            }

            // Official Google Play Store Section
            item {
                SectionHeader(
                    title = strings.officialStoreTitle,
                    accentColor = ShieldEmerald,
                )
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    OfficialPlayCard(
                        title = strings.officialFfName,
                        subtitle = strings.officialFfDesc,
                        buttonText = strings.openPlayStoreBtn,
                        modifier = Modifier.weight(1f),
                        testTag = "open_official_ff_button",
                        onClick = {
                            launchInstalledOrStore(
                                context,
                                PreferencesRepository.OFFICIAL_FF_PACKAGE,
                                PreferencesRepository.PLAY_STORE_FF_URL,
                            )
                        },
                    )
                    OfficialPlayCard(
                        title = strings.officialFfMaxName,
                        subtitle = strings.officialFfMaxDesc,
                        buttonText = strings.openPlayStoreBtn,
                        modifier = Modifier.weight(1f),
                        testTag = "open_official_ffmax_button",
                        onClick = {
                            launchInstalledOrStore(
                                context,
                                PreferencesRepository.OFFICIAL_FF_MAX_PACKAGE,
                                PreferencesRepository.PLAY_STORE_FF_MAX_URL,
                            )
                        },
                    )
                }
            }

            // Honest reality banner
            item {
                TacticalCard(
                    containerColor = AlertAmber.copy(alpha = 0.08f),
                    borderColor = AlertAmber.copy(alpha = 0.4f),
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.Top,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(AlertAmber.copy(alpha = 0.16f)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Info,
                                contentDescription = null,
                                tint = AlertAmber,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = strings.honestyBannerTitle,
                                style = MaterialTheme.typography.titleSmall,
                                color = AlertAmber,
                                fontWeight = FontWeight.Bold,
                            )
                            Text(
                                text = strings.honestyBannerBody,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }
}

@Composable
private fun OfficialPlayCard(
    title: String,
    subtitle: String,
    buttonText: String,
    testTag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    TacticalCard(
        modifier = modifier,
        borderColor = ShieldEmerald.copy(alpha = 0.35f),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Icon(
                imageVector = Icons.Rounded.Storage,
                contentDescription = null,
                tint = ShieldEmerald,
                modifier = Modifier.size(22.dp),
            )
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis,
            )
            OutlinedButton(
                onClick = onClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag(testTag),
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, ShieldEmerald.copy(alpha = 0.6f)),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Shop,
                    contentDescription = null,
                    tint = ShieldEmerald,
                    modifier = Modifier.size(16.dp),
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = buttonText,
                    style = MaterialTheme.typography.labelMedium,
                    color = ShieldEmerald,
                )
            }
        }
    }
}

private fun launchInstalledOrStore(
    context: Context,
    packageName: String,
    playStoreUrl: String,
) {
    runCatching {
        val launchIntent = context.packageManager.getLaunchIntentForPackage(packageName)
        if (launchIntent != null) {
            context.startActivity(launchIntent)
        } else {
            context.startActivity(
                Intent(Intent.ACTION_VIEW, Uri.parse(playStoreUrl)).apply {
                    addCategory(Intent.CATEGORY_BROWSABLE)
                },
            )
        }
    }
}
