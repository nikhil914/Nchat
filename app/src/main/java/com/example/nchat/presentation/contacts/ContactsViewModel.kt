package com.example.nchat.presentation.contacts

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.nchat.domain.model.Contact
import com.example.nchat.domain.usecase.contact.GetContactsUseCase
import com.example.nchat.domain.usecase.contact.SyncContactsUseCase
import com.example.nchat.presentation.common.UiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ContactsViewModel @Inject constructor(
    private val getContactsUseCase: GetContactsUseCase,
    private val syncContactsUseCase: SyncContactsUseCase
) : ViewModel() {

    private val _contacts = MutableStateFlow<UiState<List<Contact>>>(UiState.Loading)
    val contacts: StateFlow<UiState<List<Contact>>> = _contacts.asStateFlow()

    private val _isRefreshing = MutableStateFlow(false)
    val isRefreshing: StateFlow<Boolean> = _isRefreshing.asStateFlow()

    init {
        observeContacts()
        syncContacts() // auto-sync from server on every screen open
    }

    private fun observeContacts() {
        viewModelScope.launch {
            getContactsUseCase()
                .catch { e ->
                    _contacts.value = UiState.Error(e.message ?: "Failed to load contacts", e)
                }
                .collect { contactList ->
                    _contacts.value = UiState.Success(contactList)
                }
        }
    }

    fun syncContacts() {
        viewModelScope.launch {
            _isRefreshing.value = true
            try {
                syncContactsUseCase()
            } catch (e: Exception) {
                Log.w("ContactsVM", "Sync failed: ${e.message}")
            }
            _isRefreshing.value = false
        }
    }
}
