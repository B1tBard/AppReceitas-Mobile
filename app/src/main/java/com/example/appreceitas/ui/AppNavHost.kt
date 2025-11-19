// AppNavHost.kt

package com.example.appreceitas.ui

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavType
import androidx.navigation.compose.*
import androidx.navigation.navArgument
import com.example.appreceitas.viewmodel.MainViewModel
import com.example.appreceitas.ui.screens.CategoryScreen
import com.example.appreceitas.ui.screens.RecipeDetailScreen
import com.example.appreceitas.ui.screens.RecipeEditScreen
import com.example.appreceitas.ui.screens.RecipeListScreen

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppNavHost(vm: MainViewModel) {
    // Controlador de navegação
    val navController = rememberNavController()

    // Observa a tela atual
    val currentBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = currentBackStackEntry?.destination?.route

    // Define o título da AppBar conforme a tela atual
    val title = when {
        currentDestination == "list" -> "Catálogo de Receitas"
        currentDestination == "add" -> "Adicionar Receita"
        currentDestination?.startsWith("edit") == true -> "Editar Receita"
        currentDestination?.startsWith("detail") == true -> "Detalhes da Receita"
        currentDestination == "categories" -> "Categorias"
        currentDestination == "remote" -> "Receitas da API"
        else -> "App Receitas"
    }

    // Layout principal com AppBar fixa
    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text(title) },
                navigationIcon = {
                    // Exibe o botão de voltar apenas quando NÃO estiver na tela inicial
                    if (currentDestination != "list") {
                        IconButton(onClick = { navController.popBackStack() }) {
                            Icon(Icons.Default.ArrowBack, contentDescription = "Voltar")
                        }
                    }
                }
            )
        }
    ) { padding ->
        // Área onde as telas serão carregadas
        NavHost(
            navController = navController,
            startDestination = "list", // Tela inicial
            modifier = Modifier.padding(padding)
        ) {

            // Tela de lista de receitas
            composable("list") {
                RecipeListScreen(
                    vm = vm,
                    onAdd = { navController.navigate("add") },
                    onOpen = { id -> navController.navigate("detail/$id") },
                    onOpenCategories = { navController.navigate("categories") },
                    onOpenRemote = { navController.navigate("remote") },
                    onEdit = { id -> navController.navigate("edit/$id") }
                )
            }

            // Tela de adicionar receita
            composable("add") {
                RecipeEditScreen(vm = vm, recipeId = null, onDone = {
                    navController.popBackStack()
                })
            }

            // Tela de edição com argumento ID
            composable(
                "edit/{recipeId}",
                arguments = listOf(navArgument("recipeId") { type = NavType.LongType })
            ) { back ->
                val id = back.arguments?.getLong("recipeId") ?: 0L
                RecipeEditScreen(vm = vm, recipeId = id, onDone = {
                    navController.popBackStack()
                })
            }

            // Tela de detalhes com argumento ID
            composable(
                "detail/{recipeId}",
                arguments = listOf(navArgument("recipeId") { type = NavType.LongType })
            ) { back ->
                val id = back.arguments?.getLong("recipeId") ?: 0L
                RecipeDetailScreen(vm = vm, recipeId = id, onClose = {
                    navController.popBackStack()
                })
            }

            // Tela de categorias
            composable("categories") {
                CategoryScreen(vm = vm, onDone = {
                    navController.popBackStack()
                })
            }

            // Tela de receitas remotas (API)
            composable("remote") {
                RemoteRecipesScreen(vm = vm, onImport = { mealDto ->
                    // Lógica de importação pode ser implementada aqui
                })
            }
        }
    }
}