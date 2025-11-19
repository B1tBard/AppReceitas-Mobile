package com.example.appreceitas.network


import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Query


interface RecipeApi {

    // Faz GET em:
    // https://www.themealdb.com/api/json/v1/1/search.php?s=bolo
    @GET("search.php")
    suspend fun searchByName(@Query("s") name: String): Response<MealResponse>
}
