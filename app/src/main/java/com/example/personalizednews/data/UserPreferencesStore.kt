package com.example.personalizednews.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject

private val Context.dataStore by preferencesDataStore("news_preferences")

class UserPreferencesStore(private val context: Context) {
    private val preferredCategoryKey = stringPreferencesKey("preferred_category")
    private val savedArticlesKey = stringPreferencesKey("saved_articles")
    private val cachedArticlesPrefix = "cached_articles_"

    val preferredCategory: Flow<String> = context.dataStore.data.map { preferences ->
        preferences[preferredCategoryKey] ?: NewsCategory.General.apiName
    }

    val savedArticles: Flow<List<ArticleEntity>> = context.dataStore.data.map { preferences ->
        decodeArticles(preferences[savedArticlesKey].orEmpty())
    }

    suspend fun setPreferredCategory(category: String) {
        context.dataStore.edit { preferences ->
            preferences[preferredCategoryKey] = category
        }
    }

    fun cachedArticles(category: String): Flow<List<ArticleEntity>> =
        context.dataStore.data.map { preferences ->
            decodeArticles(preferences[stringPreferencesKey(cachedArticlesPrefix + category)].orEmpty())
        }

    suspend fun setCachedArticles(category: String, articles: List<ArticleEntity>) {
        context.dataStore.edit { preferences ->
            preferences[stringPreferencesKey(cachedArticlesPrefix + category)] = encodeArticles(articles)
        }
    }

    suspend fun setSaved(article: ArticleEntity, saved: Boolean) {
        context.dataStore.edit { preferences ->
            val current = decodeArticles(preferences[savedArticlesKey].orEmpty())
            val next = if (saved) {
                (listOf(article.copy(isSaved = true)) + current.filterNot { it.url == article.url })
            } else {
                current.filterNot { it.url == article.url }
            }
            preferences[savedArticlesKey] = encodeArticles(next)
        }
    }

    private fun encodeArticles(articles: List<ArticleEntity>): String {
        val array = JSONArray()
        articles.forEach { article ->
            array.put(JSONObject().apply {
                put("url", article.url)
                put("title", article.title)
                put("description", article.description)
                put("source", article.source)
                put("imageUrl", article.imageUrl)
                put("publishedAt", article.publishedAt)
                put("category", article.category)
                put("isSaved", article.isSaved)
            })
        }
        return array.toString()
    }

    private fun decodeArticles(raw: String): List<ArticleEntity> = runCatching {
        val array = JSONArray(raw)
        List(array.length()) { index ->
            val item = array.getJSONObject(index)
            ArticleEntity(
                url = item.getString("url"),
                title = item.getString("title"),
                description = item.optString("description").takeIf { it.isNotBlank() && it != "null" },
                source = item.optString("source", "News"),
                imageUrl = item.optString("imageUrl").takeIf { it.isNotBlank() && it != "null" },
                publishedAt = item.optString("publishedAt").takeIf { it.isNotBlank() && it != "null" },
                category = item.optString("category", NewsCategory.General.apiName),
                isSaved = item.optBoolean("isSaved", false)
            )
        }
    }.getOrDefault(emptyList())
}
