package com.example.appreceitas.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.appreceitas.network.MealDto
import com.example.appreceitas.viewmodel.MainViewModel
import kotlinx.coroutines.launch

@Composable
fun ApiRecipesScreen(vm: MainViewModel, onImport: () -> Unit) {

    // Estado do texto digitado na busca
    var query by remember { mutableStateOf("pasta") }

    // Lista de resultados vindos da API
    var results by remember { mutableStateOf<List<MealDto>>(emptyList()) }

    // Necessário para executar funções suspensas dentro da Composable
    val scope = rememberCoroutineScope()

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {

        // ⛓ Campo de busca + botão
        Row {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it }, // Atualiza texto da busca
                label = { Text("Buscar na API") },
                modifier = Modifier.weight(1f)
            )

            Spacer(modifier = Modifier.width(8.dp))

            // 🔍 Ao clicar, chama a função da ViewModel que faz a requisição HTTP
            Button(onClick = {
                scope.launch {
                    results = vm.searchRemote(query) // Carrega resultados da API
                }
            }) {
                Text("Buscar")
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // 📌 Lista dos resultados da API
        LazyColumn {
            items(results) { meal ->

                ElevatedCard(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {

                        // Foto da receita vinda da API
                        if (!meal.strMealThumb.isNullOrBlank()) {
                            AsyncImage(
                                model = meal.strMealThumb,
                                contentDescription = null,
                                modifier = Modifier.size(56.dp)
                            )
                        }

                        Spacer(modifier = Modifier.width(8.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            // Nome da receita
                            Text(meal.strMeal ?: "Sem nome")
                        }

                        // ⬇ Importa a receita para o banco local
                        Button(onClick = {
                            scope.launch {

                                // Cria uma entidade Recipe local usando os dados da API
                                vm.addRecipe(
                                    com.example.appreceitas.data.model.Recipe(
                                        name = meal.strMeal ?: "Sem nome",
                                        ingredients = "Importado da API",
                                        instructions = meal.strInstructions ?: "",
                                        imageUrl = meal.strMealThumb
                                    )
                                )

                                onImport() // Sinaliza que terminou (volta para tela anterior)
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