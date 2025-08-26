package com.lingualink.app.data.repositories

import android.os.Build
import android.util.Log
import androidx.annotation.RequiresApi
import com.google.gson.Gson
import com.google.gson.JsonSyntaxException
import com.lingualink.app.data.model.ChatRequestDto
import com.lingualink.app.data.model.MessageDto
import com.lingualink.app.data.model.TranslationRequest
import com.lingualink.app.data.model.TranslationResult
import com.lingualink.app.data.source.AiApiDataSource
import com.lingualink.app.data.translate.YandexTranslateApi
import com.lingualink.app.domain.entity.Word
import com.lingualink.app.domain.repository.TranslationRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.withContext
import java.time.LocalDate
import javax.inject.Inject

@RequiresApi(Build.VERSION_CODES.O)
class TranslationRepositoryImpl @Inject constructor(
    private val api: YandexTranslateApi, private val aiApiDataSource: AiApiDataSource
) : TranslationRepository {

    private val TAG = "TranslationRepositoryImpl"

    override suspend fun translateText(
        text: String, sourceLang: String?, targetLang: String
    ): Result<TranslationResult> {
        return try {
            val request = TranslationRequest(
                sourceLanguageCode = sourceLang,
                targetLanguageCode = targetLang,
                texts = listOf(text),
                folderId = BuildConfig.YANDEX_FOLDER_ID
            )
            val response = withContext(Dispatchers.IO) {
                api.translate(request)
            }
            if (response.isSuccessful) {
                val translation = response.body()?.translations?.firstOrNull()
                val translatedText = translation?.text ?: ""
                val detectedLanguage = translation?.detectedLanguageCode
                Result.success(TranslationResult(translatedText, detectedLanguage))
            } else {
                val errorMessage =
                    "Translation failed with code: ${response.code()} - ${response.message()}"
                Log.e(TAG, "Error Details: $errorMessage")
                Result.failure(Exception(errorMessage))
            }
        } catch (e: Exception) {
            val errorMessage = "Exception: ${e.message}"
            Log.e(TAG, "Error Details: $errorMessage")
            Result.failure(Exception(errorMessage))
        }
    }

    override suspend fun getWordInfo(
        word: String, sourceLanguage: String, targetLanguage: String
    ): Flow<Result<Word>> = flow {
        try {
            val prompt = """
            You are a language learning assistant with deep expertise in linguistics. I need detailed and comprehensive information about the word "$word" in $sourceLanguage language, with translations in $targetLanguage. Provide the information in strict JSON format as follows:
            {
              "original": "$word",
              "translation": "translated word in $targetLanguage (provide the most common and natural translation)",
              "transcription": "phonetic transcription in IPA format (e.g., /ˈæpəl/ for 'apple')",
              "partOfSpeech": "noun/verb/adjective/adverb/pronoun/preposition/conjunction/interjection/etc.",
              "isRegular": true/false (for verbs, indicate if it's regular; set to null for non-verbs)",
              "forms": [
                {
                  "tense": "Future Simple",
                  "usage": "used with tomorrow, next week/month",
                  "form": "form for Future Simple (e.g., 'will play')",
                  "example": "example sentence in Future Simple (e.g., 'I will play football tomorrow.')"
                },
                {
                  "tense": "Future Continuous",
                  "usage": "used with at ... o'clock",
                  "form": "form for Future Continuous (e.g., 'will be playing')",
                  "example": "example sentence in Future Continuous (e.g., 'I will be playing football at 5 o'clock.')"
                },
                {
                  "tense": "Future Perfect",
                  "usage": "used with by (next month), already",
                  "form": "form for Future Perfect (e.g., 'will have played')",
                  "example": "example sentence in Future Perfect (e.g., 'I will have played football by next month.')"
                },
                {
                  "tense": "Future Perfect Continuous",
                  "usage": "used with for, when, by",
                  "form": "form for Future Perfect Continuous (e.g., 'will have been playing')",
                  "example": "example sentence in Future Perfect Continuous (e.g., 'I will have been playing football for 2 hours by then.')"
                },
                {
                  "tense": "Present Simple",
                  "usage": "used with usually, often",
                  "form": "form for Present Simple (e.g., 'play/plays')",
                  "example": "example sentence in Present Simple (e.g., 'I play football every day.')"
                },
                {
                  "tense": "Present Continuous",
                  "usage": "used with now, at the moment",
                  "form": "form for Present Continuous (e.g., 'is/are playing')",
                  "example": "example sentence in Present Continuous (e.g., 'I am playing football now.')"
                },
                {
                  "tense": "Present Perfect",
                  "usage": "used with already, never, ever, not yet, just",
                  "form": "form for Present Perfect (e.g., 'have/has played')",
                  "example": "example sentence in Present Perfect (e.g., 'I have just played football.')"
                },
                {
                  "tense": "Present Perfect Continuous",
                  "usage": "used with since, for, how long",
                  "form": "form for Present Perfect Continuous (e.g., 'have/has been playing')",
                  "example": "example sentence in Present Perfect Continuous (e.g., 'I have been playing football for 2 hours.')"
                },
                {
                  "tense": "Past Simple",
                  "usage": "used with yesterday, last year, ago",
                  "form": "form for Past Simple (e.g., 'played')",
                  "example": "example sentence in Past Simple (e.g., 'I played football yesterday.')"
                },
                {
                  "tense": "Past Continuous",
                  "usage": "used with from ... till ... (yesterday)",
                  "form": "form for Past Continuous (e.g., 'was/were playing')",
                  "example": "example sentence in Past Continuous (e.g., 'I was playing football yesterday.')"
                },
                {
                  "tense": "Past Perfect",
                  "usage": "used with before, when, already, by the time",
                  "form": "form for Past Perfect (e.g., 'had played')",
                  "example": "example sentence in Past Perfect (e.g., 'I had played football by the time you arrived.')"
                },
                {
                  "tense": "Past Perfect Continuous",
                  "usage": "used with when, for",
                  "form": "form for Past Perfect Continuous (e.g., 'had been playing')",
                  "example": "example sentence in Past Perfect Continuous (e.g., 'I had been playing football for 2 hours when you arrived.')"
                }
              ],
              "examples": ["example sentence 1", "example sentence 2", "example sentence 3", "example sentence 4", "example sentence 5"],
              "exampleTranslations": ["translation of example 1 in $targetLanguage", "translation of example 2 in $targetLanguage", "translation of example 3 in $targetLanguage", "translation of example 4 in $targetLanguage", "translation of example 5 in $targetLanguage"],
              "synonyms": ["synonym1", "synonym2", "synonym3", "synonym4", "synonym5"],
              "synonymTranslations": ["translation of synonym1 in $targetLanguage", "translation of synonym2 in $targetLanguage", "translation of synonym3 in $targetLanguage", "translation of synonym4 in $targetLanguage", "translation of synonym5 in $targetLanguage"],
              "phrases": ["phrase1", "phrase2", "phrase3", "phrase4", "phrase5"],
              "phraseTranslations": ["translation of phrase1 in $targetLanguage", "translation of phrase2 in $targetLanguage", "translation of phrase3 in $targetLanguage", "translation of phrase4 in $targetLanguage", "translation of phrase5 in $targetLanguage"]
            }
            Ensure all fields are present, even if empty (use empty arrays or null where applicable). For example:
            - If the word has no synonyms, set "synonyms" to [] and "synonymTranslations" to [].
            - If the word is not a verb, set "isRegular" to null and "forms" to [].
            - If the word has no associated phrases, set "phrases" to [] and "phraseTranslations" to [].
            Focus on providing natural, commonly used, and contextually relevant information. For example sentences, ensure they δ varied (e.g., declarative, interrogative, different tenses) and useful for language learners. For synonyms, prioritize the most frequently used ones. For phrases, include the most popular and practical expressions.
            Return ONLY the JSON object, without any additional text, Markdown, code blocks (like ```json), or explanations. Do not wrap the JSON in any formatting.
            """.trimIndent()

            val systemMessage = MessageDto(
                role = "system",
                content = "Это чат для общения на иностранном языке. Ты полезный ассистент и собеседник, который помогает пользователям практиковать язык."
            )
            val messageDtos = listOf(systemMessage, MessageDto(role = "user", content = prompt))

            val request = ChatRequestDto(
                model = "deepseek/deepseek-chat-v3-0324:free",
                messages = messageDtos,
                stream = false,
                transforms = if (messageDtos.size > 50) listOf("middle-out") else null,
                maxTokens = 500,
                temperature = 0.7f
            )

            // Выполняем сетевой запрос в IO-потоке
            val response = withContext(Dispatchers.IO) {
                aiApiDataSource.getChatResponse(request)
            }
            val rawResponse = response.choices?.firstOrNull()?.message?.content ?: ""

            Log.d(TAG, "Сырой ответ от ИИ: $rawResponse")

            if (rawResponse.isBlank()) {
                Log.e(TAG, "Ответ от ИИ пустой")
                emit(Result.failure(Exception("Ответ от ИИ пустой")))
                return@flow
            }

            val cleanedResponse =
                rawResponse.replace("```json", "").replace("```", "").replace(Regex("^\\s*\\n"), "")
                    .replace(Regex("\\n\\s*\$"), "").trim()

            Log.d(TAG, "Очищенный ответ: $cleanedResponse")

            // Парсим JSON
            val wordDetails = try {
                Gson().fromJson(cleanedResponse, Word::class.java)
            } catch (e: JsonSyntaxException) {
                Log.e(TAG, "Ошибка парсинга JSON: ${e.message}", e)
                emit(Result.failure(Exception("Ошибка парсинга ответа от ИИ: ${e.message}")))
                return@flow
            }

            // Проверяем минимальную корректность данных
            if (wordDetails.original.isBlank() || wordDetails.partOfSpeech == null) {
                Log.e(TAG, "Некорректные данные о слове: $wordDetails")
                emit(Result.failure(Exception("Некорректные данные о слове от ИИ")))
                return@flow
            }

            val isVerb = wordDetails.partOfSpeech.lowercase() == "verb"
            val completeWord = wordDetails.copy(
                id = 0,
                isLearned = false,
                sourceLanguage = sourceLanguage,
                targetLanguage = targetLanguage,
                firebaseId = null,
                interval = 0,
                repetitions = 0,
                easeFactor = 2.5f,
                dueDate = LocalDate.now().toString(),
                lastReviewed = null,
                forms = if (!isVerb && wordDetails.forms == null) emptyList() else wordDetails.forms
                    ?: emptyList(),
                isRegular = if (!isVerb && wordDetails.isRegular == null) null else wordDetails.isRegular
            )

            Log.d(TAG, "Эмитируем слово: $completeWord")
            emit(Result.success(completeWord))
        } catch (e: Exception) {
            Log.e(TAG, "Ошибка получения данных: ${e.message}", e)
            emit(Result.failure(Exception("Ошибка получения данных о слове: ${e.message}")))
        }
    }
}