// MainViewModel.kt — Comentado

package com.example.appreceitas.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.appreceitas.data.model.Category
import com.example.appreceitas.data.model.Recipe
import com.example.appreceitas.repository.Repository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

// ViewModel principal que gerencia receitas, categorias e filtros
class MainViewModel(private val repo: Repository) : ViewModel() {

    // Fluxo contendo a lista de receitas vinda do banco
    val recipes = repo.getAllRecipes()
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    // Fluxo contendo a lista de categorias
    val categories = repo.getAllCategories()
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    // Estado que guarda qual categoria está selecionada no filtro
    private val _selectedCategory = MutableStateFlow<String?>(null)
    val selectedCategory: StateFlow<String?> = _selectedCategory

    fun selectCategory(name: String?) {
        _selectedCategory.value = name
    }

    // Estado para o texto de busca digitado pelo usuário
    private val _searchText = MutableStateFlow("")
    val searchText: StateFlow<String> = _searchText

    fun setSearchText(text: String) {
        _searchText.value = text
    }

    // CRUD de Receitas

    // Adicionar receita
    fun addRecipe(recipe: Recipe, onDone: (() -> Unit)? = null) = viewModelScope.launch {
        repo.insertRecipe(recipe)
        onDone?.invoke() // Chama callback se existir
    }

    // Atualizar receita
    fun updateRecipe(recipe: Recipe, onDone: (() -> Unit)? = null) = viewModelScope.launch {
        repo.updateRecipe(recipe)
        onDone?.invoke()
    }

    // Deletar receita
    fun deleteRecipe(recipe: Recipe, onDone: (() -> Unit)? = null) = viewModelScope.launch {
        repo.deleteRecipe(recipe)
        onDone?.invoke()
    }

    // CRUD de Categorias

    fun addCategory(name: String, onDone: (() -> Unit)? = null) = viewModelScope.launch {
        repo.addCategory(Category(name = name))
        onDone?.invoke()
    }

    fun updateCategory(category: Category, onDone: (() -> Unit)? = null) = viewModelScope.launch {
        repo.updateCategory(category)
        onDone?.invoke()
    }

    fun deleteCategory(category: Category, onDone: (() -> Unit)? = null) = viewModelScope.launch {
        repo.deleteCategory(category)
        onDone?.invoke()
    }

    // Obter receita específica pelo ID
    suspend fun getRecipeById(id: Long) = repo.getRecipe(id)

    // Buscar receitas na API
    suspend fun searchRemote(name: String) = repo.searchRemoteRecipes(name)
}

// Factory para criar o ViewModel com o repositório
class MainViewModelFactory(private val context: Context) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        @Suppress("UNCHECKED_CAST")
        return MainViewModel(Repository(context)) as T
    }
}