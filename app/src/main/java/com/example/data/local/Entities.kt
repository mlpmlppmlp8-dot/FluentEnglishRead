package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "vocab_words")
data class VocabWordEntity(
    @PrimaryKey val word: String,
    val phonetic: String = "",
    val translation: String,
    val englishDef: String = "",
    val exampleSentence: String = "",
    val sourceTitle: String = "",
    val masteryLevel: Int = 0, // 0 = New, 1 = Learning, 2 = Familiar, 3 = Mastered
    val reviewCount: Int = 0,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "highlights")
data class HighlightEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val articleId: String,
    val articleTitle: String,
    val articleUrl: String = "",
    val highlightedText: String,
    val note: String = "",
    val colorKey: String = "AMBER",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "saved_articles")
data class SavedArticleEntity(
    @PrimaryKey val id: String,
    val title: String,
    val summary: String,
    val content: String,
    val sourceName: String,
    val sourceUrl: String,
    val imageUrl: String = "",
    val category: String = "Web",
    val readingTimeMin: Int = 3,
    val isBookmarked: Boolean = false,
    val lastReadAt: Long = System.currentTimeMillis()
)
