package com.example.login_and_get_call_with_json_placeholder.viewModels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.login_and_get_call_with_json_placeholder.data.remote.RetrofitClient
import com.example.login_and_get_call_with_json_placeholder.models.CreateNewPost
import com.example.login_and_get_call_with_json_placeholder.models.Posts
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface PostUiState {
    data object Loading : PostUiState
    data class Success(val posts: List<Posts>) : PostUiState
    data class Error(val message: String) : PostUiState
}

class HomeViewModel : ViewModel() {

    private val _uiState = MutableStateFlow<PostUiState>(PostUiState.Loading)
    val uiState: StateFlow<PostUiState> = _uiState.asStateFlow()

    init {
        fetchPosts()
    }

    fun fetchPosts() {
        _uiState.value = PostUiState.Loading
        viewModelScope.launch {
            try {
                val response = RetrofitClient.api.getPosts()
                _uiState.value = PostUiState.Success(response)
            } catch (e: Exception) {
                _uiState.value = PostUiState.Error(e.localizedMessage ?: "Failed to Load Message")
            }
        }
    }


    fun search(query: String) {
        val trimmed = query.trim()

        if (trimmed.isEmpty()) {
            fetchPosts()
            return
        }

        val id = trimmed.toIntOrNull()
        if (id == null) {
            _uiState.value = PostUiState.Error(message = "Please enter the value")
            return
        }

        viewModelScope.launch {
            _uiState.value = PostUiState.Loading
            try {
                val response = RetrofitClient.api.getPostsDetails(id)
                println("Search Response $response")
                _uiState.value = PostUiState.Success(listOf(response))
            } catch (e: Exception) {
                _uiState.value = PostUiState.Error(message = "Post Not found: $e")
            }
        }
    }


    fun createNewPost(title: String, body: String, onSuccess: () -> Unit = {}) {
        val existingList = (_uiState.value as? PostUiState.Success)?.posts ?: emptyList()

        viewModelScope.launch {
          try {
              val newPost = RetrofitClient.api.createNewPosts(
                  CreateNewPost(title = title, body = body)
              )
              _uiState.value = PostUiState.Success(listOf(newPost)+existingList)
              onSuccess()
          }
          catch(e:Exception){
              println("Exception while network post :${e.localizedMessage}")
          }
        }
    }
}