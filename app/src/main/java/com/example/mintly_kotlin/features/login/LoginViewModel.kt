package com.example.mintly_kotlin.features.login

import androidx.annotation.StringRes
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mintly_kotlin.R
import com.example.mintly_kotlin.data.AuthRepository
import com.example.mintly_kotlin.data.remote.InvalidCredentialsException
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.io.IOException
import javax.inject.Inject

data class LoginScreenState(
    val email: String = "",
    val password: String = "",
    val isValid: Boolean = false,
    val isLoading: Boolean = false,
    @StringRes val errorMessage: Int? = null,
    val loggedIn: Boolean = false
)

@HiltViewModel
class LoginViewModel @Inject constructor(
    private val authRepository: AuthRepository
) : ViewModel() {
    private val _state = MutableStateFlow(LoginScreenState())
    val state: StateFlow<LoginScreenState>
        get() = _state.asStateFlow()

    fun changeEmail(newEmail: String) {
        val oldState = state.value
        _state.value = oldState.copy(
            email = newEmail,
            isValid = isLoginEnabled(newEmail, oldState.password),
            errorMessage = null
        )
    }

    fun changePassword(newPassword: String) {
        val oldState = state.value
        _state.value = oldState.copy(
            password = newPassword,
            isValid = isLoginEnabled(oldState.email, newPassword),
            errorMessage = null
        )
    }

    fun login() {
        val current = state.value
        if (!current.isValid || current.isLoading) return

        _state.value = current.copy(isLoading = true, errorMessage = null)

        viewModelScope.launch {
            try {
                authRepository.login(current.email.trim(), current.password)
                _state.value = state.value.copy(isLoading = false, loggedIn = true)
            } catch (e: InvalidCredentialsException) {
                _state.value = state.value.copy(isLoading = false, errorMessage = R.string.login_error_credentials)
            } catch (e: IOException) {
                _state.value = state.value.copy(isLoading = false, errorMessage = R.string.login_error_connection)
            }
        }
    }

    fun isLoginEnabled(email: String, password: String): Boolean {
        val validEmail = email.contains("@") && email.contains(".")
        val validPassword = password.isNotEmpty()

        return validEmail && validPassword
    }
}
