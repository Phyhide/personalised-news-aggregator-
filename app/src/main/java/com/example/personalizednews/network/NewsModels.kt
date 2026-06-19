package com.example.personalizednews.network

data class TopHeadlinesResponse(
    val status: String,
    val totalResults: Int = 0,
    val articles: List<NewsArticleDto> = emptyList(),
    val code: String? = null,
    val message: String? = null
)

data class NewsArticleDto(
    val source: NewsSourceDto,
    val title: String,
    val description: String?,
    val url: String,
    val urlToImage: String?,
    val publishedAt: String?
)

data class NewsSourceDto(
    val id: String?,
    val name: String
)
