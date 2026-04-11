package com.example.nchat.presentation.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.nchat.domain.model.User
import com.example.nchat.domain.usecase.auth.LoginUseCase
import com.example.nchat.presentation.common.UiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class LoginViewModel @Inject constructor(
    private val loginUseCase: LoginUseCase
) : ViewModel() {

    private val _loginState = MutableStateFlow<UiState<User>>(UiState.Success(User("", "", null, "")))
    val loginState: StateFlow<UiState<User>> = _loginState.asStateFlow()

    fun login(userId: String, password: String) {
        viewModelScope.launch {
            _loginState.value = UiState.Loading

            val result = loginUseCase(userId, password)
            _loginState.value = result.fold(
                onSuccess = { UiState.Success(it) },
                onFailure = { UiState.Error(it.message ?: "Login failed", it) }
            )
        }
    }
}
