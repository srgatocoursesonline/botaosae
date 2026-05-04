package com.agzos.admin.ui.screens.notifications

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
import com.agzos.admin.data.api.models.Notification
import com.agzos.admin.ui.components.*
import com.agzos.admin.ui.theme.*
import com.agzos.admin.viewmodel.NotificationsViewModel

@Composable
fun NotificationsScreen(viewModel: NotificationsViewModel = hiltViewModel()) {
    val uiState by viewModel.uiState.collectAsState()
    var showSendDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundDark)
    ) {
        AgzosTopBar(
            title = "Notificações",
            subtitle = "Envie mensagens para os usuários"
        )

        Column(modifier = Modifier.fillMaxSize()) {
            // Send notification card
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = CardDark),
                border = androidx.compose.foundation.BorderStroke(1.dp, BorderColor)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconCircle(Icons.Default.Send, tint = PurpleLight)
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text("Enviar Notificação", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                            Text("Broadcast para todos os usuários", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                    AgzosButton(
                        text = "Compor Notificação",
                        onClick = { showSendDialog = true },
                        isLoading = uiState.isSending,
                        modifier = Modifier.fillMaxWidth(),
                        icon = Icons.Default.NotificationAdd
                    )
                }
            }

            Text(
                text = "Histórico",
                style = MaterialTheme.typography.titleLarge,
                color = TextPrimary,
                modifier = Modifier.padding(horizontal = 16.dp)
            )
            Spacer(Modifier.height(8.dp))

            if (uiState.isLoading) {
                Box(Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = PurplePrimary)
                }
            } else if (uiState.notifications.isEmpty()) {
                EmptyState("Nenhuma notificação enviada", Icons.Default.Notifications)
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(uiState.notifications, key = { it.id }) { notification ->
                        NotificationCard(notification)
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

    if (showSendDialog) {
        SendNotificationDialog(
            isSending = uiState.isSending,
            onDismiss = { showSendDialog = false },
            onSend = { title, body ->
                viewModel.sendNotification(title, body)
                showSendDialog = false
            }
        )
    }
}

@Composable
fun NotificationCard(notification: Notification) {
    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = CardDark),
        border = androidx.compose.foundation.BorderStroke(1.dp, BorderColor)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    Icon(Icons.Default.Notifications, contentDescription = null, tint = PurpleLight, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(notification.title, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                }
                Text(
                    "${notification.recipientCount} usuários",
                    style = MaterialTheme.typography.bodySmall,
                    color = GreenActive
                )
            }
            if (notification.body.isNotBlank()) {
                Spacer(Modifier.height(6.dp))
                Text(notification.body, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
            }
            notification.sentAt?.let {
                Spacer(Modifier.height(4.dp))
                Text("Enviado: $it", style = MaterialTheme.typography.bodySmall, color = TextMuted)
            }
        }
    }
}

@Composable
fun SendNotificationDialog(isSending: Boolean, onDismiss: () -> Unit, onSend: (String, String) -> Unit) {
    var title by remember { mutableStateOf("") }
    var body by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CardDark,
        title = { Text("Nova Notificação", color = TextPrimary) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                AgzosTextField(value = title, onValueChange = { title = it }, label = "Título", placeholder = "Título da notificação")
                AgzosTextField(
                    value = body,
                    onValueChange = { body = it },
                    label = "Mensagem",
                    placeholder = "Conteúdo da notificação...",
                    singleLine = false,
                    maxLines = 4
                )
            }
        },
        confirmButton = {
            AgzosButton(
                text = "Enviar",
                onClick = { onSend(title, body) },
                enabled = title.isNotBlank() && body.isNotBlank(),
                isLoading = isSending,
                icon = Icons.Default.Send
            )
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancelar", color = TextSecondary) }
        }
    )
}
