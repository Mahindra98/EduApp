# Calc Quiz - Educational Math Game

Calc Quiz is a polished, professional Jetpack Compose Android application designed to help users improve their calculation skills through an engaging, image-based quiz interface. Featuring a modern dark-blue aesthetic, dynamic difficulty levels, and a robust local persistence system.

## 🚀 Features

-   **Dynamic Quiz Engine**: Questions are dynamically loaded from assets based on the selected difficulty level.
-   **Adaptive UI**: Fully responsive design that shifts to a "side-by-side" hemisphere layout in landscape mode for optimal viewing.
-   **Intelligent Logic**: The app automatically shuffles questions each session and extracts correct answers directly from asset filenames.
-   **Personalized Experience**: Users enter their name/ID to track their progress.
-   **Real-time Feedback**: Includes numeric input validation and instant audio-visual feedback (success 🎉 / error ❌) for every answer.
-   **Leaderboard**: A local SQLite database (Room DB) stores quiz history, allowing users to view and manage their past scores.
-   **Advanced Settings**:
    *   **Audio Toggles**: Enable/disable sound effects for correct and wrong answers.
    *   **Dark Mode**: Seamlessly switch between the signature Navy Blue and a deep Midnight Blue theme.
    *   **History Management**: Manually edit or delete specific database records directly from the settings menu.
    *   **Show Answer**: Option to reveal the correct answer only after a failed attempt.

## 🛠 Tech Stack

-   **Jetpack Compose**: Modern declarative UI framework.
-   **Material 3**: Google's latest design system for professional components and themes.
-   **Room Persistence**: Local SQLite database for offline data storage.
-   **Navigation Component**: Robust screen transitions and safe data passing.
-   **ViewModel & State**: Centralized state management using `rememberSaveable` to ensure progress survives screen rotations.
-   **Kotlin Coroutines**: For asynchronous database and asset loading.
-   **Audio APIs**: Integrated `ToneGenerator` for low-latency audio feedback.

## 📦 Project Structure

-   `com.example.eduapp.database`: Room Entity, DAO, and Database configuration.
-   `com.example.eduapp.screen`: Individual screen Composables (Landing, Game, Score, Settings).
-   `com.example.eduapp.viewmodel`: State management and business logic.
-   `com.example.eduapp.helper`: Utility functions for image processing and answer extraction.
-   `com.example.eduapp.ui.theme`: Global styling including color palettes and typography.

## 🧪 Testing

The project includes a comprehensive test suite:
-   **Unit Tests**: Validates core logic like answer extraction from asset paths.
-   **Instrumented Tests**: Verifies Room database CRUD operations (Insert, Delete, Read) in a sandbox environment.

## 📝 License

This project is licensed under the MIT License - see the LICENSE file for details.
