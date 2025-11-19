package com.example.appreceitas.repository


import android.content.Context
import com.example.appreceitas.data.AppDatabase
import com.example.appreceitas.data.model.Category
import com.example.appreceitas.data.model.Recipe
import com.example.appreceitas.network.MealDto
import com.example.appreceitas.network.MealResponse
import com.example.appreceitas.network.RecipeApi
import kotlinx.coroutines.flow.Flow
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory


class Repository(context: Context) {

    // Instância do banco Room
    private val db = AppDatabase.getInstance(context)

    // DAOs
    private val recipeDao = db.recipeDao()
    private val categoryDao = db.categoryDao()


    // ================================
    //  FUNÇÕES PARA ROOM (LOCAL)
    // ================================

    // Lista todas as receitas e retorna um Flow
    fun getAllRecipes(): Flow<List<Recipe>> = recipeDao.getAll()

    // Busca uma receita específica
    suspend fun getRecipe(id: Long): Recipe? = recipeDao.getById(id)

    // Insere receita e retorna o ID gerado
    suspend fun insertRecipe(recipe: Recipe): Long = recipeDao.insert(recipe)

    // Atualiza receita
    suspend fun updateRecipe(recipe: Recipe) = recipeDao.update(recipe)

    // Exclui receita
    suspend fun deleteRecipe(recipe: Recipe) = recipeDao.delete(recipe)


    // ----- Categorias -----

    fun getAllCategories(): Flow<List<Category>> = categoryDao.getAll()

    suspend fun addCategory(category: Category): Long = categoryDao.insert(category)

    suspend fun updateCategory(category: Category) = categoryDao.update(category)

    suspend fun deleteCategory(category: Category) = categoryDao.delete(category)



    // ================================
    //   FUNÇÕES PARA RETROFIT (API)
    // ================================

    // Instância do Retrofit criada só quando usada (lazy)
    private val api: RecipeApi by lazy {
        Retrofit.Builder()
            .baseUrl("https://www.themealdb.com/api/json/v1/1/") // Base da API
            .addConverterFactory(GsonConverterFactory.create())   // Converte JSON → Kotlin
            .build()
            .create(RecipeApi::class.java)
    }

    // Busca receitas no servidor da TheMealDB
    suspend fun searchRemoteRecipes(name: String): List<MealDto> {
        val resp = api.searchByName(name)

        // Se resposta OK → retorna lista de refeições
        if (resp.isSuccessful) {
            return resp.body()?.meals ?: emptyList()
        }

        // Se falhar → retorna lista vazia
        return emptyList()
    }
}
