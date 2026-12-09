package com.example.login_and_get_call_with_json_placeholder.data.remote

import com.example.login_and_get_call_with_json_placeholder.models.Posts
import retrofit2.http.GET
import retrofit2.http.Path

interface JsonPlaceHolderApiClass {
    @GET("posts")
    suspend fun getPosts():List<Posts>

    @GET("posts/{id}")
    suspend fun getPostsDetails(@Path("id") id:Int):Posts
}