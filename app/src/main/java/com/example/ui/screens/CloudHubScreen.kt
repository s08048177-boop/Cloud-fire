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
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.DataUsage
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
import com.example.data.NetworkState
import com.example.data.PreferencesRepository
import com.example.ui.components.BadgePill
import com.example.ui.components.NetworkStatusChip
import com.example.ui.components.SectionHeader
import com.example.ui.components.TacticalCard
import com.example.ui.theme.AlertAmber
import com.example.ui.theme.DangerCrimson
import com.example.ui.theme.ShieldEmerald
import com.example.ui.theme.TacticalCyan

@Composable
fun CloudHubScreen(
    strings: AppStrings,
    networkState: NetworkState,
    customPortals: List<CloudPortal>,
    onOpenInApp: (CloudPortal) -> Unit,
    onAddPortal: (String, String) -> Boolean,
    onRemovePortal: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val googlePortals = remember(strings.isUrdu) { PreferencesRepository.googleDirectPortals(strings) }
    val ffPortals = remember(strings.isUrdu) { PreferencesRepository.freeFireCloudPortals(strings) }
    val otherPortals = remember(strings.isUrdu) { PreferencesRepository.otherCloudPortals(strings) }
    var showAddDialog by remember { mutableStateOf(false) }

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
                            text = strings.cloudTitle,
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.onBackground,
                        )
                        Text(
                            text = strings.cloudSubtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    NetworkStatusChip(networkState = networkState, strings = strings)
                }
            }

            item {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, TacticalCyan.copy(alpha = 0.35f)),
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(175.dp),
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_cloud_banner_1797662164548),
                            contentDescription = stringResource(R.string.desc_cloud_banner),
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize(),
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        colors = listOf(
                                            Color(0x660B0E14),
                                            Color(0xEE0B0E14),
                                        ),
                                    ),
                                ),
                        )
                        Column(
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                BadgePill(
                                    text = strings.cloudNoInstallBadge,
                                    color = ShieldEmerald,
                                    icon = Icons.Rounded.CloudDone,
                                )
                                BadgePill(
                                    text = strings.cloudUsesDataBadge,
                                    color = AlertAmber,
                                    icon = Icons.Rounded.DataUsage,
                                )
                            }
                            Text(
                                text = strings.cloudBannerTitle,
                                style = MaterialTheme.typography.titleLarge,
                                color = Color.White,
                            )
                            Text(
                                text = strings.cloudBannerBody,
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFFD5DCE8),
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
            }

            item {
                val (bgColor, icon, msg) = when (networkState) {
                    NetworkState.WIFI -> Triple(ShieldEmerald, Icons.Rounded.Wifi, strings.netWifiReady)
                    NetworkState.MOBILE_DATA -> Triple(AlertAmber, Icons.Rounded.WarningAmber, strings.netMobileWarning)
                    NetworkState.OFFLINE -> Triple(DangerCrimson, Icons.Rounded.WarningAmber, strings.browserOfflineMsg)
                }
                TacticalCard(
                    containerColor = bgColor.copy(alpha = 0.09f),
                    borderColor = bgColor.copy(alpha = 0.4f),
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = bgColor,
                            modifier = Modifier.size(22.dp),
                        )
                        Text(
                            text = msg,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                }
            }

            item {
                SectionHeader(
                    title = strings.googleSectionTitle,
                    accentColor = ShieldEmerald,
                )
            }

            items(googlePortals, key = { it.id }) { portal ->
                CloudPortalCard(
                    portal = portal,
                    strings = strings,
                    onOpenInApp = { onOpenInApp(portal) },
                    onOpenExternal = { openHttpsExternally(context, portal.url) },
                    onDelete = null,
                )
            }

            item {
                SectionHeader(
                    title = strings.freeFirePortalsSection,
                    accentColor = MaterialTheme.colorScheme.primary,
                )
            }

            items(ffPortals, key = { it.id }) { portal ->
                CloudPortalCard(
                    portal = portal,
                    strings = strings,
                    onOpenInApp = { onOpenInApp(portal) },
                    onOpenExternal = { openHttpsExternally(context, portal.url) },
                    onDelete = null,
                )
            }

            item {
                SectionHeader(
                    title = strings.otherPortalsSection,
                    accentColor = TacticalCyan,
                )
            }

            items(otherPortals, key = { it.id }) { portal ->
                CloudPortalCard(
                    portal = portal,
                    strings = strings,
                    onOpenInApp = { onOpenInApp(portal) },
                    onOpenExternal = { openHttpsExternally(context, portal.url) },
                    onDelete = null,
                )
            }

            item {
                SectionHeader(
                    title = strings.customPortalsTitle,
                    accentColor = ShieldEmerald,
                    trailing = {
                        TextButton(
                            onClick = { showAddDialog = true },
                            modifier = Modifier.testTag("add_cloud_link_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Add,
                                contentDescription = stringResource(R.string.desc_add_bookmark),
                                modifier = Modifier.size(18.dp),
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(strings.addLinkBtn)
                        }
                    },
                )
            }

            if (customPortals.isEmpty()) {
                item {
                    TacticalCard(containerColor = MaterialTheme.colorScheme.surfaceContainerLow) {
                        Row(
                            modifier = Modifier.padding(18.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Public,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(26.dp),
                            )
                            Text(
                                text = strings.noCustomLinks,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            } else {
                items(customPortals, key = { it.id }) { portal ->
                    CloudPortalCard(
                        portal = portal,
                        strings = strings,
                        onOpenInApp = { onOpenInApp(portal) },
                        onOpenExternal = { openHttpsExternally(context, portal.url) },
                        onDelete = { onRemovePortal(portal.id) },
                    )
                }
            }

            item { Spacer(modifier = Modifier.height(18.dp)) }
        }
    }

    if (showAddDialog) {
        AddPortalDialog(
            strings = strings,
            onDismiss = { showAddDialog = false },
            onSave = { name, url ->
                val ok = onAddPortal(name, url)
                if (ok) showAddDialog = false
                ok
            },
        )
    }
}

@Composable
fun CloudPortalCard(
    portal: CloudPortal,
    strings: AppStrings,
    onOpenInApp: () -> Unit,
    onOpenExternal: () -> Unit,
    onDelete: (() -> Unit)?,
    modifier: Modifier = Modifier,
) {
    val accent = when {
        portal.isGoogleDirect -> ShieldEmerald
        portal.isFreeFireCloud -> MaterialTheme.colorScheme.primary
        portal.isCustom -> ShieldEmerald
        else -> TacticalCyan
    }
    TacticalCard(
        modifier = modifier,
        borderColor = if (portal.isFreeFireCloud || portal.isGoogleDirect) accent.copy(alpha = 0.45f) else MaterialTheme.colorScheme.outline.copy(alpha = 0.65f),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(accent.copy(alpha = 0.15f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = when {
                            portal.isGoogleDirect -> Icons.Rounded.Public
                            portal.isFreeFireCloud -> Icons.Rounded.LocalFireDepartment
                            portal.isCustom -> Icons.Rounded.Language
                            else -> Icons.Rounded.SportsEsports
                        },
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.size(22.dp),
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Text(
                            text = portal.name,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        if (portal.isGoogleDirect) {
                            BadgePill(text = strings.googleTag, color = accent)
                        } else if (portal.isFreeFireCloud) {
                            BadgePill(text = strings.cloudFreeFireTag, color = accent)
                        }
                    }
                    Text(
                        text = portal.description,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                if (onDelete != null) {
                    IconButton(
                        onClick = onDelete,
                        modifier = Modifier.testTag("delete_bookmark_${portal.id}"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.DeleteOutline,
                            contentDescription = stringResource(R.string.desc_delete_bookmark),
                            tint = DangerCrimson,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Button(
                    onClick = onOpenInApp,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("open_in_app_${portal.id}"),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = accent,
                        contentColor = Color(0xFF0A0D12),
                    ),
                ) {
                    Text(
                        text = strings.openInAppBtn,
                        style = MaterialTheme.typography.labelLarge,
                    )
                }
                OutlinedButton(
                    onClick = onOpenExternal,
                    modifier = Modifier.testTag("open_external_${portal.id}"),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                        contentDescription = stringResource(R.string.desc_open_external),
                        modifier = Modifier.size(16.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = strings.openExternalBtn,
                        style = MaterialTheme.typography.labelMedium,
                    )
                }
            }
        }
    }
}

@Composable
private fun AddPortalDialog(
    strings: AppStrings,
    onDismiss: () -> Unit,
    onSave: (String, String) -> Boolean,
) {
    var name by remember { mutableStateOf("") }
    var url by remember { mutableStateOf("https://") }
    var showError by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        title = {
            Text(
                text = strings.addDialogTitle,
                style = MaterialTheme.typography.titleLarge,
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text(strings.nameFieldLabel) },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("bookmark_name_input"),
                )
                OutlinedTextField(
                    value = url,
                    onValueChange = {
                        url = it
                        showError = false
                    },
                    label = { Text(strings.urlFieldLabel) },
                    singleLine = true,
                    isError = showError,
                    supportingText = if (showError) {
                        { Text(strings.urlErrorMsg, color = DangerCrimson) }
                    } else null,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("bookmark_url_input"),
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val saved = onSave(name, url)
                    if (!saved) showError = true
                },
                modifier = Modifier.testTag("save_bookmark_button"),
            ) {
                Text(strings.saveBtn)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(strings.cancelBtn)
            }
        },
    )
}

fun openHttpsExternally(context: Context, url: String) {
    if (!PreferencesRepository.isValidHttpsUrl(url)) return
    runCatching {
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
            addCategory(Intent.CATEGORY_BROWSABLE)
        }
        context.startActivity(intent)
    }
}
