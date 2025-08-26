package com.lingualink.app.utils

import android.os.Build
import android.util.Log
import androidx.annotation.RequiresApi
import com.lingualink.app.domain.entity.Word
import java.time.LocalDate
import javax.inject.Inject

class SpacedRepetitionScheduler @Inject constructor() {

    companion object {
        private const val INITIAL_EASE_FACTOR = 2.5f
        private const val MIN_EASE_FACTOR = 1.3f
        private const val MAX_INTERVAL = 365 // Максимальный интервал в днях
        private const val EASE_FACTOR_PENALTY = 0.2f
        private const val EASE_FACTOR_BONUS = 0.1f
    }

    @RequiresApi(Build.VERSION_CODES.O)
    fun scheduleReview(word: Word, quality: Int): Word {
        val today = LocalDate.now()
        var newInterval = word.interval
        var newRepetitions = word.repetitions
        var newEaseFactor = word.easeFactor

        if (quality !in 0..5) {
            throw IllegalArgumentException("Качество должно быть от 0 до 5, получено: $quality")
        }

        if (quality < 3) {
            // Если качество низкое, сбрасываем прогресс
            newInterval = 1
            newRepetitions = 0
            newEaseFactor = maxOf(MIN_EASE_FACTOR, newEaseFactor - EASE_FACTOR_PENALTY)
        } else {
            // Успешное повторение
            newRepetitions = word.repetitions + 1
            newInterval = when (newRepetitions) {
                1 -> 1 // Первое повторение через 1 день
                2 -> 6 // Второе повторение через 6 дней
                else -> minOf((word.interval * newEaseFactor).toInt(), MAX_INTERVAL) // Ограничиваем максимальный интервал
            }
            newEaseFactor = when {
                quality == 5 -> newEaseFactor + EASE_FACTOR_BONUS
                quality < 4 -> newEaseFactor - EASE_FACTOR_PENALTY
                else -> newEaseFactor
            }
        }

        val newDueDate = today.plusDays(newInterval.toLong()).toString()
        Log.d(
            "SpacedRepetition",
            "Обновление слова '${word.original}' -> '${word.translation}': " +
                    "interval=$newInterval, repetitions=$newRepetitions, " +
                    "easeFactor=$newEaseFactor, dueDate=$newDueDate, lastReviewed=${today}"
        )

        return word.copy(
            interval = newInterval,
            repetitions = newRepetitions,
            easeFactor = newEaseFactor,
            dueDate = newDueDate, // Обновляем dueDate как строку
            lastReviewed = today.toString() // Обновляем lastReviewed как строку
        )
    }

    @RequiresApi(Build.VERSION_CODES.O)
    fun initializeNewWord(word: Word): Word {
        val today = LocalDate.now().toString()
        Log.d(
            "SpacedRepetition",
            "Инициализация нового слова '${word.original}' -> '${word.translation}': " +
                    "dueDate=$today"
        )
        return word.copy(
            interval = 0,
            repetitions = 0,
            easeFactor = INITIAL_EASE_FACTOR,
            dueDate = today, // Новое слово доступно для изучения сразу
            lastReviewed = null // Еще не повторялось
        )
    }
}