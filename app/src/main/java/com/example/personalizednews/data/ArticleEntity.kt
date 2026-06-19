package com.example.personalizednews.data

data class ArticleEntity(
    val url: String,
    val title: String,
    val description: String?,
    val source: String,
    val imageUrl: String?,
    val publishedAt: String?,
    val category: String,
    val isSaved: Boolean = false
)
