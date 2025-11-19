package com.example.appreceitas.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.appreceitas.data.model.Recipe
import com.example.appreceitas.viewmodel.MainViewModel

// ===================================================================
//  TELA DE LISTAGEM DE RECEITAS — COMENTADA
// ===================================================================
@Composable
fun RecipeListScreen(
    vm: MainViewModel,
    onAdd: () -> Unit,              // Abre tela para adicionar receita
    onOpen: (Long) -> Unit,         // Abre tela de detalhes
    onOpenCategories: () -> Unit,   // Abre telas de categorias
    onOpenRemote: () -> Unit,       // Abre receitas da API
    onEdit: (Long) -> Unit          // Abre tela de edição
) {
    // Coleta estados do ViewModel
    val recipes by vm.recipes.collectAsState()
    val searchText by vm.searchText.collectAsState()
    val selectedCategory by vm.selectedCategory.collectAsState()

    // FILTRO FINAL DA LISTA
    // Filtra por texto e categoria
    val filtered = recipes.filter { r ->
        (searchText.isBlank() || r.name.contains(searchText, ignoreCase = true)) &&
        (selectedCategory == null || r.name == selectedCategory)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(12.dp)
    ) {

        // -------------------------------------------------------------
        //  CABEÇALHO
        // -------------------------------------------------------------
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Receitas (${filtered.size})", // Mostra total filtrado
                style = MaterialTheme.typography.titleLarge
            )

            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onOpenRemote) {
                    Icon(Icons.Default.Cloud, "Receitas da API")
                }
                IconButton(onClick = onOpenCategories) {
                    Icon(Icons.Default.List, "Categorias")
                }
                FloatingActionButton(onClick = onAdd) {
                    Icon(Icons.Default.Add, "Adicionar")
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // -------------------------------------------------------------
        //  CAMPO DE BUSCA
        // -------------------------------------------------------------
        OutlinedTextField(
            value = searchText,
            onValueChange = { vm.setSearchText(it) },
            label = { Text("Buscar receita (ex: bolo)") },
            modifier = Modifier.fillMaxWidth(),
            leadingIcon = { Icon(Icons.Default.Search, null) }
        )

        // Indicação de categoria filtrada
        if (selectedCategory != null) {
            Text(
                "Filtrando categoria: $selectedCategory",
                modifier = Modifier.padding(top = 8.dp),
                color = MaterialTheme.colorScheme.primary
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        // -------------------------------------------------------------
        //  LISTA OU MENSAGEM DE VAZIO
        // -------------------------------------------------------------
        if (filtered.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) { Text("Nenhuma receita encontrada.") }
        } else {
            LazyColumn {
                items(filtered) { r ->
                    RecipeCard(
                        r = r,
                        onOpen = { onOpen(r.id) },   // Abre detalhes
                        onDelete = { vm.deleteRecipe(r) {} },
                        onEdit = { onEdit(r.id) }
                    )
                }
            }
        }
    }
}

// ===================================================================
//  CARD INDIVIDUAL DE RECEITA
// ===================================================================
@Composable
fun RecipeCard(
    r: Recipe,
    onOpen: () -> Unit,  // Abrir detalhes
    onDelete: () -> Unit, // Apagar receita
    onEdit: () -> Unit    // Editar receita
) {
    ElevatedCard(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp)
            .clickable { onOpen() } // Clique no card abre detalhes
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {

            // Exibe imagem se existir
            if (!r.imageUrl.isNullOrBlank()) {
                AsyncImage(
                    model = r.imageUrl,
                    contentDescription = null,
                    modifier = Modifier.size(64.dp)
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            // Nome + Ingredientes resumidos
            Column(modifier = Modifier.weight(1f)) {
                Text(r.name, style = MaterialTheme.typography.titleMedium)
                Text(r.ingredients.take(80)) // apenas começo
            }

            // Botão Editar
            IconButton(onClick = onEdit) {
                Icon(Icons.Default.Edit, "Editar")
            }

            // Botão Excluir
            IconButton(onClick = onDelete) {
                Icon(Icons.Default.Delete, "Excluir")
            }
        }
    }
}