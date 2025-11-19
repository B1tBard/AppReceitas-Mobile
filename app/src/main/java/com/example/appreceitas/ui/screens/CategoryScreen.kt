package com.example.appreceitas.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.appreceitas.viewmodel.MainViewModel

@Composable
fun CategoryScreen(vm: MainViewModel, onDone: () -> Unit) {

    // Fluxo de categorias vindo da ViewModel (Flow → State)
    val categories by vm.categories.collectAsState()

    // Novo nome para adicionar categoria
    var newName by rememberSaveable { mutableStateOf("") }

    // Texto digitado no filtro
    var filterText by rememberSaveable { mutableStateOf("") }

    // Aplica filtro de texto
    val filteredCategories = categories.filter {
        it.name.contains(filterText, ignoreCase = true)
    }

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp)
    ) {

        // Título + botão Voltar
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("Categorias", style = MaterialTheme.typography.titleLarge)
            OutlinedButton(onClick = onDone) { Text("Voltar") }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // ➕ Área para adicionar categoria
        Row(verticalAlignment = Alignment.CenterVertically) {

            OutlinedTextField(
                value = newName,
                onValueChange = { newName = it },
                label = { Text("Nova categoria") },
                modifier = Modifier.weight(1f)
            )

            Spacer(modifier = Modifier.width(8.dp))

            FilledTonalButton(onClick = {
                if (newName.isNotBlank()) {
                    vm.addCategory(newName.trim()) { newName = "" }
                }
            }) {
                Text("Adicionar")
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // 🔍 Campo para filtrar categorias
        OutlinedTextField(
            value = filterText,
            onValueChange = { filterText = it },
            label = { Text("Filtrar categorias") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(12.dp))

        // 📋 Lista das categorias
        LazyColumn {
            items(filteredCategories, key = { it.id }) { c ->

                // Estado para alternar edição
                var isEditing by rememberSaveable(c.id) { mutableStateOf(false) }
                var editedName by rememberSaveable(c.id) { mutableStateOf(c.name) }

                ElevatedCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 6.dp)
                        // Selecionar categoria ao clicar
                        .clickable(enabled = !isEditing) {
                            vm.selectCategory(c.name)
                            onDone()
                        }
                ) {

                    Row(
                        modifier = Modifier.padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {

                        if (isEditing) {
                            // Campo de edição
                            OutlinedTextField(
                                value = editedName,
                                onValueChange = { editedName = it },
                                modifier = Modifier.weight(1f)
                            )
                        } else {
                            Text(c.name, modifier = Modifier.weight(1f))
                        }

                        Row {

                            if (isEditing) {
                                // ✔ Salvar edição
                                IconButton(onClick = {
                                    if (editedName.isNotBlank()) {
                                        vm.updateCategory(c.copy(name = editedName.trim()))
                                        isEditing = false
                                    }
                                }) {
                                    Icon(Icons.Default.Check, "Salvar edição")
                                }

                            } else {
                                // ✏️ Entrar no modo edição
                                IconButton(onClick = {
                                    editedName = c.name
                                    isEditing = true
                                }) {
                                    Icon(Icons.Default.Edit, "Editar")
                                }
                            }

                            // 🗑 Excluir categoria
                            IconButton(onClick = { vm.deleteCategory(c) }) {
                                Icon(Icons.Default.Delete, "Excluir")
                            }
                        }
                    }
                }
            }
        }
    }
}
