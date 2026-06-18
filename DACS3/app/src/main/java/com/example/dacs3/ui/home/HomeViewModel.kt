package com.example.dacs3.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.dacs3.data.model.Book
import com.example.dacs3.data.model.Course
import com.example.dacs3.data.repository.HomeRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

sealed interface HomeUiState {
    object Loading : HomeUiState
    data class Success(val courses: List<Course>, val books: List<Book>) : HomeUiState
    data class Error(val message: String) : HomeUiState
}

class HomeViewModel(private val repository: HomeRepository) : ViewModel() {

    private val _uiState = MutableStateFlow<HomeUiState>(HomeUiState.Loading)
    val uiState: StateFlow<HomeUiState> = _uiState

    init {
        loadHomeData()
    }

    fun loadHomeData() {
        viewModelScope.launch {
            _uiState.value = HomeUiState.Loading

            val coursesResult = repository.getCourses()
            val booksResult = repository.getBooks()

            if (coursesResult.isSuccess && booksResult.isSuccess) {
                _uiState.value = HomeUiState.Success(
                    courses = coursesResult.getOrDefault(emptyList()),
                    books = booksResult.getOrDefault(emptyList())
                )
            } else {
                val errorMsg = coursesResult.exceptionOrNull()?.localizedMessage
                    ?: booksResult.exceptionOrNull()?.localizedMessage
                    ?: "Không thể kết nối đến máy chủ"
                _uiState.value = HomeUiState.Error(errorMsg)
            }
        }
    }
}