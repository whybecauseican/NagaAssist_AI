# NagaAssist Setup Guide

## Prerequisites

1. Android Studio (latest version)
2. OpenAI API Key

## Setup Instructions

### 1. Configure OpenAI API Key

Add your OpenAI API key to `local.properties` file in the project root:

```
OPENAI_API_KEY=your_openai_api_key_here
```

**Important:** Never commit your API key to version control. The `local.properties` file is already in `.gitignore`.

### 2. Build and Run

1. Open the project in Android Studio
2. Sync Gradle files
3. Build the project
4. Run on an emulator or physical device

## Project Structure

- `data/` - Data layer (Room database, API services, repositories)
- `domain/` - Domain layer (models, use cases, repository interfaces)
- `ui/` - Presentation layer (Compose screens, ViewModels, components)
- `di/` - Dependency injection modules (Hilt)

## Features Implemented

### Core Features (MVP)
1. ✅ Health Services Navigator (Conversational Chat)
2. ✅ Program & Service Finder
3. ✅ Step-by-Step Requirements Guide
4. ✅ Health Facility Locator
5. ✅ Language-Friendly Responses
6. ✅ Privacy-First Design

### Support Features
7. ✅ Smart Follow-Up Questions
8. ✅ Emergency Guidance Mode
9. ✅ Frequently Asked Health Questions

### Optional Features
10. ✅ Printable Checklist Generator
11. ✅ Health Service Analytics (Anonymous)

### Additional Features
- ✅ Emergency Pre-Alert & Preparation Mode
- ✅ Emergency Contact Hub
- ✅ Smart Reminder Generator
- ✅ Emergency Travel Checklist

## Database

The app uses Room database for local storage. To migrate to a remote database later:

1. Create remote API interfaces matching repository contracts
2. Implement remote repository with same interface
3. Update dependency injection to use remote implementation

## Notes

- All chat conversations are privacy-compliant (no personal data stored)
- Default language is Filipino, can be switched to English
- Analytics are completely anonymous

