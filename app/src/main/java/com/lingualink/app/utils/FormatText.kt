package com.lingualink.app.utils

import android.graphics.Typeface
import android.text.SpannableStringBuilder
import android.text.style.StyleSpan
import android.util.Log

fun formatMessageContent(text: String): SpannableStringBuilder {
    val spannable = SpannableStringBuilder()
    val lines = text.split("\n").map { it.trim() }
    var isOrderedList = false
    var orderedListIndex = 0

    lines.forEachIndexed { index, line ->
        // Очищаем строку от лишних звёзд в начале и конце
        var cleanedLine = line.replace(Regex("^\\*+|\\*+$"), "").trim()
        // Дополнительно очищаем звёзды внутри заголовков
        if (cleanedLine.startsWith("#") || cleanedLine.startsWith("##") || cleanedLine.startsWith("###")) {
            cleanedLine = cleanedLine.replace(Regex("\\*\\*"), "")
        }
        // Очищаем одиночные * в начале строк с примерами
        if (cleanedLine.lowercase().startsWith("example:")) {
            cleanedLine = cleanedLine.replace(Regex("^\\*+\\s*"), "").trim()
        }

        when {
            // Горизонтальная линия (уже обрабатывается в splitMessageByHorizontalLine)
            cleanedLine.matches(Regex("^-{3,}$|^\\*{3,}$|^_{3,}$")) -> {
                // Пропускаем, так как это уже обработано разделителем
            }

            // Заголовки
            cleanedLine.startsWith("# ") -> {
                val content = cleanedLine.removePrefix("# ").trim()
                spannable.append(content)
                spannable.setSpan(
                    StyleSpan(Typeface.BOLD),
                    spannable.length - content.length,
                    spannable.length,
                    SpannableStringBuilder.SPAN_EXCLUSIVE_EXCLUSIVE
                )
                spannable.append("\n")
                isOrderedList = false
            }

            cleanedLine.startsWith("## ") -> {
                val content = cleanedLine.removePrefix("## ").trim()
                spannable.append(content)
                spannable.setSpan(
                    StyleSpan(Typeface.BOLD),
                    spannable.length - content.length,
                    spannable.length,
                    SpannableStringBuilder.SPAN_EXCLUSIVE_EXCLUSIVE
                )
                spannable.append("\n")
                isOrderedList = false
            }

            cleanedLine.startsWith("### ") -> {
                val content = cleanedLine.removePrefix("### ").trim()
                spannable.append(content)
                spannable.setSpan(
                    StyleSpan(Typeface.BOLD),
                    spannable.length - content.length,
                    spannable.length,
                    SpannableStringBuilder.SPAN_EXCLUSIVE_EXCLUSIVE
                )
                spannable.append("\n")
                isOrderedList = false
            }

            // Упорядоченный список (1., 2., и т.д.)
            cleanedLine.matches(Regex("^\\d+\\.\\s+.*")) -> {
                if (!isOrderedList) {
                    orderedListIndex = 1
                    isOrderedList = true
                }
                val content = cleanedLine.replace(Regex("^\\d+\\.\\s+"), "").trim()
                spannable.append("$orderedListIndex. ")
                val start = spannable.length
                spannable.append(formatInlineMarkdown(content))
                orderedListIndex++
                spannable.append("\n")
            }

            // Неупорядоченный список (-, *, •) с табуляцией вместе с точкой
            cleanedLine.startsWith("- ") || cleanedLine.startsWith("* ") || cleanedLine.startsWith("• ") -> {
                val content =
                    cleanedLine.removePrefix("- ").removePrefix("* ").removePrefix("• ").trim()
                spannable.append("    • ") // Табуляция перед точкой
                val start = spannable.length
                spannable.append(formatInlineMarkdown(content))
                spannable.append("\n")
                isOrderedList = false
            }

            // Обычный текст или продолжение предыдущего элемента
            cleanedLine.isNotEmpty() -> {
                spannable.append(formatInlineMarkdown(cleanedLine))
                spannable.append("\n")
                isOrderedList = false
            }

            // Пустая строка
            else -> {
                spannable.append("\n")
                isOrderedList = false
            }
        }
    }

    // Удаляем лишние переносы строк в конце
    while (spannable.endsWith("\n")) {
        spannable.delete(spannable.length - 1, spannable.length)
    }

    Log.d("FormatMessageText", "Formatted full text: $spannable")
    return spannable
}

private fun formatInlineMarkdown(text: String): SpannableStringBuilder {
    val spannable = SpannableStringBuilder(text)

    // Жирный текст (**текст**)
    val boldRegex = Regex("\\*\\*(.*?)\\*\\*")
    val boldMatches = boldRegex.findAll(text).toList() // Получаем все совпадения сразу
    var offset = 0 // Учитываем смещение после каждого удаления
    boldMatches.forEach { match ->
        val boldText = match.groupValues[1]
        val start = match.range.first - offset
        val end = start + boldText.length + 4 // Учитываем длину **...**
        if (start >= 0 && end <= spannable.length) {
            Log.d("FormatInlineMarkdown", "Processing bold: $boldText at start=$start, end=$end")
            spannable.replace(start, start + 2, "") // Удаляем ** в начале
            val newEnd = start + boldText.length
            spannable.setSpan(
                StyleSpan(Typeface.BOLD),
                start,
                newEnd,
                SpannableStringBuilder.SPAN_EXCLUSIVE_EXCLUSIVE
            )
            spannable.delete(newEnd, newEnd + 2) // Удаляем ** в конце
            offset += 4 // Учитываем удалённые символы (два ** в начале и два в конце)
        } else {
            Log.d("FormatInlineMarkdown", "Skipping bold: $boldText due to invalid range")
        }
    }

    // Курсив (*текст* или _текст_)
    val italicRegex = Regex("(\\*|_)(.*?)(\\*|_)(?!\\w)")
    offset = 0
    val italicMatches = italicRegex.findAll(spannable.toString()).toList()
    italicMatches.forEach { match ->
        val italicText = match.groupValues[2]
        val start = match.range.first - offset
        val end = start + italicText.length + 2 // Учитываем длину *...* или _..._
        if (start >= 0 && end <= spannable.length) {
            Log.d(
                "FormatInlineMarkdown",
                "Processing italic: $italicText at start=$start, end=$end"
            )
            spannable.replace(start, start + 1, "") // Удаляем * или _ в начале
            val newEnd = start + italicText.length
            spannable.setSpan(
                StyleSpan(Typeface.ITALIC),
                start,
                newEnd,
                SpannableStringBuilder.SPAN_EXCLUSIVE_EXCLUSIVE
            )
            spannable.delete(newEnd, newEnd + 1) // Удаляем * или _ в конце
            offset += 2 // Учитываем удалённые символы (* или _ в начале и в конце)
        } else {
            Log.d("FormatInlineMarkdown", "Skipping italic: $italicText due to invalid range")
        }
    }

    // Ссылки ([текст](url))
    val linkRegex = Regex("\\[(.*?)\\]\\((.*?)\\)")
    linkRegex.findAll(spannable.toString()).forEach { match ->
        val linkText = match.groupValues[1]
        val url = match.groupValues[2]
        val fullMatch = match.value
        val start = spannable.indexOf(fullMatch)
        if (start != -1) {
            spannable.replace(start, start + fullMatch.length, "$linkText ($url)")
        }
    }

    Log.d("FormatInlineMarkdown", "Final formatted text: $spannable")
    return spannable
}