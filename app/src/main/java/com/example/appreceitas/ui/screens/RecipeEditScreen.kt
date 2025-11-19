package com.example.appreceitas.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.appreceitas.data.model.Recipe
import com.example.appreceitas.viewmodel.MainViewModel
import kotlinx.coroutines.launch

// Tela para criar ou editar uma receita
@Composable
fun RecipeEditScreen(vm: MainViewModel, recipeId: Long?, onDone: () -> Unit) {
    val scope = rememberCoroutineScope()

    // Estados persistentes mesmo após mudança de orientação
    var name by rememberSaveable { mutableStateOf("") }
    var ingredients by rememberSaveable { mutableStateOf("") }
    var instructions by rememberSaveable { mutableStateOf("") }
    var imageUrl by rememberSaveable { mutableStateOf("") }

    // Carrega dados da receita caso seja edição
    LaunchedEffect(recipeId) {
        if (recipeId != null) {
            val recipe = vm.getRecipeById(recipeId)
            recipe?.let {
                name = it.name
                ingredients = it.ingredients
                instructions = it.instructions
                imageUrl = it.imageUrl ?: ""
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // Campo para nome da receita
        OutlinedTextField(
            value = name,
            onValueChange = { name = it },
            label = { Text("Nome") },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(8.dp))

        // Campo para ingredientes
        OutlinedTextField(
            value = ingredients,
            onValueChange = { ingredients = it },
            label = { Text("Ingredientes") },
            modifier = Modifier.fillMaxWidth(),
            maxLines = 5
        )
        Spacer(modifier = Modifier.height(8.dp))

        // Campo para modo de preparo
        OutlinedTextField(
            value = instructions,
            onValueChange = { instructions = it },
            label = { Text("Modo de preparo") },
            modifier = Modifier.fillMaxWidth(),
            maxLines = 8
        )
        Spacer(modifier = Modifier.height(8.dp))

        // Campo para URL da imagem
        OutlinedTextField(
            value = imageUrl,
            onValueChange = { imageUrl = it },
            label = { Text("URL da imagem") },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(12.dp))

        Row {
            // Botão para salvar ou atualizar receita
            FilledTonalButton(
                onClick = {
                    val recipe = Recipe(
                        id = recipeId ?: 0,
                        name = name,
                        ingredients = ingredients,
                        instructions = instructions,
                        imageUrl = imageUrl
                    )
                    if (recipeId == null) vm.addRecipe(recipe) { onDone() }
                    else vm.updateRecipe(recipe) { onDone() }
                },
                enabled = name.isNotBlank() // Evita salvar sem nome
            ) {
                Text(if (recipeId == null) "Salvar" else "Atualizar")
            }
            Spacer(modifier = Modifier.width(8.dp))

            // Botão de cancelar
            OutlinedButton(onClick = onDone) {
                Text("Cancelar")
            }
        }
    }
}