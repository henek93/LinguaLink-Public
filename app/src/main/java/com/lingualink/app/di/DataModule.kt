package com.lingualink.app.di

import android.content.ContentResolver
import android.content.Context
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.room.Room
import androidx.work.WorkManager
import com.lingualink.app.data.local.AppDatabase
import com.lingualink.app.data.local.book.BookDao
import com.lingualink.app.data.repositories.BookRepositoryImpl
import com.lingualink.app.data.repositories.ChatRepositoryImpl
import com.lingualink.app.data.repositories.ChatsRepositoryImpl
import com.lingualink.app.data.repositories.CollectionRepositoryImpl
import com.lingualink.app.data.repositories.DictionaryRepositoryImpl
import com.lingualink.app.data.repositories.FirebaseAuthRepository
import com.lingualink.app.data.repositories.NetworkRepositoryImpl
import com.lingualink.app.data.repositories.RequestLimitRepositoryImpl
import com.lingualink.app.data.repositories.TranslationRepositoryImpl
import com.lingualink.app.data.source.AiApiDataSource
import com.lingualink.app.data.source.FirebaseCollectionDataSource
import com.lingualink.app.data.source.FirebaseDataSource
import com.lingualink.app.data.source.FirebaseDictionaryDataSource
import com.lingualink.app.data.translate.YandexTranslateApi
import com.lingualink.app.domain.repository.AuthRepository
import com.lingualink.app.domain.repository.BookRepository
import com.lingualink.app.domain.repository.ChatRepository
import com.lingualink.app.domain.repository.ChatsRepository
import com.lingualink.app.domain.repository.CollectionRepository
import com.lingualink.app.domain.repository.DictionaryRepository
import com.lingualink.app.domain.repository.NetworkRepository
import com.lingualink.app.domain.repository.RequestLimitRepository
import com.lingualink.app.domain.repository.TranslationRepository
import com.lingualink.app.domain.useCase.dictionary.collection.CollectionUseCases
import com.lingualink.app.utils.SpacedRepetitionScheduler
import com.lingualink.app.utils.TextToSpeechUtil
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.gson.Gson
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import retrofit2.Retrofit
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DataModule {

    @Provides
    @Singleton
    fun provideGson(): Gson = Gson()

    @Provides
    @Singleton
    fun provideRequestLimitRepository(@ApplicationContext context: Context): RequestLimitRepository {
        return RequestLimitRepositoryImpl(context)
    }

    @Provides
    @Singleton
    fun provideAppDatabase(@ApplicationContext context: Context): AppDatabase {
        return Room.databaseBuilder(
            context, AppDatabase::class.java, "lingualink_db"
        ).fallbackToDestructiveMigration().build()
    }

    @Provides
    @Singleton
    fun provideFirebaseAuth(): FirebaseAuth = FirebaseAuth.getInstance()

    @Provides
    @Singleton
    fun provideFirebaseFirestore(): FirebaseFirestore = FirebaseFirestore.getInstance()

    @Provides
    @Singleton
    fun provideNetworkRepository(@ApplicationContext context: Context): NetworkRepository =
        NetworkRepositoryImpl(context)

    @Provides
    @Singleton
    fun provideFirebaseDictionaryDataSource(
        firebaseAuth: FirebaseAuth, firebaseFirestore: FirebaseFirestore
    ): FirebaseDictionaryDataSource = FirebaseDictionaryDataSource(firebaseAuth, firebaseFirestore)


    @Provides
    @Singleton
    fun provideContentResolver(@ApplicationContext context: Context): ContentResolver =
        context.contentResolver

    @Provides
    @Singleton
    fun provideFirebaseCollectionDataSource(
        firebaseAuth: FirebaseAuth,
        firebaseFirestore: FirebaseFirestore,
        authRepository: AuthRepository
    ): FirebaseCollectionDataSource =
        FirebaseCollectionDataSource(firebaseAuth, firebaseFirestore, authRepository)

    @Provides
    @Singleton
    fun provideTextToSpeechUtil(@ApplicationContext context: Context): TextToSpeechUtil {
        return TextToSpeechUtil(context)
    }

    @Provides
    @Singleton
    fun provideSpacedRepetitionScheduler(): SpacedRepetitionScheduler = SpacedRepetitionScheduler()

    @Provides
    @Singleton
    fun provideBookDao(db: AppDatabase): BookDao = db.bookDao()

    @Provides
    @Singleton
    fun providedBookRepository(
        bookDao: BookDao
    ): BookRepository = BookRepositoryImpl(bookDao)


    @Provides
    @Singleton
    fun provideWorkManager(@ApplicationContext context: Context): WorkManager =
        WorkManager.getInstance(context)

    @RequiresApi(Build.VERSION_CODES.O)
    @Provides
    @Singleton
    fun provideDictionaryRepository(
        db: AppDatabase,
        firebaseDictionaryDataSource: FirebaseDictionaryDataSource,
        networkRepository: NetworkRepository,
        authRepository: AuthRepository,
        spacedRepetitionScheduler: SpacedRepetitionScheduler,
        workManager: WorkManager,
        gson: Gson
    ): DictionaryRepository = DictionaryRepositoryImpl(
        db,
        firebaseDictionaryDataSource,
        networkRepository,
        authRepository,
        spacedRepetitionScheduler,
        workManager,
        gson
    )

    @RequiresApi(Build.VERSION_CODES.O)
    @Provides
    @Singleton
    fun provideCollectionRepository(
        db: AppDatabase,
        networkRepository: NetworkRepository,
        authRepository: AuthRepository,
        workManager: WorkManager,
        gson: Gson
    ): CollectionRepository = CollectionRepositoryImpl(
        db, networkRepository, authRepository, workManager, gson
    )

    @Provides
    @Singleton
    fun provideCollectionUseCases(repository: CollectionRepository): CollectionUseCases =
        CollectionUseCases(repository)

    @RequiresApi(Build.VERSION_CODES.O)
    @Provides
    @Singleton
    fun provideAuthRepository(
        firebaseAuth: FirebaseAuth,
        db: AppDatabase,
        firebaseFirestore: FirebaseFirestore,
        @ApplicationContext context: Context
    ): AuthRepository = FirebaseAuthRepository(firebaseAuth, db, firebaseFirestore, context)

    @Provides
    @Singleton
    fun provideChatsRepository(firebaseFirestore: FirebaseFirestore): ChatsRepository =
        ChatsRepositoryImpl(firebaseFirestore)

    @RequiresApi(Build.VERSION_CODES.O)
    @Provides
    @Singleton
    fun provideTranslationRepository(
        api: YandexTranslateApi, aiApiDataSource: AiApiDataSource
    ): TranslationRepository = TranslationRepositoryImpl(api, aiApiDataSource)

    @RequiresApi(Build.VERSION_CODES.O)
    @Provides
    @Singleton
    fun provideChatRepository(
        firebaseDataSource: FirebaseDataSource, aiApiDataSource: AiApiDataSource
    ): ChatRepository = ChatRepositoryImpl(firebaseDataSource, aiApiDataSource)

    @RequiresApi(Build.VERSION_CODES.O)
    @Provides
    @Singleton
    fun provideFirebaseDataSource(): FirebaseDataSource = FirebaseDataSource()

    @Provides
    @Singleton
    fun provideAiApiDataSource(): AiApiDataSource = AiApiDataSource()

    @Provides
    @Singleton
    fun provideYandexTranslateApi(retrofit: Retrofit): YandexTranslateApi =
        retrofit.create(YandexTranslateApi::class.java)
}