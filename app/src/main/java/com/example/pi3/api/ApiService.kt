package com.example.pi3.api

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET

// Modelo dos dados recebidos da API
data class TodoItem(
 val id: Int,
 val title: String,
 val completed: Boolean
)

// Interface da API
interface TodoApi {
 @GET("todos")
 suspend fun getTodos(): List<TodoItem>
}

// Cliente Retrofit (Singleton)
object RetrofitClient {

 val api: TodoApi by lazy {

  Retrofit.Builder()
   .baseUrl("https://jsonplaceholder.typicode.com/")
   .addConverterFactory(GsonConverterFactory.create())
   .build()
   .create(TodoApi::class.java)
 }
}
