package com.example.login_and_get_call_with_json_placeholder.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey


@Entity("contacts")
data class ContactEntity (
    @PrimaryKey(autoGenerate=true)
    val id:Int=0,
    val name:String,
    val phone:String,
    val email:String
)