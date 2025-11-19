package com.example.appreceitas.network


import com.google.gson.annotations.SerializedName


data class MealResponse(
    // A API retorna {"meals": [...]}
    @SerializedName("meals") val meals: List<MealDto>?
)

// Modelo de cada refeição retornada pela API.
data class MealDto(
    @SerializedName("idMeal") val idMeal: String?,
    @SerializedName("strMeal") val strMeal: String?,               // Nome do prato
    @SerializedName("strInstructions") val strInstructions: String?, // Modo de preparo
    @SerializedName("strMealThumb") val strMealThumb: String?       // URL da imagem
)
