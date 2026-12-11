package com.example.retrofitgithubusers

import android.content.Intent
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import android.os.Bundle
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.retrofitgithubusers.data.User
import com.example.retrofitgithubusers.ui.GitHubViewModel
import com.example.retrofitgithubusers.ui.UiState

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    GitHubUsersScreen()
                }
            }
        }
    }
}

@Composable
fun GitHubUsersScreen(vm: GitHubViewModel = viewModel()) {
    val state by vm.uiState.collectAsState()
    val selectedUser by vm.selectedUser.collectAsState()
    val detailMessage by vm.detailMessage.collectAsState()
    val context = LocalContext.current

    LaunchedEffect(Unit) {
        vm.loadUsers()
    }

    Column(
        modifier = Modifier.fillMaxSize().padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("GitHub users", style = MaterialTheme.typography.headlineMedium)
        Text("The first 5 public users from the GitHub API")

        when (val current = state) {
            UiState.Loading -> {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    CircularProgressIndicator()
                    Text("Loading users...")
                }
            }
            is UiState.Success -> {
                LazyColumn(
                    modifier = Modifier.weight(1f, fill = false),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(current.users, key = { it.id }) { user ->
                        UserRow(user = user, onClick = { vm.loadUserDetails(user.login) })
                    }
                }
            }
            is UiState.Error -> {
                Text(current.message, color = MaterialTheme.colorScheme.error)
                if (vm.canRetry) {
                    Button(onClick = { vm.retry() }) {
                        Text("Retry")
                    }
                } else {
                    Text("Three attempts failed. Check your connection.")
                    Button(onClick = {
                        context.startActivity(Intent(Settings.ACTION_WIFI_SETTINGS))
                    }) {
                        Text("Open Wi-Fi settings")
                    }
                }
            }
        }

        selectedUser?.let { user ->
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Selected user", style = MaterialTheme.typography.titleMedium)
                    Text("Login: ${user.login}")
                    Text("ID: ${user.id}")
                    Text("Avatar URL: ${user.avatarUrl ?: "Not available"}")
                }
            }
        }

        detailMessage?.let { Text(it, color = MaterialTheme.colorScheme.error) }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = { vm.testNotFound() }) {
                Text("Test 404")
            }
            Button(onClick = { vm.loadUsers() }) {
                Text("Reload list")
            }
        }
    }
}

@Composable
private fun UserRow(user: User, onClick: () -> Unit) {
    Card(modifier = Modifier.fillMaxWidth().clickable(onClick = onClick)) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(user.login, style = MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.weight(1f))
            Text("Tap for details")
        }
    }
}
