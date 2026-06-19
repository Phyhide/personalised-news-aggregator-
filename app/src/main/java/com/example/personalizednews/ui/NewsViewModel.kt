package com.example.personalizednews.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.personalizednews.data.ArticleEntity
import com.example.personalizednews.data.NewsCategory
import com.example.personalizednews.data.NewsRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class NewsUiState(
    val category: String = NewsCategory.General.apiName,
    val articles: List<ArticleEntity> = emptyList(),
    val savedArticles: List<ArticleEntity> = emptyList(),
    val loading: Boolean = false,
    val error: String? = null,
    val status: String = "Add your News API key, sync, then tap refresh."
)

@OptIn(ExperimentalCoroutinesApi::class)
class NewsViewModel(private val repository: NewsRepository) : ViewModel() {
    private val loading = MutableStateFlow(false)
    private val error = MutableStateFlow<String?>(null)
    private val status = MutableStateFlow("Add your News API key, sync, then tap refresh.")

    val uiState: StateFlow<NewsUiState> = repository.preferredCategory
        .flatMapLatest { category ->
            combine(
                repository.observeArticles(category),
                repository.savedArticles,
                loading,
                error,
                status
            ) { articles, saved, isLoading, message, statusMessage ->
                NewsUiState(
                    category = category,
                    articles = articles,
                    savedArticles = saved,
                    loading = isLoading,
                    error = message,
                    status = statusMessage
                )
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), NewsUiState())

    init {
        refresh()
    }

    fun selectCategory(category: String) {
        viewModelScope.launch {
            repository.setPreferredCategory(category)
            refresh(category)
        }
    }

    fun refresh(category: String = uiState.value.category) {
        viewModelScope.launch {
            loading.value = true
            error.value = null
            status.value = "Checking News API..."
            runCatching { repository.refresh(category) }
                .onSuccess { count -> status.value = "News API connected. Loaded $count headlines." }
                .onFailure {
                    val message = it.message ?: "Unable to refresh headlines."
                    error.value = message
                    status.value = message
                }
            loading.value = false
        }
    }

    fun toggleSaved(article: ArticleEntity) {
        viewModelScope.launch {
            repository.setSaved(article, !article.isSaved)
        }
    }
}

class NewsViewModelFactory(
    private val repository: NewsRepository
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return NewsViewModel(repository) as T
    }
}
