# News Pulse

A simple Android news app built with Kotlin and Jetpack Compose.

## Features

- Fetches headlines from News API
- Category filters
- Saves articles
- Shares articles
- Background refresh with WorkManager

## Setup

1. Get a free API key from https://newsapi.org/
2. Open `gradle.properties`
3. Add your key:

```properties
NEWS_API_KEY=your_key_here
```

4. Sync the project in Android Studio
5. Run the app

## Tech Used

- Kotlin
- Jetpack Compose
- Retrofit
- DataStore
- WorkManager
