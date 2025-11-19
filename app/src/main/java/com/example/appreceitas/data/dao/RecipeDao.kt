package com.example.appreceitas.data.dao


import androidx.room.*
import com.example.appreceitas.data.model.Recipe
import kotlinx.coroutines.flow.Flow


@Dao
interface RecipeDao {

    // Retorna todas as receitas ordenadas pelo nome.
    // Flow atualiza a UI automaticamente quando algo muda no banco.
    @Query("SELECT * FROM recipes ORDER BY name")
    fun getAll(): Flow<List<Recipe>>

    // Busca uma receita específica pelo ID.
    @Query("SELECT * FROM recipes WHERE id = :id")
    suspend fun getById(id: Long): Recipe?

    // Insere uma receita.
    // REPLACE substitui a receita caso exista um conflito (mesmo ID).
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(recipe: Recipe): Long

    // Atualiza uma receita existente.
    @Update
    suspend fun update(recipe: Recipe)

    // Exclui uma receita.
    @Delete
    suspend fun delete(recipe: Recipe)
}
