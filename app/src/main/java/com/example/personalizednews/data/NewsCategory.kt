package com.example.personalizednews.data

enum class NewsCategory(val label: String, val apiName: String) {
    General("Top Stories", "general"),
    Business("Business", "business"),
    Entertainment("Entertainment", "entertainment"),
    Health("Health", "health"),
    Science("Science", "science"),
    Sports("Sports", "sports"),
    Technology("Technology", "technology")
}
