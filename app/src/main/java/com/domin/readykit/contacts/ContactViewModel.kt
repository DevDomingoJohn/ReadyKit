package com.domin.readykit.contacts

import androidx.lifecycle.LiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.asLiveData
import androidx.lifecycle.viewModelScope
import com.domin.readykit.core.ContactRepository
import com.domin.readykit.core.database.ContactsEntity
import kotlinx.coroutines.launch

class ContactViewModel(private val repository: ContactRepository) : ViewModel() {
    val contacts: LiveData<List<ContactsEntity>> = repository.getAllContacts().asLiveData()

    fun addContact(name: String, phoneNumber: String, relationship: String?, icon: String, isImportant: Boolean) {
        viewModelScope.launch {
            repository.insert(
                ContactsEntity(
                    name = name,
                    phoneNumber = phoneNumber,
                    relationship = relationship,
                    icon = icon,
                    isImportant = isImportant
                )
            )
        }
    }

    fun deleteContact(contact: ContactsEntity) {
        viewModelScope.launch {
            repository.delete(contact)
        }
    }
    
    fun updateContact(contact: ContactsEntity) {
        viewModelScope.launch {
            repository.update(contact)
        }
    }
}
