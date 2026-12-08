package com.example.login_and_get_call_with_json_placeholder.data.remote

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object RetrofitClient {
    private const val BASE_URL = "https://jsonplaceholder.typicode.com"

    val api: JsonPlaceHolderApiClass by lazy {
        Retrofit.Builder().baseUrl(BASE_URL).addConverterFactory(GsonConverterFactory.create())
            .build().create(JsonPlaceHolderApiClass::class.java)
    }
}