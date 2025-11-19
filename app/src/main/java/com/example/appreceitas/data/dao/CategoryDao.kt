package com.example.appreceitas.data.dao


import androidx.room.*
import com.example.appreceitas.data.model.Category
import kotlinx.coroutines.flow.Flow


@Dao
interface CategoryDao {

    // Retorna todas as categorias ordenadas pelo nome.
    // Flow permite que a tela observe alterações automaticamente.
    @Query("SELECT * FROM categories ORDER BY name")
    fun getAll(): Flow<List<Category>>

    // Insere uma nova categoria.
    // IGNORE evita erro caso já exista uma com mesmo ID — a antiga é mantida.
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(category: Category): Long

    // Atualiza uma categoria existente.
    @Update
    suspend fun update(category: Category)

    // Remove a categoria do banco.
    @Delete
    suspend fun delete(category: Category)
}