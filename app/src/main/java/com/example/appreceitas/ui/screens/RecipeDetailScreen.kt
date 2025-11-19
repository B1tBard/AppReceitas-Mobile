package com.example.appreceitas.ui.screens

import android.content.Intent
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.appreceitas.data.model.Recipe
import com.example.appreceitas.viewmodel.MainViewModel
import kotlinx.coroutines.launch

// Tela de detalhes da receita
@Composable
fun RecipeDetailScreen(vm: MainViewModel, recipeId: Long, onClose: () -> Unit) {
    val scope = rememberCoroutineScope() // Coroutine para operações assíncronas
    val context = LocalContext.current  // Contexto para compartilhar a receita
    var recipe by remember { mutableStateOf<Recipe?>(null) } // Estado da receita carregada

    // Carrega a receita assim que a tela é aberta
    LaunchedEffect(recipeId) {
        recipe = vm.getRecipeById(recipeId)
    }

    recipe?.let { r ->
        Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {

            // Cabeçalho com título e botão de fechar
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(r.name, style = MaterialTheme.typography.titleLarge)
                IconButton(onClick = onClose) {
                    Icon(Icons.Default.Close, contentDescription = null)
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Foto da receita (caso exista)
            if (!r.imageUrl.isNullOrBlank()) {
                AsyncImage(
                    model = r.imageUrl,
                    contentDescription = null,
                    modifier = Modifier.fillMaxWidth().height(200.dp)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Ingredientes
            Text("Ingredientes:", style = MaterialTheme.typography.titleMedium)
            Text(r.ingredients)

            Spacer(modifier = Modifier.height(8.dp))

            // Modo de preparo
            Text("Modo de preparo:", style = MaterialTheme.typography.titleMedium)
            Text(r.instructions)

            Spacer(modifier = Modifier.height(16.dp))

            // Botões: Compartilhar e Excluir
            Row {
                // COMPARTILHAR
                FilledTonalButton(onClick = {
                    val shareText = "Receita: ${r.name}\n\nIngredientes:\n${r.ingredients}\n\nModo de preparo:\n${r.instructions}"

                    val shareIntent = Intent(Intent.ACTION_SEND).apply {
                        putExtra(Intent.EXTRA_TEXT, shareText)
                        type = "text/plain"
                    }
                    context.startActivity(Intent.createChooser(shareIntent, "Compartilhar receita"))
                }) {
                    Icon(Icons.Default.Share, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Compartilhar")
                }

                Spacer(modifier = Modifier.width(8.dp))

                // EXCLUIR
                Button(onClick = {
                    scope.launch {
                        vm.deleteRecipe(r) { onClose() }
                    }
                }) {
                    Icon(Icons.Default.Delete, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Excluir")
                }
            }
        }
    } ?: Box( // Caso a receita ainda esteja carregando
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        CircularProgressIndicator()
    }
}