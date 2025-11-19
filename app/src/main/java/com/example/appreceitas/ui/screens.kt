// Arquivo separado e totalmente comentado

package com.example.appreceitas.ui

import android.content.Intent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.appreceitas.viewmodel.MainViewModel
import kotlinx.coroutines.launch
import com.example.appreceitas.network.MealDto

/**
 * Componente reutilizável: Botão de Compartilhar
 * - Recebe um texto e abre o Intent padrão de compartilhamento
 */
@Composable
fun ShareButton(textToShare: String) {
    val context = LocalContext.current

    Button(onClick = {
        // Cria uma Intent para compartilhar texto
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            putExtra(Intent.EXTRA_TEXT, textToShare)
            type = "text/plain"
        }
        context.startActivity(Intent.createChooser(shareIntent, "Compartilhar receita"))
    }) {
        Icon(
            imageVector = Icons.Default.Share,
            contentDescription = "Compartilhar"
        )
        Spacer(Modifier.width(6.dp))
        Text("Compartilhar")
    }
}

/**
 * Tela que exibe receitas vindas da API (TheMealDB)
 * - Usuário pesquisa por um termo
 * - Lista receitas remotas
 * - Permite importar uma receita para o app local
 */
@Composable
fun RemoteRecipesScreen(vm: MainViewModel, onImport: (MealDto) -> Unit) {
    // Texto digitado pelo usuário
    var query by remember { mutableStateOf("pasta") }

    // Lista de resultados da API
    var results by remember { mutableStateOf<List<MealDto>>(emptyList()) }

    // Escopo para chamadas assíncronas
    val scope = rememberCoroutineScope()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // Campo de busca + botão
        Row {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                label = { Text("Buscar (ex: pasta, chicken)") },
                modifier = Modifier.weight(1f)
            )

            Spacer(modifier = Modifier.width(8.dp))

            Button(onClick = {
                // Chama a API ao clicar
                scope.launch {
                    results = vm.searchRemote(query)
                }
            }) {
                Text("Buscar")
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Lista de resultados remotos
        LazyColumn {
            items(results) { m ->
                ElevatedCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 6.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Miniatura da imagem
                        if (!m.strMealThumb.isNullOrBlank()) {
                            AsyncImage(
                                model = m.strMealThumb,
                                contentDescription = null,
                                modifier = Modifier.size(56.dp)
                            )
                        }

                        Spacer(modifier = Modifier.width(8.dp))

                        // Nome do prato
                        Column(modifier = Modifier.weight(1f)) {
                            Text(m.strMeal ?: "")
                        }

                        // Botão para importar receita
                        Button(onClick = {
                            scope.launch {
                                vm.addRecipe(
                                    com.example.appreceitas.data.model.Recipe(
                                        name = m.strMeal ?: "Sem nome",
                                        ingredients = "Importado da API",
                                        instructions = m.strInstructions ?: "",
                                        imageUrl = m.strMealThumb
                                    )
                                )
                            }
                        }) {
                            Text("Importar")
                        }
                    }
                }
            }
        }
    }
}