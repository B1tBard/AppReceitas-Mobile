package com.example.appreceitas.data.model


import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey


@Entity(
    tableName = "recipes",

    // Define relacionamento foreign key com Category.
    foreignKeys = [
        ForeignKey(
            entity = Category::class,      // Entidade pai = Category
            parentColumns = ["id"],        // Coluna da categoria
            childColumns = ["categoryId"], // Coluna na receita
            onDelete = ForeignKey.SET_NULL // Se categoria for apagada → categoryId vira null
        )
    ],
    // Cria um índice na coluna categoryId → melhora desempenho.
    indices = [Index("categoryId")]
)
data class Recipe(
    // ID único da receita, gerado automaticamente.
    @PrimaryKey(autoGenerate = true) val id: Long = 0,

    // Nome da receita (ex: Bolo de Cenoura)
    val name: String,

    // Ingredientes em texto comum.
    val ingredients: String,

    // Modo de preparo.
    val instructions: String,

    // URL da imagem (opcional).
    val imageUrl: String? = null,

    // Categoria à qual pertence (opcional).
    val categoryId: Long? = null
)
