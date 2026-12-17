package com.example.phonebook.ui.list

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.phonebook.data.AppDatabase
import com.example.phonebook.data.Contact
import com.example.phonebook.data.ContactRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class ContactListViewModel(app: Application) : AndroidViewModel(app) {

    private val repo = ContactRepository(AppDatabase.get(app).contactDao())

    private val query = MutableStateFlow("")

    @OptIn(ExperimentalCoroutinesApi::class)
    val contacts: StateFlow<List<Contact>> = query
        .debounce(350)
        .flatMapLatest { q ->
            if (q.isBlank()) repo.observeAll()
            else repo.search(q)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun setQuery(text: String) {
        query.value = text
    }

    fun delete(contact: Contact) {
        viewModelScope.launch { repo.delete(contact) }
    }
}