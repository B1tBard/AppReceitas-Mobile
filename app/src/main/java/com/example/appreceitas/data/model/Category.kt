package com.example.appreceitas.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey


@Entity(tableName = "categories")
data class Category(
    // ID único da categoria, gerado automaticamente pelo banco.
    @PrimaryKey(autoGenerate = true) val id: Long = 0,

    // Nome da categoria (ex: Bolos, Massas, Carnes)
    val name: String
)

