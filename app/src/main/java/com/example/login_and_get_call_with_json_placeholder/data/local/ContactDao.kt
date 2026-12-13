package com.example.login_and_get_call_with_json_placeholder.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface ContactDao {
    @Query("SELECT * FROM contacts ORDER BY name ASC")
    fun getContacts():Flow<List<ContactEntity>>

    @Insert
    suspend fun addContact(entity: ContactEntity)

    @Delete
    suspend fun deleteContact(entity: ContactEntity)
}