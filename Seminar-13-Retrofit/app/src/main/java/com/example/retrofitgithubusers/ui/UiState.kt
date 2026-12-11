package com.example.retrofitgithubusers.ui

import com.example.retrofitgithubusers.data.User

sealed interface UiState {
    data object Loading : UiState
    data class Success(val users: List<User>) : UiState
    data class Error(val message: String) : UiState
}
