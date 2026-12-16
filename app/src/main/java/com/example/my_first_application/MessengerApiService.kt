package com.example.my_first_application.data.remote

import retrofit2.http.GET

interface MessengerApiService {
    @GET("users")
    suspend fun getUsers(): List<ApiUserDto>

    @GET("posts?_limit=10")
    suspend fun getPosts(): List<ApiPostDto>
}