package com.example.dacs3.ui.book

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.dacs3.data.model.Book
import com.example.dacs3.data.remote.RetrofitClient
import com.example.dacs3.data.repository.HomeRepository // 🔥 Import tầng dữ liệu chuẩn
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

    // Khởi tạo tầng Repository bọc lót xử lý an toàn dữ liệu từ ApiService
    private val homeRepository = HomeRepository(RetrofitClient.instance)

    init {
        fetchBooks()
    }

    fun fetchBooks() {
        viewModelScope.launch {
            _uiState.value = BookUiState.Loading

            // 🔥 ĐÃ FIX CHÍ MẠNG: Gọi lấy sách qua homeRepository đã được xử lý bọc lót Response an toàn
            homeRepository.getBooks()
                .onSuccess { bookList ->
                    _uiState.value = BookUiState.Success(bookList)
                }
                .onFailure { exception ->
                    _uiState.value = BookUiState.Error(
                        exception.localizedMessage ?: "Không thể kết nối lấy danh sách sách"
                    )
                }
        }
    }
}