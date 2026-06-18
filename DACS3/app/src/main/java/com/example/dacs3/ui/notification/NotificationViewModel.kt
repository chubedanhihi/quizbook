package com.example.dacs3.ui.notification

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.dacs3.data.model.Notification
import com.example.dacs3.data.remote.RetrofitClient
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class NotificationViewModel : ViewModel() {

    private val _notifications = MutableStateFlow<List<Notification>>(emptyList())
    val notifications: StateFlow<List<Notification>> = _notifications

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    private val _errorMsg = MutableStateFlow<String?>(null)
    val errorMsg: StateFlow<String?> = _errorMsg

    fun loadNotifications(token: String) {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMsg.value = null
            try {
                val response = RetrofitClient.instance.getNotifications("Bearer $token")
                if (response.success) {
                    _notifications.value = response.data
                } else {
                    _errorMsg.value = "Không có thông báo"
                }
            } catch (e: Exception) {
                _errorMsg.value = "Không thể kết nối server"
            } finally {
                _isLoading.value = false
            }
        }
    }
}