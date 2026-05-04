package com.agzos.admin.ui.screens.featureflags

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.agzos.admin.data.api.models.FeatureFlag
import com.agzos.admin.ui.components.*
import com.agzos.admin.ui.theme.*
import com.agzos.admin.viewmodel.FeatureFlagsViewModel

@Composable
fun FeatureFlagsScreen(viewModel: FeatureFlagsViewModel = hiltViewModel()) {
    val uiState by viewModel.uiState.collectAsState()
    var showCreateDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundDark)
    ) {
        AgzosTopBar(
            title = "Feature Flags",
            subtitle = "Controle de funcionalidades"
        )

        Column(modifier = Modifier.fillMaxSize()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                StatCard("Total", uiState.flags.size.toString(), modifier = Modifier.weight(1f))
                StatCard("Ativas", uiState.flags.count { it.isEnabled }.toString(), valueColor = GreenActive, modifier = Modifier.weight(1f))
                StatCard("Inativas", uiState.flags.count { !it.isEnabled }.toString(), valueColor = TextSecondary, modifier = Modifier.weight(1f))
            }

            Row(
                modifier = Modifier.padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = { viewModel.loadFlags() },
                    shape = RoundedCornerShape(8.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, BorderColor),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = TextSecondary)
                ) {
                    Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Atualizar")
                }
                AgzosButton(
                    text = "Nova Flag",
                    onClick = { showCreateDialog = true },
                    icon = Icons.Default.Add
                )
            }

            Spacer(Modifier.height(8.dp))

            if (uiState.isLoading) {
                Box(Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = PurplePrimary)
                }
            } else if (uiState.flags.isEmpty()) {
                EmptyState("Nenhuma feature flag encontrada", Icons.Default.Flag)
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(uiState.flags, key = { it.id }) { flag ->
                        FeatureFlagCard(
                            flag = flag,
                            onToggle = { viewModel.toggleFlag(flag.id, !flag.isEnabled) },
                            onDelete = { viewModel.deleteFlag(flag.id) }
                        )
                    }
                }
            }

            uiState.successMessage?.let {
                SnackbarMessage(message = it, onDismiss = { viewModel.clearMessages() })
            }
            uiState.errorMessage?.let {
                SnackbarMessage(message = it, isError = true, onDismiss = { viewModel.clearMessages() })
            }
        }
    }

    if (showCreateDialog) {
        FeatureFlagDialog(
            onDismiss = { showCreateDialog = false },
            onConfirm = { name, description, isEnabled ->
                viewModel.createFlag(name, description, isEnabled)
                showCreateDialog = false
            }
        )
    }
}

@Composable
fun FeatureFlagCard(
    flag: FeatureFlag,
    onToggle: () -> Unit,
    onDelete: () -> Unit
) {
    var showDeleteConfirm by remember { mutableStateOf(false) }

    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = CardDark),
        border = androidx.compose.foundation.BorderStroke(1.dp, BorderColor)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(flag.name, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                    Spacer(Modifier.width(8.dp))
                    StatusBadge(flag.isEnabled)
                }
                if (flag.description.isNotBlank()) {
                    Spacer(Modifier.height(4.dp))
                    Text(flag.description, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                }
            }
            Switch(
                checked = flag.isEnabled,
                onCheckedChange = { onToggle() },
                colors = SwitchDefaults.colors(
                    checkedThumbColor = TextOnPurple,
                    checkedTrackColor = PurplePrimary,
                    uncheckedThumbColor = TextSecondary,
                    uncheckedTrackColor = SurfaceVariantDark
                )
            )
            IconButton(onClick = { showDeleteConfirm = true }, modifier = Modifier.size(36.dp)) {
                Icon(Icons.Default.Delete, contentDescription = "Excluir", tint = RedError, modifier = Modifier.size(18.dp))
            }
        }
    }

    if (showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            containerColor = CardDark,
            title = { Text("Excluir flag?", color = TextPrimary) },
            text = { Text("Excluir \"${flag.name}\"?", color = TextSecondary) },
            confirmButton = {
                Button(onClick = { onDelete(); showDeleteConfirm = false }, colors = ButtonDefaults.buttonColors(containerColor = RedError)) {
                    Text("Excluir")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) { Text("Cancelar", color = TextSecondary) }
            }
        )
    }
}

@Composable
fun FeatureFlagDialog(
    onDismiss: () -> Unit,
    onConfirm: (String, String, Boolean) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var isEnabled by remember { mutableStateOf(true) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CardDark,
        title = { Text("Nova Feature Flag", color = TextPrimary) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                AgzosTextField(value = name, onValueChange = { name = it }, label = "Nome", placeholder = "ex: new_ui_enabled")
                AgzosTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = "Descrição",
                    placeholder = "Descreva a funcionalidade...",
                    singleLine = false,
                    maxLines = 3
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Switch(
                        checked = isEnabled,
                        onCheckedChange = { isEnabled = it },
                        colors = SwitchDefaults.colors(checkedTrackColor = PurplePrimary)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text("Flag ativa", color = TextPrimary)
                }
            }
        },
        confirmButton = {
            AgzosButton(
                text = "Criar Flag",
                onClick = { onConfirm(name, description, isEnabled) },
                enabled = name.isNotBlank()
            )
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancelar", color = TextSecondary) }
        }
    )
}
