package com.nexus.feature.devices.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.LaptopMac
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.outlined.Storage
import androidx.compose.material.icons.outlined.VerifiedUser
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.nexus.core.model.DevicePlatform
import com.nexus.core.model.PairedDevice
import com.nexus.core.model.TransportType

@Composable
fun DevicesRoute(
    modifier: Modifier = Modifier,
    viewModel: DevicesViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    DevicesScreen(
        uiState = uiState,
        onSearchQueryChanged = viewModel::onSearchQueryChanged,
        onToggleTrustedOnly = viewModel::onToggleTrustedOnly,
        onOpenCreateDialog = viewModel::onOpenCreateDialog,
        onOpenEditDialog = viewModel::onOpenEditDialog,
        onDismissEditor = viewModel::onDismissEditor,
        onEditorNameChanged = viewModel::onEditorNameChanged,
        onEditorHostChanged = viewModel::onEditorHostChanged,
        onEditorPlatformChanged = viewModel::onEditorPlatformChanged,
        onEditorTransportChanged = viewModel::onEditorTransportChanged,
        onEditorTrustedChanged = viewModel::onEditorTrustedChanged,
        onSaveDevice = viewModel::onSaveDevice,
        onToggleDeviceTrust = viewModel::onToggleDeviceTrust,
        onRequestDelete = viewModel::onRequestDelete,
        onDismissDeleteDialog = viewModel::onDismissDeleteDialog,
        onConfirmDelete = viewModel::onConfirmDelete,
        onSeedSampleDevices = viewModel::onSeedSampleDevices,
        onFeedbackConsumed = viewModel::onFeedbackConsumed,
        modifier = modifier
    )
}

@Composable
fun DevicesScreen(
    uiState: DevicesUiState,
    onSearchQueryChanged: (String) -> Unit,
    onToggleTrustedOnly: () -> Unit,
    onOpenCreateDialog: () -> Unit,
    onOpenEditDialog: (PairedDevice) -> Unit,
    onDismissEditor: () -> Unit,
    onEditorNameChanged: (String) -> Unit,
    onEditorHostChanged: (String) -> Unit,
    onEditorPlatformChanged: (DevicePlatform) -> Unit,
    onEditorTransportChanged: (TransportType) -> Unit,
    onEditorTrustedChanged: (Boolean) -> Unit,
    onSaveDevice: () -> Unit,
    onToggleDeviceTrust: (PairedDevice) -> Unit,
    onRequestDelete: (PairedDevice) -> Unit,
    onDismissDeleteDialog: () -> Unit,
    onConfirmDelete: () -> Unit,
    onSeedSampleDevices: () -> Unit,
    onFeedbackConsumed: () -> Unit,
    modifier: Modifier = Modifier
) {
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(uiState.feedbackMessage) {
        val message = uiState.feedbackMessage ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(message)
        onFeedbackConsumed()
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        floatingActionButton = {
            FloatingActionButton(
                onClick = onOpenCreateDialog,
                containerColor = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer
            ) {
                Icon(
                    imageVector = Icons.Outlined.Add,
                    contentDescription = "Adicionar dispositivo pareado"
                )
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 16.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                DevicesHeader(
                    totalCount = uiState.allDevices.size,
                    trustedCount = uiState.trustedCount
                )
            }

            item {
                OutlinedTextField(
                    value = uiState.searchQuery,
                    onValueChange = onSearchQueryChanged,
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    shape = RoundedCornerShape(20.dp),
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Outlined.Search,
                            contentDescription = null
                        )
                    },
                    placeholder = {
                        Text(text = "Buscar Mac por nome ou endereço...")
                    }
                )
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    FilterChip(
                        selected = uiState.trustedOnly,
                        onClick = onToggleTrustedOnly,
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Outlined.VerifiedUser,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                        },
                        label = { Text(text = "Somente confiáveis") }
                    )

                    Surface(
                        shape = RoundedCornerShape(50),
                        color = MaterialTheme.colorScheme.secondaryContainer
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Storage,
                                contentDescription = null,
                                modifier = Modifier.size(14.dp),
                                tint = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                            Text(
                                text = "Room SQLite",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            if (uiState.filteredDevices.isEmpty() && !uiState.isLoading) {
                item {
                    EmptyDevicesCard(
                        hasAnyDevices = uiState.allDevices.isNotEmpty(),
                        onAddClick = onOpenCreateDialog,
                        onSeedSamplesClick = onSeedSampleDevices
                    )
                }
            } else {
                items(
                    items = uiState.filteredDevices,
                    key = { it.id }
                ) { device ->
                    PairedDeviceCard(
                        device = device,
                        onEditClick = { onOpenEditDialog(device) },
                        onToggleTrustClick = { onToggleDeviceTrust(device) },
                        onDeleteClick = { onRequestDelete(device) }
                    )
                }
            }
        }
    }

    uiState.editorState?.let { editor ->
        PairedDeviceEditorDialog(
            editorState = editor,
            onNameChanged = onEditorNameChanged,
            onHostChanged = onEditorHostChanged,
            onPlatformChanged = onEditorPlatformChanged,
            onTransportChanged = onEditorTransportChanged,
            onTrustedChanged = onEditorTrustedChanged,
            onDismiss = onDismissEditor,
            onConfirm = onSaveDevice
        )
    }

    uiState.devicePendingDelete?.let { pending ->
        AlertDialog(
            onDismissRequest = onDismissDeleteDialog,
            title = { Text(text = "Remover dispositivo?") },
            text = {
                Text(
                    text = "O registro \"${pending.name}\" será excluído permanentemente do banco de dados local Room."
                )
            },
            confirmButton = {
                Button(onClick = onConfirmDelete) {
                    Text(text = "Excluir")
                }
            },
            dismissButton = {
                TextButton(onClick = onDismissDeleteDialog) {
                    Text(text = "Cancelar")
                }
            }
        )
    }
}

@Composable
private fun DevicesHeader(
    totalCount: Int,
    trustedCount: Int
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Text(
                text = "ECOSSISTEMA NEXUS • CRUD ROOM",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Dispositivos Pareados",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onBackground,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "$totalCount cadastrados • $trustedCount confiáveis",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun PairedDeviceCard(
    device: PairedDevice,
    onEditClick: () -> Unit,
    onToggleTrustClick: () -> Unit,
    onDeleteClick: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(
            width = 1.dp,
            color = if (device.isTrusted) {
                MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)
            } else {
                MaterialTheme.colorScheme.outlineVariant
            }
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(
                                if (device.isTrusted) {
                                    MaterialTheme.colorScheme.primaryContainer
                                } else {
                                    MaterialTheme.colorScheme.surfaceVariant
                                }
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.LaptopMac,
                            contentDescription = null,
                            tint = if (device.isTrusted) {
                                MaterialTheme.colorScheme.onPrimaryContainer
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            }
                        )
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = device.name,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = device.hostAddress,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    FilledTonalIconButton(onClick = onEditClick) {
                        Icon(
                            imageVector = Icons.Outlined.Edit,
                            contentDescription = "Editar ${device.name}",
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    IconButton(onClick = onDeleteClick) {
                        Icon(
                            imageVector = Icons.Outlined.DeleteOutline,
                            contentDescription = "Excluir ${device.name}",
                            tint = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                MetadataPill(text = device.platform.badgeLabel)
                MetadataPill(text = device.preferredTransport.badgeLabel)
                MetadataPill(
                    text = if (device.isTrusted) "Confiável" else "Confiança Revogada",
                    highlighted = device.isTrusted
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = device.publicKeyFingerprint,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                TextButton(onClick = onToggleTrustClick) {
                    Icon(
                        imageVector = Icons.Outlined.Shield,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.size(6.dp))
                    Text(
                        text = if (device.isTrusted) "Revogar" else "Confiar"
                    )
                }
            }
        }
    }
}

@Composable
private fun MetadataPill(
    text: String,
    highlighted: Boolean = false
) {
    Surface(
        shape = RoundedCornerShape(50),
        color = if (highlighted) {
            MaterialTheme.colorScheme.primaryContainer
        } else {
            MaterialTheme.colorScheme.surfaceVariant
        }
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = if (highlighted) {
                MaterialTheme.colorScheme.onPrimaryContainer
            } else {
                MaterialTheme.colorScheme.onSurfaceVariant
            },
            fontWeight = FontWeight.Medium,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
        )
    }
}

@Composable
private fun EmptyDevicesCard(
    hasAnyDevices: Boolean,
    onAddClick: () -> Unit,
    onSeedSamplesClick: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = Icons.Outlined.LaptopMac,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(44.dp)
            )
            Text(
                text = if (hasAnyDevices) {
                    "Nenhum dispositivo corresponde ao filtro"
                } else {
                    "Nenhum Mac pareado ainda"
                },
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = if (hasAnyDevices) {
                    "Ajuste o texto de busca ou desative o filtro de dispositivos confiáveis."
                } else {
                    "Cadastre um computador Mac ou carregue exemplos para testar o CRUD completo no banco de dados local Room."
                },
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            if (!hasAnyDevices) {
                Spacer(modifier = Modifier.height(4.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Button(onClick = onAddClick) {
                        Text(text = "Novo Mac")
                    }
                    OutlinedButton(onClick = onSeedSamplesClick) {
                        Text(text = "Carregar Exemplos")
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun PairedDeviceEditorDialog(
    editorState: DeviceEditorState,
    onNameChanged: (String) -> Unit,
    onHostChanged: (String) -> Unit,
    onPlatformChanged: (DevicePlatform) -> Unit,
    onTransportChanged: (TransportType) -> Unit,
    onTrustedChanged: (Boolean) -> Unit,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = if (editorState.isEditing) "Editar Dispositivo" else "Novo Dispositivo Mac"
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = editorState.name,
                    onValueChange = onNameChanged,
                    label = { Text(text = "Nome do dispositivo") },
                    placeholder = { Text(text = "Ex.: MacBook Pro M2") },
                    isError = editorState.validationError != null,
                    supportingText = editorState.validationError?.let { err ->
                        { Text(text = err) }
                    },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = editorState.hostAddress,
                    onValueChange = onHostChanged,
                    label = { Text(text = "Endereço local / porta") },
                    placeholder = { Text(text = "macbook-pro.local:9443") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "Plataforma",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        DevicePlatform.entries.forEach { platform ->
                            FilterChip(
                                selected = editorState.platform == platform,
                                onClick = { onPlatformChanged(platform) },
                                label = { Text(text = platform.badgeLabel) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                    selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            )
                        }
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "Transporte Preferencial",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        TransportType.entries.forEach { transport ->
                            FilterChip(
                                selected = editorState.preferredTransport == transport,
                                onClick = { onTransportChanged(transport) },
                                label = { Text(text = transport.badgeLabel) }
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Dispositivo confiável",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Switch(
                        checked = editorState.isTrusted,
                        onCheckedChange = onTrustedChanged
                    )
                }
            }
        },
        confirmButton = {
            FilledTonalButton(onClick = onConfirm) {
                Text(text = if (editorState.isEditing) "Salvar" else "Cadastrar")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(text = "Cancelar")
            }
        }
    )
}
