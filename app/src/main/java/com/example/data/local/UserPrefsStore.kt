package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.lexiDataStore: DataStore<Preferences> by preferencesDataStore(name = "lexipulse_prefs")

data class UserProgress(
    val xpPoints: Int = 0,
    val streakDays: Int = 1,
    val todayActions: Int = 0,
    val dailyGoal: Int = 15,
    val readerFontSizeSp: Int = 18,
    val readerPaperMode: Boolean = false,
    val bestQuizStreak: Int = 0
) {
    val level: Int get() = (xpPoints / 150) + 1
    val levelProgress: Float get() = (xpPoints % 150) / 150f
}

class UserPrefsStore(private val context: Context) {
    private object Keys {
        val XP = intPreferencesKey("xp_points")
        val STREAK = intPreferencesKey("streak_days")
        val LAST_DAY = longPreferencesKey("last_study_day")
        val TODAY_ACTIONS = intPreferencesKey("today_actions")
        val DAILY_GOAL = intPreferencesKey("daily_goal")
        val FONT_SIZE = intPreferencesKey("reader_font_size")
        val PAPER_MODE = booleanPreferencesKey("reader_paper_mode")
        val BEST_QUIZ_STREAK = intPreferencesKey("best_quiz_streak")
    }

    val progressFlow: Flow<UserProgress> = context.lexiDataStore.data.map { prefs ->
        val today = currentEpochDay()
        val lastDay = prefs[Keys.LAST_DAY] ?: today
        val todayCount = if (lastDay == today) prefs[Keys.TODAY_ACTIONS] ?: 0 else 0
        UserProgress(
            xpPoints = prefs[Keys.XP] ?: 0,
            streakDays = (prefs[Keys.STREAK] ?: 1).coerceAtLeast(1),
            todayActions = todayCount,
            dailyGoal = prefs[Keys.DAILY_GOAL] ?: 15,
            readerFontSizeSp = prefs[Keys.FONT_SIZE] ?: 18,
            readerPaperMode = prefs[Keys.PAPER_MODE] ?: false,
            bestQuizStreak = prefs[Keys.BEST_QUIZ_STREAK] ?: 0
        )
    }

    suspend fun recordLearningAction(xpDelta: Int, countAsDailyAction: Boolean = true) {
        val today = currentEpochDay()
        context.lexiDataStore.edit { prefs ->
            val currentXp = prefs[Keys.XP] ?: 0
            prefs[Keys.XP] = currentXp + xpDelta

            val lastDay = prefs[Keys.LAST_DAY] ?: 0L
            val currentStreak = prefs[Keys.STREAK] ?: 0
            val newStreak = when {
                lastDay == 0L -> 1
                lastDay == today -> currentStreak.coerceAtLeast(1)
                lastDay == today - 1L -> currentStreak + 1
                else -> 1
            }
            prefs[Keys.STREAK] = newStreak

            val prevToday = if (lastDay == today) prefs[Keys.TODAY_ACTIONS] ?: 0 else 0
            prefs[Keys.TODAY_ACTIONS] = if (countAsDailyAction) prevToday + 1 else prevToday
            prefs[Keys.LAST_DAY] = today
        }
    }

    suspend fun updateBestQuizStreak(streak: Int) {
        context.lexiDataStore.edit { prefs ->
            val prev = prefs[Keys.BEST_QUIZ_STREAK] ?: 0
            if (streak > prev) {
                prefs[Keys.BEST_QUIZ_STREAK] = streak
            }
        }
    }

    suspend fun setReaderFontSize(sizeSp: Int) {
        context.lexiDataStore.edit { prefs ->
            prefs[Keys.FONT_SIZE] = sizeSp.coerceIn(14, 26)
        }
    }

    suspend fun setReaderPaperMode(enabled: Boolean) {
        context.lexiDataStore.edit { prefs ->
            prefs[Keys.PAPER_MODE] = enabled
        }
    }

    private fun currentEpochDay(): Long = System.currentTimeMillis() / 86_400_000L
}
