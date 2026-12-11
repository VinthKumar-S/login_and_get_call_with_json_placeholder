package com.example.login_and_get_call_with_json_placeholder.models

data class CreateNewPost (
    val title:String,
    val body:String,
    val userId:Int = 1
)