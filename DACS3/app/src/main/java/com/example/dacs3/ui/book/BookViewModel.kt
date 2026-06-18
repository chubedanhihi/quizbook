package com.example.dacs3.ui.book

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.dacs3.data.model.Book
import com.example.dacs3.data.remote.RetrofitClient
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

sealed interface BookUiState {
    object Loading : BookUiState
    data class Success(val books: List<Book>) : BookUiState
    data class Error(val message: String) : BookUiState
}

class BookViewModel : ViewModel() {
    private val _uiState = MutableStateFlow<BookUiState>(BookUiState.Loading)
    val uiState: StateFlow<BookUiState> = _uiState

    init {
        fetchBooks()
    }

    fun fetchBooks() {
        viewModelScope.launch {
            _uiState.value = BookUiState.Loading
            try {
                // Sử dụng .instance từ cấu hình RetrofitClient của bạn
                val response = RetrofitClient.instance.getBooks()
                if (response.success) {
                    _uiState.value = BookUiState.Success(response.data)
                } else {
                    _uiState.value = BookUiState.Error("Không thể lấy danh sách sách")
                }
            } catch (e: Exception) {
                _uiState.value = BookUiState.Error(e.localizedMessage ?: "Lỗi kết nối máy chủ")
            }
        }
    }
}