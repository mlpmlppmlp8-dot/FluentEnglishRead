package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface LexiDao {

    // Vocabulary Book
    @Query("SELECT * FROM vocab_words ORDER BY createdAt DESC")
    fun observeVocabWords(): Flow<List<VocabWordEntity>>

    @Query("SELECT * FROM vocab_words WHERE word = :word LIMIT 1")
    suspend fun getVocabWord(word: String): VocabWordEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertVocabWord(entity: VocabWordEntity)

    @Query("UPDATE vocab_words SET masteryLevel = :level, reviewCount = reviewCount + 1 WHERE word = :word")
    suspend fun updateWordMastery(word: String, level: Int)

    @Query("DELETE FROM vocab_words WHERE word = :word")
    suspend fun deleteVocabWord(word: String)

    // Multi-Color Highlights
    @Query("SELECT * FROM highlights ORDER BY createdAt DESC")
    fun observeAllHighlights(): Flow<List<HighlightEntity>>

    @Query("SELECT * FROM highlights WHERE articleId = :articleId ORDER BY createdAt ASC")
    fun observeHighlightsForArticle(articleId: String): Flow<List<HighlightEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHighlight(entity: HighlightEntity): Long

    @Query("UPDATE highlights SET note = :note, colorKey = :colorKey WHERE id = :id")
    suspend fun updateHighlight(id: Long, note: String, colorKey: String)

    @Query("DELETE FROM highlights WHERE id = :id")
    suspend fun deleteHighlight(id: Long)

    // Saved / Recent Articles
    @Query("SELECT * FROM saved_articles ORDER BY lastReadAt DESC LIMIT 40")
    fun observeSavedArticles(): Flow<List<SavedArticleEntity>>

    @Query("SELECT * FROM saved_articles WHERE id = :id LIMIT 1")
    suspend fun getArticleById(id: String): SavedArticleEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertArticle(article: SavedArticleEntity)

    @Query("UPDATE saved_articles SET isBookmarked = :bookmarked WHERE id = :id")
    suspend fun setArticleBookmarked(id: String, bookmarked: Boolean)
}
