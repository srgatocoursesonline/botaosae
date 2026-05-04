package com.agzos.admin.ui.screens.templates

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
import com.agzos.admin.data.api.models.Template
import com.agzos.admin.ui.components.*
import com.agzos.admin.ui.theme.*
import com.agzos.admin.viewmodel.TemplatesViewModel

@Composable
fun TemplatesScreen(viewModel: TemplatesViewModel = hiltViewModel()) {
    val uiState by viewModel.uiState.collectAsState()
    var showCreateDialog by remember { mutableStateOf(false) }
    var editingTemplate by remember { mutableStateOf<Template?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundDark)
    ) {
        AgzosTopBar(
            title = "Templates de Atalhos",
            subtitle = "Gerencie os templates da extensão"
        )

        Column(modifier = Modifier.fillMaxSize()) {
            // Stats row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                StatCard("Total", uiState.templates.size.toString(), modifier = Modifier.weight(1f))
                StatCard("Ativos", uiState.templates.count { it.isActive }.toString(), valueColor = GreenActive, modifier = Modifier.weight(1f))
                StatCard("Inativos", uiState.templates.count { !it.isActive }.toString(), valueColor = TextSecondary, modifier = Modifier.weight(1f))
            }

            Row(
                modifier = Modifier.padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = { viewModel.loadTemplates() },
                    shape = RoundedCornerShape(8.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, BorderColor),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = TextSecondary)
                ) {
                    Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Atualizar")
                }
                AgzosButton(
                    text = "Novo Template",
                    onClick = { showCreateDialog = true },
                    icon = Icons.Default.Add
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            if (uiState.isLoading) {
                Box(Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = PurplePrimary)
                }
            } else if (uiState.templates.isEmpty()) {
                EmptyState("Nenhum template encontrado", Icons.Default.Description)
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(uiState.templates, key = { it.id }) { template ->
                        TemplateCard(
                            template = template,
                            onEdit = { editingTemplate = template },
                            onDelete = { viewModel.deleteTemplate(template.id) }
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
        TemplateDialog(
            onDismiss = { showCreateDialog = false },
            onConfirm = { label, icon, category, prompt, order, isActive ->
                viewModel.createTemplate(label, icon, category, prompt, order, isActive)
                showCreateDialog = false
            }
        )
    }

    editingTemplate?.let { template ->
        TemplateDialog(
            template = template,
            onDismiss = { editingTemplate = null },
            onConfirm = { label, icon, category, prompt, order, isActive ->
                viewModel.updateTemplate(template.id, label, icon, category, prompt, order, isActive)
                editingTemplate = null
            }
        )
    }
}

@Composable
fun TemplateCard(
    template: Template,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    var showDeleteConfirm by remember { mutableStateOf(false) }

    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = CardDark),
        border = androidx.compose.foundation.BorderStroke(1.dp, BorderColor)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconCircle(Icons.Default.Description)
                    Spacer(Modifier.width(10.dp))
                    Column {
                        Text(template.label, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                        Text(template.category, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                    }
                }
                StatusBadge(template.isActive)
            }

            if (template.prompt.isNotBlank()) {
                Spacer(Modifier.height(8.dp))
                Text(
                    template.prompt.take(100) + if (template.prompt.length > 100) "…" else "",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextMuted
                )
            }

            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "Ordem: ${template.displayOrder}",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextMuted
                )
                Row {
                    IconButton(onClick = onEdit, modifier = Modifier.size(32.dp)) {
                        Icon(Icons.Default.Edit, contentDescription = "Editar", tint = TextSecondary, modifier = Modifier.size(18.dp))
                    }
                    IconButton(onClick = { showDeleteConfirm = true }, modifier = Modifier.size(32.dp)) {
                        Icon(Icons.Default.Delete, contentDescription = "Excluir", tint = RedError, modifier = Modifier.size(18.dp))
                    }
                }
            }
        }
    }

    if (showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            containerColor = CardDark,
            title = { Text("Excluir template?", color = TextPrimary) },
            text = { Text("Tem certeza que deseja excluir \"${template.label}\"?", color = TextSecondary) },
            confirmButton = {
                Button(
                    onClick = { onDelete(); showDeleteConfirm = false },
                    colors = ButtonDefaults.buttonColors(containerColor = RedError)
                ) { Text("Excluir") }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) { Text("Cancelar", color = TextSecondary) }
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TemplateDialog(
    template: Template? = null,
    onDismiss: () -> Unit,
    onConfirm: (String, String, String, String, Int, Boolean) -> Unit
) {
    val isEdit = template != null
    var label by remember { mutableStateOf(template?.label ?: "") }
    var icon by remember { mutableStateOf(template?.icon ?: "Caixa") }
    var category by remember { mutableStateOf(template?.category ?: "general") }
    var prompt by remember { mutableStateOf(template?.prompt ?: "") }
    var order by remember { mutableStateOf(template?.displayOrder?.toString() ?: "0") }
    var isActive by remember { mutableStateOf(template?.isActive ?: true) }

    val categories = listOf("general", "bugs", "design", "seo", "performance", "refactor", "docs")

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CardDark,
        title = {
            Text(if (isEdit) "Editar Template" else "Novo Template", color = TextPrimary)
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                AgzosTextField(value = label, onValueChange = { label = it }, label = "Label", placeholder = "Ex: Bugs, Refatorar, SEO...")
                AgzosTextField(value = icon, onValueChange = { icon = it }, label = "Ícone", placeholder = "Caixa")

                // Category dropdown
                var expanded by remember { mutableStateOf(false) }
                ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { expanded = it }) {
                    OutlinedTextField(
                        value = category,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Categoria", color = TextSecondary) },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                        modifier = Modifier.fillMaxWidth().menuAnchor(),
                        shape = RoundedCornerShape(8.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary,
                            focusedBorderColor = PurplePrimary,
                            unfocusedBorderColor = BorderColor,
                            focusedContainerColor = SurfaceVariantDark,
                            unfocusedContainerColor = SurfaceVariantDark
                        )
                    )
                    ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }, containerColor = SurfaceDark) {
                        categories.forEach { cat ->
                            DropdownMenuItem(
                                text = { Text(cat, color = TextPrimary) },
                                onClick = { category = cat; expanded = false }
                            )
                        }
                    }
                }

                AgzosTextField(value = order, onValueChange = { order = it.filter(Char::isDigit) }, label = "Ordem de Exibição")
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(
                        checked = isActive,
                        onCheckedChange = { isActive = it },
                        colors = CheckboxDefaults.colors(checkedColor = PurplePrimary)
                    )
                    Text("Template ativo", color = TextPrimary)
                }
                AgzosTextField(
                    value = prompt,
                    onValueChange = { prompt = it },
                    label = "Prompt",
                    placeholder = "Digite o prompt completo...",
                    singleLine = false,
                    maxLines = 5
                )
            }
        },
        confirmButton = {
            AgzosButton(
                text = if (isEdit) "Salvar" else "Criar Template",
                onClick = {
                    onConfirm(label, icon, category, prompt, order.toIntOrNull() ?: 0, isActive)
                },
                enabled = label.isNotBlank()
            )
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancelar", color = TextSecondary) }
        }
    )
}
