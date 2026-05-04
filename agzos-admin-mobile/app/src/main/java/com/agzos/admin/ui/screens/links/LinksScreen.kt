package com.agzos.admin.ui.screens.links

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
import com.agzos.admin.data.api.models.LinkCategory
import com.agzos.admin.data.api.models.UsefulLink
import com.agzos.admin.ui.components.*
import com.agzos.admin.ui.theme.*
import com.agzos.admin.viewmodel.LinksViewModel

@Composable
fun LinksScreen(viewModel: LinksViewModel = hiltViewModel()) {
    val uiState by viewModel.uiState.collectAsState()
    var showCreateCategoryDialog by remember { mutableStateOf(false) }
    var selectedCategoryId by remember { mutableStateOf<String?>(null) }
    var showAddLinkDialog by remember { mutableStateOf(false) }

    val selectedCategory = uiState.categories.find { it.id == selectedCategoryId }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundDark)
    ) {
        AgzosTopBar(
            title = "Links Úteis",
            subtitle = "Categorias e links exibidos na extensão"
        )

        Column(modifier = Modifier.fillMaxSize()) {
            // Stats
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                StatCard("Categorias", uiState.categories.size.toString(), modifier = Modifier.weight(1f))
                StatCard("Links totais", uiState.categories.sumOf { it.linksCount }.toString(), valueColor = StatBlue, modifier = Modifier.weight(1f))
                StatCard("Cat. ativas", uiState.categories.count { it.isActive }.toString(), valueColor = GreenActive, modifier = Modifier.weight(1f))
            }

            Row(
                modifier = Modifier.padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = { viewModel.loadCategories() },
                    shape = RoundedCornerShape(8.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, BorderColor),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = TextSecondary)
                ) {
                    Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Atualizar")
                }
                AgzosButton(
                    text = "Nova Categoria",
                    onClick = { showCreateCategoryDialog = true },
                    icon = Icons.Default.Add
                )
            }

            Spacer(Modifier.height(8.dp))

            if (uiState.isLoading) {
                Box(Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = PurplePrimary)
                }
            } else if (uiState.categories.isEmpty()) {
                EmptyState("Nenhuma categoria encontrada", Icons.Default.Link)
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(uiState.categories, key = { it.id }) { category ->
                        LinkCategoryCard(
                            category = category,
                            isExpanded = selectedCategoryId == category.id,
                            links = if (selectedCategoryId == category.id) uiState.selectedCategoryLinks else emptyList(),
                            onExpand = {
                                if (selectedCategoryId == category.id) {
                                    selectedCategoryId = null
                                } else {
                                    selectedCategoryId = category.id
                                    viewModel.loadCategoryLinks(category.id)
                                }
                            },
                            onDelete = { viewModel.deleteCategory(category.id) },
                            onAddLink = {
                                selectedCategoryId = category.id
                                showAddLinkDialog = true
                            },
                            onDeleteLink = { linkId -> viewModel.deleteLink(linkId) }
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

    if (showCreateCategoryDialog) {
        CreateCategoryDialog(
            onDismiss = { showCreateCategoryDialog = false },
            onConfirm = { title, description, icon, order, isActive ->
                viewModel.createCategory(title, description, icon, order, isActive)
                showCreateCategoryDialog = false
            }
        )
    }

    if (showAddLinkDialog && selectedCategoryId != null) {
        AddLinkDialog(
            categoryName = selectedCategory?.title ?: "",
            onDismiss = { showAddLinkDialog = false },
            onConfirm = { title, url, description ->
                viewModel.createLink(title, url, description, selectedCategoryId!!, 0)
                showAddLinkDialog = false
            }
        )
    }
}

@Composable
fun LinkCategoryCard(
    category: LinkCategory,
    isExpanded: Boolean,
    links: List<UsefulLink>,
    onExpand: () -> Unit,
    onDelete: () -> Unit,
    onAddLink: () -> Unit,
    onDeleteLink: (String) -> Unit
) {
    var showDeleteConfirm by remember { mutableStateOf(false) }

    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = CardDark),
        border = androidx.compose.foundation.BorderStroke(
            1.dp,
            if (isExpanded) PurplePrimary.copy(alpha = 0.5f) else BorderColor
        )
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconCircle(Icons.Default.Category)
                Spacer(Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(category.title, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                        Spacer(Modifier.width(8.dp))
                        StatusBadge(category.isActive)
                    }
                    if (category.description.isNotBlank()) {
                        Text(category.description, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                    }
                    Text(
                        "${category.linksCount} links · ordem ${category.displayOrder}",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextMuted
                    )
                }
            }

            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                    onClick = onExpand,
                    shape = RoundedCornerShape(6.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, BorderColor),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = TextSecondary)
                ) {
                    Icon(Icons.Default.Link, contentDescription = null, modifier = Modifier.size(14.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Links", style = MaterialTheme.typography.labelMedium)
                }
                IconButton(onClick = onAddLink, modifier = Modifier.size(32.dp)) {
                    Icon(Icons.Default.AddLink, contentDescription = "Adicionar link", tint = PurpleLight, modifier = Modifier.size(18.dp))
                }
                IconButton(onClick = { showDeleteConfirm = true }, modifier = Modifier.size(32.dp)) {
                    Icon(Icons.Default.Delete, contentDescription = "Excluir", tint = RedError, modifier = Modifier.size(18.dp))
                }
            }

            if (isExpanded) {
                Spacer(Modifier.height(8.dp))
                HorizontalDivider(color = BorderColor)
                Spacer(Modifier.height(8.dp))

                if (links.isEmpty()) {
                    Text("Nenhum link nessa categoria", style = MaterialTheme.typography.bodySmall, color = TextMuted)
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        links.forEach { link ->
                            LinkRow(link = link, onDelete = { onDeleteLink(link.id) })
                        }
                    }
                }
            }
        }
    }

    if (showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            containerColor = CardDark,
            title = { Text("Excluir categoria?", color = TextPrimary) },
            text = { Text("Excluir \"${category.title}\" e todos seus links?", color = TextSecondary) },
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
fun LinkRow(link: UsefulLink, onDelete: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(Icons.Default.OpenInNew, contentDescription = null, tint = PurpleLight, modifier = Modifier.size(14.dp))
        Spacer(Modifier.width(8.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(link.title, style = MaterialTheme.typography.bodyMedium, color = TextPrimary)
            Text(link.url, style = MaterialTheme.typography.bodySmall, color = TextMuted, maxLines = 1)
        }
        IconButton(onClick = onDelete, modifier = Modifier.size(28.dp)) {
            Icon(Icons.Default.Delete, contentDescription = null, tint = RedError, modifier = Modifier.size(14.dp))
        }
    }
}

@Composable
fun CreateCategoryDialog(
    onDismiss: () -> Unit,
    onConfirm: (String, String, String, Int, Boolean) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var icon by remember { mutableStateOf("Caixa") }
    var order by remember { mutableStateOf("0") }
    var isActive by remember { mutableStateOf(true) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CardDark,
        title = { Text("Nova Categoria", color = TextPrimary) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                AgzosTextField(value = icon, onValueChange = { icon = it }, label = "Ícone", placeholder = "Caixa")
                AgzosTextField(value = title, onValueChange = { title = it }, label = "Título", placeholder = "Ex: Agzos, Design, Dev")
                AgzosTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = "Descrição",
                    placeholder = "Texto curto exibido no card da categoria",
                    singleLine = false,
                    maxLines = 3
                )
                AgzosTextField(value = order, onValueChange = { order = it.filter(Char::isDigit) }, label = "Ordem de exibição")
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(
                        checked = isActive,
                        onCheckedChange = { isActive = it },
                        colors = CheckboxDefaults.colors(checkedColor = PurplePrimary)
                    )
                    Text("Categoria ativa", color = TextPrimary)
                }
            }
        },
        confirmButton = {
            AgzosButton(
                text = "Criar categoria",
                onClick = { onConfirm(title, description, icon, order.toIntOrNull() ?: 0, isActive) },
                enabled = title.isNotBlank()
            )
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancelar", color = TextSecondary) }
        }
    )
}

@Composable
fun AddLinkDialog(
    categoryName: String,
    onDismiss: () -> Unit,
    onConfirm: (String, String, String?) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var url by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CardDark,
        title = { Text("Adicionar Link", color = TextPrimary) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                if (categoryName.isNotBlank()) {
                    Text("Categoria: $categoryName", style = MaterialTheme.typography.bodySmall, color = PurpleLight)
                }
                AgzosTextField(value = title, onValueChange = { title = it }, label = "Título", placeholder = "Nome do link")
                AgzosTextField(value = url, onValueChange = { url = it }, label = "URL", placeholder = "https://...")
                AgzosTextField(value = description, onValueChange = { description = it }, label = "Descrição (opcional)", placeholder = "Descrição curta")
            }
        },
        confirmButton = {
            AgzosButton(
                text = "Adicionar",
                onClick = { onConfirm(title, url, description.ifBlank { null }) },
                enabled = title.isNotBlank() && url.isNotBlank(),
                icon = Icons.Default.Add
            )
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancelar", color = TextSecondary) }
        }
    )
}
