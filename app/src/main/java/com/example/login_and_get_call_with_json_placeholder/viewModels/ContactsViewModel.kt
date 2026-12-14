package com.example.login_and_get_call_with_json_placeholder.viewModels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.login_and_get_call_with_json_placeholder.data.local.ContactDao
import com.example.login_and_get_call_with_json_placeholder.data.local.ContactEntity
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class ContactsViewModel(
  private val contactDao: ContactDao
):ViewModel() {

    val contactsList:StateFlow<List<ContactEntity>> = contactDao.getContacts().stateIn(
        scope = viewModelScope,
        initialValue = emptyList(),
        started = SharingStarted.WhileSubscribed(5000)
    )

    fun addContacts(
        name:String,
        phone:String,
        email:String,
    ){
        viewModelScope.launch {
            contactDao.addContact(
                ContactEntity(
                    name = name,
                    phone = phone,
                    email = email
                )
            )
        }
    }
}

class ContactViewModelFactory(
    private val contactDao: ContactDao
):ViewModelProvider.Factory{

    // check return the dao with view model
    override fun<T :ViewModel> create(modelClass:Class<T>):T{
        if(modelClass.isAssignableFrom(ContactsViewModel::class.java)){
            @Suppress("UNCHECKED_CAST")
                return ContactsViewModel(contactDao) as T
        }
        throw IllegalArgumentException("UNKNOWN View Model")
    }
}