package com.example.dsy1105_005d.ui.users

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.dsy1105_005d.data.local.entity.UserEntity
import com.example.dsy1105_005d.data.repository.UserRepository
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class UsersViewModel(private val repository: UserRepository) : ViewModel() {

    var users by mutableStateOf<List<UserEntity>>(emptyList())
        private set

    init {
        loadUsers()
    }

    private fun loadUsers() {
        viewModelScope.launch {
            repository.allUsers.collectLatest { list ->
                users = list
            }
        }
    }

    fun saveUser(user: UserEntity, onSuccess: () -> Unit) {
        viewModelScope.launch {
            repository.saveUser(user)
            onSuccess()
        }
    }

    fun deleteUser(user: UserEntity) {
        viewModelScope.launch {
            repository.deleteUser(user)
        }
    }

    class Factory(private val repository: UserRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return UsersViewModel(repository) as T
        }
    }
}
