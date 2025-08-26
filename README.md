# LinguaLink - AI-Powered Language Learning App

LinguaLink is a comprehensive Android application for language learning that combines AI chatbots, translation services, book reading, and vocabulary management.

## 🌟 Features

- **AI Chatbots**: Interactive conversations with AI for language practice (OpenRouter API)
- **Smart Translator**: Yandex Translate API integration with auto-detection
- **Digital Library**: EPUB/PDF reading with in-text translation
- **Personal Dictionary**: Spaced repetition system with flashcards
- **Multi-language Support**: 8 language interface (English, Russian, German, Spanish, French, Japanese, Korean, Chinese)
- **Cloud Sync**: Firebase integration with offline support
- **Modern UI**: Material Design 3 with dark/light theme support

## 🏗️ Tech Stack

- **Language**: Kotlin
- **UI Framework**: Jetpack Compose
- **Architecture**: Clean Architecture (MVVM)
- **Database**: Room (local), Firebase Firestore (cloud)
- **Dependency Injection**: Dagger Hilt
- **Networking**: Retrofit, OkHttp, Server-Sent Events
- **Authentication**: Firebase Auth with Google Sign-In
- **File Processing**: PDFBox for PDF, epublib for EPUB

## 🚀 Setup Instructions

### Prerequisites

- Android Studio Arctic Fox or newer
- JDK 11 or 17
- Android SDK with API level 26+

### 1. Clone the Repository

```bash
git clone https://github.com/yourusername/LinguaLink.git
cd LinguaLink
```

### 2. API Keys Configuration

#### 2.1 Yandex Translate API
1. Go to [Yandex Cloud Console](https://console.cloud.yandex.com/)
2. Create a new project or select existing
3. Enable Translate API
4. Create API key in IAM section
5. Copy the API key

#### 2.2 OpenRouter API
1. Visit [OpenRouter](https://openrouter.ai/)
2. Sign up for an account
3. Go to [API Keys](https://openrouter.ai/keys)
4. Create new API key
5. Copy the API key

#### 2.3 Firebase Setup
1. Go to [Firebase Console](https://console.firebase.google.com/)
2. Create a new project
3. Add Android app with package name: `com.lingualink.app`
4. Download `google-services.json`
5. Enable Authentication (Email/Password and Google)
6. Enable Firestore Database
7. Set up Firestore rules (see below)

### 3. Configuration Files

#### 3.1 Create gradle.properties
Copy `gradle.properties.template` to `gradle.properties` and fill in your API keys:

```properties
yandexTranslateApiKey=YOUR_YANDEX_API_KEY
openRouterKey=YOUR_OPENROUTER_API_KEY
```

#### 3.2 Setup Firebase
1. Copy `app/google-services.json.template` to `app/google-services.json`
2. Replace with your downloaded Firebase configuration file

### 4. Firestore Database Rules

Set up these rules in your Firebase Console:

```javascript
rules_version = '2';
service cloud.firestore {
  match /databases/{database}/documents {
    // Users can read/write their own data
    match /users/{userId} {
      allow read, write: if request.auth != null && request.auth.uid == userId;
      
      // User's dictionaries
      match /dictionaries/{document=**} {
        allow read, write: if request.auth != null && request.auth.uid == userId;
      }
      
      // User's chats
      match /chats/{document=**} {
        allow read, write: if request.auth != null && request.auth.uid == userId;
      }
      
      // User's collections
      match /collections/{document=**} {
        allow read, write: if request.auth != null && request.auth.uid == userId;
      }
    }
  }
}
```

### 5. Build and Run

```bash
./gradlew build
./gradlew installDebug
```

## 📱 App Structure

```
app/src/main/java/com/lingualink/app/
├── data/           # Data sources, repositories, API clients
├── domain/         # Business logic, use cases, entities
├── presentation/   # UI screens and ViewModels
├── navigation/     # Navigation graphs
├── di/             # Dependency injection modules
├── theme/          # Compose themes
├── utils/          # Utility classes
└── workers/        # Background tasks
```

## 🔧 Key Dependencies

- Jetpack Compose BOM
- Hilt 2.51.1
- Room Database
- Retrofit + OkHttp
- Firebase BOM
- Coil (Image loading)
- PDFBox Android
- Yandex Mobile Ads

## 🌐 Localization

The app supports 8 languages with full localization:
- English (default)
- Russian
- German
- Spanish
- French
- Japanese
- Korean
- Chinese

## 🔐 Security Notes

- API keys are stored in `gradle.properties` (not tracked in git)
- Firebase configuration in `google-services.json` (not tracked in git)
- Use environment variables for CI/CD
- Consider using Android Keystore for production builds

## 📄 License

This project is licensed under the MIT License - see the [LICENSE](LICENSE) file for details.

## 🤝 Contributing

1. Fork the project
2. Create your feature branch (`git checkout -b feature/amazing-feature`)
3. Commit your changes (`git commit -m 'Add some amazing feature'`)
4. Push to the branch (`git push origin feature/amazing-feature`)
5. Open a Pull Request

## 📞 Support

If you have any questions or issues, please open an issue on GitHub.

## 🔮 Future Features

- [ ] Speech recognition for pronunciation practice
- [ ] Offline translation capabilities
- [ ] Advanced analytics and progress tracking
- [ ] Community features and language exchange
- [ ] More file format support (MOBI, AZW)

---

**Note**: Remember to keep your API keys secure and never commit them to version control!