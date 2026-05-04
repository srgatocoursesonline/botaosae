package com.agzos.admin.ui.screens.versions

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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.agzos.admin.data.api.models.ExtensionVersion
import com.agzos.admin.ui.components.*
import com.agzos.admin.ui.theme.*
import com.agzos.admin.viewmodel.VersionsViewModel

@Composable
fun VersionsScreen(viewModel: VersionsViewModel = hiltViewModel()) {
    val uiState by viewModel.uiState.collectAsState()
    var showCreateDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundDark)
    ) {
        AgzosTopBar(
            title = "Versões",
            subtitle = "Histórico de versões da extensão"
        )

        Column(modifier = Modifier.fillMaxSize()) {
            // Current version banner
            val currentVersion = uiState.versions.find { it.isCurrent }
            if (currentVersion != null) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = PurpleContainer),
                    border = androidx.compose.foundation.BorderStroke(1.dp, PurplePrimary.copy(alpha = 0.5f))
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.CheckCircle, contentDescription = null, tint = PurpleLight, modifier = Modifier.size(24.dp))
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text("Versão Atual", style = MaterialTheme.typography.bodySmall, color = PurpleLight)
                            Text(currentVersion.version, style = MaterialTheme.typography.headlineSmall, color = TextPrimary)
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = { viewModel.loadVersions() },
                    shape = RoundedCornerShape(8.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, BorderColor),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = TextSecondary)
                ) {
                    Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Atualizar")
                }
                AgzosButton(
                    text = "Nova Versão",
                    onClick = { showCreateDialog = true },
                    icon = Icons.Default.Add
                )
            }

            Spacer(Modifier.height(8.dp))

            if (uiState.isLoading) {
                Box(Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = PurplePrimary)
                }
            } else if (uiState.versions.isEmpty()) {
                EmptyState("Nenhuma versão encontrada", Icons.Default.History)
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(uiState.versions, key = { it.id }) { version ->
                        VersionCard(
                            version = version,
                            onSetCurrent = { viewModel.setCurrentVersion(version.id) }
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
        CreateVersionDialog(
            onDismiss = { showCreateDialog = false },
            onConfirm = { version, changelog ->
                viewModel.createVersion(version, changelog)
                showCreateDialog = false
            }
        )
    }
}

@Composable
fun VersionCard(version: ExtensionVersion, onSetCurrent: () -> Unit) {
    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (version.isCurrent) PurpleContainer.copy(alpha = 0.5f) else CardDark
        ),
        border = androidx.compose.foundation.BorderStroke(
            1.dp,
            if (version.isCurrent) PurplePrimary.copy(alpha = 0.5f) else BorderColor
        )
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconCircle(Icons.Default.Tag, tint = if (version.isCurrent) PurpleLight else TextSecondary)
                    Spacer(Modifier.width(10.dp))
                    Column {
                        Text(version.version, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                        version.releasedAt?.let {
                            Text("Publicado: $it", style = MaterialTheme.typography.bodySmall, color = TextMuted)
                        }
                    }
                }
                if (version.isCurrent) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(4.dp))
                            .background(PurpleContainer)
                            .padding(horizontal = 8.dp, vertical = 3.dp)
                    ) {
                        Text("Atual", style = MaterialTheme.typography.labelSmall, color = PurpleLight)
                    }
                }
            }

            if (version.changelog.isNotBlank()) {
                Spacer(Modifier.height(8.dp))
                Text(version.changelog, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
            }

            if (!version.isCurrent) {
                Spacer(Modifier.height(10.dp))
                OutlinedButton(
                    onClick = onSetCurrent,
                    shape = RoundedCornerShape(8.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, PurplePrimary),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = PurplePrimary)
                ) {
                    Icon(Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Definir como atual", style = MaterialTheme.typography.labelMedium)
                }
            }
        }
    }
}

@Composable
fun CreateVersionDialog(onDismiss: () -> Unit, onConfirm: (String, String) -> Unit) {
    var version by remember { mutableStateOf("") }
    var changelog by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CardDark,
        title = { Text("Nova Versão", color = TextPrimary) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                AgzosTextField(value = version, onValueChange = { version = it }, label = "Versão", placeholder = "ex: v3.1.0")
                AgzosTextField(
                    value = changelog,
                    onValueChange = { changelog = it },
                    label = "Changelog",
                    placeholder = "O que mudou nessa versão...",
                    singleLine = false,
                    maxLines = 5
                )
            }
        },
        confirmButton = {
            AgzosButton(text = "Publicar", onClick = { onConfirm(version, changelog) }, enabled = version.isNotBlank(), icon = Icons.Default.Publish)
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancelar", color = TextSecondary) }
        }
    )
}
