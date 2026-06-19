package com.example.personalizednews.data

import com.example.personalizednews.BuildConfig
import com.example.personalizednews.network.NewsApiService
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first

class NewsRepository(
    private val api: NewsApiService,
    private val preferencesStore: UserPreferencesStore
) {
    val preferredCategory = preferencesStore.preferredCategory
    val savedArticles: Flow<List<ArticleEntity>> = preferencesStore.savedArticles

    fun observeArticles(category: String): Flow<List<ArticleEntity>> =
        preferencesStore.cachedArticles(category)

    suspend fun refresh(category: String): Int {
        if (BuildConfig.NEWS_API_KEY.isBlank()) {
            error("News API key is missing. Add NEWS_API_KEY in gradle.properties, sync, then rebuild the app.")
        }

        val savedUrls = preferencesStore.savedArticles.first().map { it.url }.toSet()
        val response = api.topHeadlines(category = category)
        if (response.status != "ok") {
            error(response.message ?: "News API rejected the request. Check your API key.")
        }

        val articles = response.articles
            .filter { it.title.isNotBlank() && it.url.isNotBlank() }
            .map { article ->
                ArticleEntity(
                    url = article.url,
                    title = article.title,
                    description = article.description,
                    source = article.source.name,
                    imageUrl = article.urlToImage,
                    publishedAt = article.publishedAt,
                    category = category,
                    isSaved = article.url in savedUrls
                )
            }
        preferencesStore.setCachedArticles(category, articles)
        return articles.size
    }

    suspend fun setPreferredCategory(category: String) {
        preferencesStore.setPreferredCategory(category)
    }

    suspend fun setSaved(article: ArticleEntity, saved: Boolean) {
        preferencesStore.setSaved(article, saved)
        val cached = preferencesStore.cachedArticles(article.category).first()
        preferencesStore.setCachedArticles(
            article.category,
            cached.map { if (it.url == article.url) it.copy(isSaved = saved) else it }
        )
    }
}
