# 🏥 NagaAssist

<div align="center">

**An AI-powered health services navigation app for Naga City, Camarines Sur, Philippines**

[![Kotlin](https://img.shields.io/badge/Kotlin-1.9.0-blue.svg)](https://kotlinlang.org/)
[![Android](https://img.shields.io/badge/Android-API%2024%2B-green.svg)](https://developer.android.com)
[![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-2024.09.00-orange.svg)](https://developer.android.com/jetpack/compose)
[![License](https://img.shields.io/badge/License-MIT-yellow.svg)](LICENSE)

</div>

---

## 📱 Overview

**NagaAssist** is a comprehensive mobile application designed to help residents of Naga City, Camarines Sur navigate and access local health services efficiently. The app combines AI-powered conversational assistance with location-based services to provide personalized health service guidance.

### Key Highlights

- 🤖 **AI-Powered Chat Assistant** - Get instant, conversational guidance about health services
- 📍 **Smart Facility Locator** - Find the nearest health facilities with interactive maps
- 🏥 **Health Program Finder** - Discover available health programs and their requirements
- 🚨 **Emergency Features** - Quick access to emergency contacts and pre-alert preparation
- 🌐 **Bilingual Support** - Available in Filipino and English
- 🔒 **Privacy-First Design** - No personal data stored, completely anonymous analytics

---

## ✨ Features

### Core Features

1. **💬 Health Services Navigator (Conversational Chat)**
   - AI-powered chat interface using OpenAI GPT
   - Context-aware responses based on user location
   - Smart follow-up questions
   - Conversation history management
   - Voice input support

2. **🏥 Program & Service Finder**
   - Browse available health programs in Naga City
   - Filter programs by category
   - Detailed program information and eligibility

3. **📋 Step-by-Step Requirements Guide**
   - Comprehensive requirements checklist for each program
   - Printable checklist generator
   - Progress tracking

4. **📍 Health Facility Locator**
   - Interactive map using OpenStreetMap
   - Find nearest health facilities based on user location
   - Distance calculation and sorting
   - Facility details and contact information

5. **🌐 Language-Friendly Responses**
   - Default language: Filipino
   - Switch to English anytime
   - Context-aware language responses

6. **🔒 Privacy-First Design**
   - No personal data stored in conversations
   - Anonymous analytics only
   - Local data storage with Room database

### Support Features

7. **❓ Frequently Asked Questions (FAQ)**
   - Common health service questions
   - Quick answers to frequent inquiries

8. **🚨 Emergency Guidance Mode**
   - Emergency contact hub
   - Pre-alert preparation mode
   - Emergency travel checklist
   - Smart reminder generator

9. **📊 Health Service Analytics**
   - Anonymous usage statistics
   - Service popularity tracking
   - No personal identification

---

## 🛠️ Tech Stack

### Architecture
- **Clean Architecture** - Separation of concerns with data, domain, and UI layers
- **MVVM Pattern** - ViewModel-based state management
- **Repository Pattern** - Abstraction layer for data sources

### Core Technologies
- **Language**: Kotlin
- **UI Framework**: Jetpack Compose
- **Dependency Injection**: Hilt (Dagger)
- **Database**: Room (SQLite)
- **Networking**: Retrofit + OkHttp
- **Coroutines**: Kotlin Coroutines & Flow
- **Navigation**: Navigation Compose
- **Maps**: OpenStreetMap (osmdroid)
- **AI**: OpenAI API (GPT)

### Key Libraries
- **Jetpack Compose BOM**: 2024.09.00
- **Room**: 2.6.1
- **Retrofit**: 2.9.0
- **Hilt**: 2.51.1
- **Navigation Compose**: 2.8.0
- **Lifecycle**: 2.10.0
- **DataStore**: 1.1.1

---

## 📋 Prerequisites

Before you begin, ensure you have:

- **Android Studio** (latest version recommended)
- **JDK 11** or higher
- **OpenAI API Key** - Get one from [OpenAI Platform](https://platform.openai.com/)
- **Android Device/Emulator** with API 24+ (Android 7.0+)

---

## 🚀 Getting Started

### 1. Clone the Repository

```bash
git clone https://github.com/yourusername/NagaAssist.git
cd NagaAssist
```

### 2. Configure OpenAI API Key

Create a `local.properties` file in the project root (if it doesn't exist) and add your OpenAI API key:

```properties
OPENAI_API_KEY=your_openai_api_key_here
```

**⚠️ Important Security Note:**
- Never commit your API key to version control
- The `local.properties` file is already in `.gitignore`
- Remove any hardcoded API keys from `build.gradle.kts` before pushing to public repositories

### 3. Build and Run

1. Open the project in Android Studio
2. Wait for Gradle sync to complete
3. Build the project (`Build > Make Project`)
4. Run on an emulator or physical device (`Run > Run 'app'`)

---

## 📁 Project Structure

```
NagaAssist/
├── app/
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/com/example/nagaassist/
│   │   │   │   ├── data/              # Data Layer
│   │   │   │   │   ├── local/         # Room database, entities, DAOs
│   │   │   │   │   ├── remote/        # API services (OpenAI, Nominatim, OSRM)
│   │   │   │   │   └── repository/    # Repository implementations
│   │   │   │   ├── domain/            # Domain Layer
│   │   │   │   │   ├── model/         # Domain models
│   │   │   │   │   ├── repository/    # Repository interfaces
│   │   │   │   │   └── usecase/       # Business logic use cases
│   │   │   │   ├── ui/                # Presentation Layer
│   │   │   │   │   ├── components/    # Reusable UI components
│   │   │   │   │   ├── navigation/    # Navigation setup
│   │   │   │   │   ├── screens/       # Compose screens
│   │   │   │   │   ├── theme/         # App theme and styling
│   │   │   │   │   └── viewmodel/     # ViewModels
│   │   │   │   ├── di/                # Dependency Injection (Hilt modules)
│   │   │   │   ├── util/              # Utility classes
│   │   │   │   ├── MainActivity.kt
│   │   │   │   └── NagaAssistApplication.kt
│   │   │   └── res/                   # Resources (layouts, strings, etc.)
│   │   └── test/                      # Unit tests
│   └── build.gradle.kts
├── gradle/
│   └── libs.versions.toml             # Dependency version catalog
├── build.gradle.kts                  # Root build file
├── settings.gradle.kts
└── README.md
```

---

## 🏗️ Architecture Overview

The app follows **Clean Architecture** principles with three main layers:

### Data Layer
- **Local**: Room database for offline storage
- **Remote**: API services for OpenAI, Nominatim (geocoding), and OSRM (routing)
- **Repository Implementations**: Bridge between domain and data sources

### Domain Layer
- **Models**: Business entities (ChatMessage, HealthFacility, etc.)
- **Repository Interfaces**: Contracts for data operations
- **Use Cases**: Business logic and orchestration

### Presentation Layer
- **UI Components**: Reusable Compose components
- **Screens**: Full-screen composables
- **ViewModels**: State management and UI logic
- **Navigation**: Screen routing and navigation graph

---

## 🔐 Security & Privacy

### Data Privacy
- ✅ No personal information stored in chat conversations
- ✅ Anonymous analytics only
- ✅ Local data storage (Room database)
- ✅ No user tracking or identification

### API Security
- ✅ API keys stored in `local.properties` (not committed)
- ✅ BuildConfig used for API key injection
- ⚠️ **Important**: Remove any hardcoded API keys before public release

---

## 🗺️ Key Features Deep Dive

### AI Chat Assistant
- Uses OpenAI GPT for natural language understanding
- Context-aware responses based on:
  - User location (for nearest facility recommendations)
  - Available health programs
  - Nearby health facilities
- Supports both Filipino and English languages
- Conversation history management

### Facility Locator
- OpenStreetMap integration for map display
- Nominatim API for geocoding and reverse geocoding
- OSRM API for route calculation
- Distance-based sorting of facilities
- Location permissions for accurate positioning

### Health Programs
- Comprehensive database of health programs
- Category-based filtering
- Requirements checklist for each program
- Printable checklist generation

---

## 🧪 Testing

The project includes:
- Unit tests (in `src/test/`)
- Android instrumentation tests (in `src/androidTest/`)

Run tests:
```bash
./gradlew test              # Unit tests
./gradlew connectedAndroidTest  # Instrumentation tests
```

---

## 📝 Configuration

### Minimum Requirements
- **Min SDK**: 24 (Android 7.0)
- **Target SDK**: 36
- **Compile SDK**: 36

### Permissions
- `INTERNET` - For API calls
- `ACCESS_NETWORK_STATE` - Network connectivity check
- `ACCESS_FINE_LOCATION` - Precise location for facility finder
- `ACCESS_COARSE_LOCATION` - Approximate location
- `RECORD_AUDIO` - Voice input for chat

---

## 🤝 Contributing

Contributions are welcome! Please feel free to submit a Pull Request.

1. Fork the repository
2. Create your feature branch (`git checkout -b feature/AmazingFeature`)
3. Commit your changes (`git commit -m 'Add some AmazingFeature'`)
4. Push to the branch (`git push origin feature/AmazingFeature`)
5. Open a Pull Request

---

## 📄 License

This project is licensed under the MIT License - see the [LICENSE](LICENSE) file for details.

---

## 👥 Authors

- **Your Name** - *Initial work*

---

## 🙏 Acknowledgments

- Naga City Health Department for program information
- OpenAI for GPT API
- OpenStreetMap community for free map data
- Android Jetpack team for excellent libraries

---

## 📞 Support

For issues, questions, or suggestions:
- Open an issue on GitHub
- Contact: [your-email@example.com]

---

## 🔮 Future Enhancements

- [ ] Offline mode with cached data
- [ ] Push notifications for reminders
- [ ] Multi-language support expansion
- [ ] Integration with government health systems
- [ ] Appointment booking system
- [ ] Telemedicine integration
- [ ] Health records management

---

<div align="center">

**Made with ❤️ for Naga City residents**

</div>

