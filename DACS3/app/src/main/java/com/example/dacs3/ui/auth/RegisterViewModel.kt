package com.example.dacs3.ui.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.dacs3.data.model.AuthData
import com.example.dacs3.data.repository.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class RegisterUiState(
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val isSuccess: Boolean = false,
    val authData: AuthData? = null
)

class RegisterViewModel : ViewModel() {

    private val repository = AuthRepository()

    private val _uiState = MutableStateFlow(RegisterUiState())
    val uiState: StateFlow<RegisterUiState> = _uiState.asStateFlow()

    fun register(fullName: String, email: String, password: String, confirmPassword: String) {

        // Validate từng trường
        if (fullName.isBlank()) {
            _uiState.value = _uiState.value.copy(errorMessage = "Vui lòng nhập họ và tên")
            return
        }
        if (fullName.length < 2) {
            _uiState.value = _uiState.value.copy(errorMessage = "Họ và tên phải có ít nhất 2 ký tự")
            return
        }
        if (email.isBlank()) {
            _uiState.value = _uiState.value.copy(errorMessage = "Vui lòng nhập email")
            return
        }
        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            _uiState.value = _uiState.value.copy(errorMessage = "Email không đúng định dạng")
            return
        }
        if (password.isBlank()) {
            _uiState.value = _uiState.value.copy(errorMessage = "Vui lòng nhập mật khẩu")
            return
        }
        if (password.length < 6) {
            _uiState.value = _uiState.value.copy(errorMessage = "Mật khẩu phải có ít nhất 6 ký tự")
            return
        }
        if (confirmPassword.isBlank()) {
            _uiState.value = _uiState.value.copy(errorMessage = "Vui lòng xác nhận mật khẩu")
            return
        }
        if (password != confirmPassword) {
            _uiState.value = _uiState.value.copy(errorMessage = "Mật khẩu xác nhận không khớp")
            return
        }

        viewModelScope.launch {
            _uiState.value = RegisterUiState(isLoading = true)
            val result = repository.register(fullName, email, password)
            result.fold(
                onSuccess = { response ->
                    if (response.success && response.data != null) {
                        _uiState.value = RegisterUiState(isSuccess = true, authData = response.data)
                    } else {
                        _uiState.value = RegisterUiState(errorMessage = response.message)
                    }
                },
                onFailure = { e ->
                    _uiState.value = RegisterUiState(errorMessage = e.message)
                }
            )
        }
    }

    fun clearError() {
        _uiState.value = _uiState.value.copy(errorMessage = null)
    }
}