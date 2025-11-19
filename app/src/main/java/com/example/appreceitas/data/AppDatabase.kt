package com.example.appreceitas.data


import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.appreceitas.data.dao.CategoryDao
import com.example.appreceitas.data.dao.RecipeDao
import com.example.appreceitas.data.model.Category
import com.example.appreceitas.data.model.Recipe


@Database(
    entities = [Recipe::class, Category::class], // Tabelas do banco
    version = 1                                  // Versão do schema
)
abstract class AppDatabase : RoomDatabase() {

    // Room gera automaticamente a implementação dessas interfaces.
    abstract fun recipeDao(): RecipeDao
    abstract fun categoryDao(): CategoryDao


    companion object {

        // Instância única do banco (Singleton).
        @Volatile private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {

                // Cria o banco de dados.
                Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "catalogo_receitas_db" // Nome do arquivo do banco
                )
                    // Se mudar a versão e não criar migração → apaga tudo e recria.
                    .fallbackToDestructiveMigration()
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
