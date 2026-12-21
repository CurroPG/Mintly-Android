package com.example.mintly_kotlin.features.register

import androidx.annotation.StringRes
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mintly_kotlin.R
import com.example.mintly_kotlin.data.AuthRepository
import com.example.mintly_kotlin.data.remote.EmailAlreadyRegisteredException
import com.example.mintly_kotlin.data.remote.InvalidRegisterDataException
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.io.IOException
import javax.inject.Inject

data class RegisterScreenState (
    val name: String = "",
    val mail: String = "",
    val password: String = "",
    val confirmedPassword: String = "",
    val isValidTheCreation: Boolean = false,
    val isLoading: Boolean = false,
    @StringRes val errorMessage: Int? = null,
    val registered: Boolean = false
)

@HiltViewModel
class RegisterViewModel @Inject constructor(
    private val authRepository: AuthRepository
) : ViewModel() {
    private val _state = MutableStateFlow(RegisterScreenState())
    val state: StateFlow<RegisterScreenState>
        get() = _state.asStateFlow()

    fun changeName(newName: String) {
        val oldState = state.value
        _state.value = oldState.copy(
            name = newName,
            isValidTheCreation = isCreatedEnabled(newName, oldState.mail, oldState.password, oldState.confirmedPassword),
            errorMessage = null
        )
    }

    fun changeMail(newMail: String) {
        val oldState = state.value
        _state.value = oldState.copy(
            mail = newMail,
            isValidTheCreation = isCreatedEnabled(oldState.name, newMail, oldState.password, oldState.confirmedPassword),
            errorMessage = null
        )
    }

    fun changePassword(newPassword: String) {
        val oldState = state.value
        _state.value = oldState.copy(
            password = newPassword,
            isValidTheCreation = isCreatedEnabled(oldState.name, oldState.mail, newPassword, oldState.confirmedPassword),
            errorMessage = null
        )
    }

    fun changeConfirmedPassword(newConfirmedPassword: String) {
        val oldState = state.value
        _state.value = oldState.copy(
            confirmedPassword = newConfirmedPassword,
            isValidTheCreation = isCreatedEnabled(oldState.name, oldState.mail, oldState.password, newConfirmedPassword),
            errorMessage = null
        )
    }

    fun register() {
        val current = state.value
        if (!current.isValidTheCreation || current.isLoading) return

        _state.value = current.copy(isLoading = true, errorMessage = null)

        viewModelScope.launch {
            try {
                authRepository.register(current.mail.trim(), current.name.trim(), current.password)
                _state.value = state.value.copy(isLoading = false, registered = true)
            } catch (e: EmailAlreadyRegisteredException) {
                _state.value = state.value.copy(isLoading = false, errorMessage = R.string.register_error_email_taken)
            } catch (e: InvalidRegisterDataException) {
                _state.value = state.value.copy(isLoading = false, errorMessage = R.string.register_error_invalid_data)
            } catch (e: IOException) {
                _state.value = state.value.copy(isLoading = false, errorMessage = R.string.register_error_connection)
            }
        }
    }

    fun isCreatedEnabled(name: String, mail: String, password: String, confirmedPassword: String): Boolean {
        val validName = name.trim().length >= 3
        val validMail = mail.contains("@") && mail.contains(".")
        val validPassword = password.length >= 8
        val samePasswords = password == confirmedPassword

        return validName && validMail && validPassword && samePasswords
    }
}