package com.example.retrofitgithubusers.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.retrofitgithubusers.data.ApiInstance
import com.example.retrofitgithubusers.data.ApiResult
import com.example.retrofitgithubusers.data.GitHubService
import com.example.retrofitgithubusers.data.User
import com.example.retrofitgithubusers.data.safeApiCall
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class GitHubViewModel : ViewModel() {
    private val service = ApiInstance.createService(GitHubService::class.java)

    private val _uiState = MutableStateFlow<UiState>(UiState.Loading)
    val uiState: StateFlow<UiState> = _uiState.asStateFlow()

    private val _selectedUser = MutableStateFlow<User?>(null)
    val selectedUser: StateFlow<User?> = _selectedUser.asStateFlow()

    private val _detailMessage = MutableStateFlow<String?>(null)
    val detailMessage: StateFlow<String?> = _detailMessage.asStateFlow()

    private var retryCount = 0
    val canRetry: Boolean
        get() = retryCount < 3

    fun loadUsers() {
        viewModelScope.launch {
            _uiState.value = UiState.Loading
            when (val result = safeApiCall { service.users(perPage = 5) }) {
                is ApiResult.Success -> {
                    retryCount = 0
                    _uiState.value = UiState.Success(result.data)
                }
                is ApiResult.NetworkError -> {
                    _uiState.value = UiState.Error("No network")
                }
                is ApiResult.HttpError -> {
                    _uiState.value = UiState.Error("Server error: ${result.code}")
                }
                is ApiResult.UnknownError -> {
                    _uiState.value = UiState.Error(result.message)
                }
            }
        }
    }

    fun retry() {
        if (retryCount >= 3) return
        viewModelScope.launch {
            _uiState.value = UiState.Loading
            when (val result = safeApiCall { service.users(perPage = 5) }) {
                is ApiResult.Success -> {
                    retryCount = 0
                    _uiState.value = UiState.Success(result.data)
                }
                is ApiResult.NetworkError -> {
                    retryCount++
                    _uiState.value = UiState.Error("No network (attempt $retryCount of 3)")
                }
                is ApiResult.HttpError -> {
                    retryCount++
                    _uiState.value = UiState.Error("Server error: ${result.code} (attempt $retryCount of 3)")
                }
                is ApiResult.UnknownError -> {
                    retryCount++
                    _uiState.value = UiState.Error("${result.message} (attempt $retryCount of 3)")
                }
            }
        }
    }

    fun loadUserDetails(login: String) {
        viewModelScope.launch {
            _detailMessage.value = "Loading user details..."
            when (val result = safeApiCall { service.user(login) }) {
                is ApiResult.Success -> {
                    _selectedUser.value = result.data
                    _detailMessage.value = null
                }
                is ApiResult.NetworkError -> _detailMessage.value = "No network"
                is ApiResult.HttpError -> _detailMessage.value = "Server error: ${result.code}"
                is ApiResult.UnknownError -> _detailMessage.value = result.message
            }
        }
    }

    fun testNotFound() {
        loadUserDetails("no-such-login-xyz")
    }
}
