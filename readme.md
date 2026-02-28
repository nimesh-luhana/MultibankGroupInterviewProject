📈 **Stock Tracker**

A real-time stock monitoring app built with Jetpack Compose and WebSockets, focusing on performance, clean architecture, and reactive state management.

⚡ **Quick Tech Stack**

Architecture: MVVM + Clean Architecture.

UI: 100% Jetpack Compose (Material 3).

Data: OkHttp WebSockets + SharedFlow for real-time updates.

DI: Hilt (Dagger).

Async: Kotlin Coroutines & Flow.

🔥 **Key Features**

Smart Sorting: List automatically sorts by Price (Descending) in the ViewModel before rendering.

Visual Feedback: Price flashes Green (Up) or Red (Down) for 1 second using Animatable.

Deep Link: Supports stocks://symbol/{symbol} to jump directly to details(provided the start is toggled on)

Dark Mode: Full support for Light/Dark themes using Material 3 semantic colors.

🧪 **Verified Testing (100% Pass)**

I implemented a robust testing suite to ensure the app is production-ready:

Unit Tests: Verified sorting logic and ViewModel state transitions using runTest.

UI Tests: Verified the "Start/Stop" flow and navigation using a custom HiltTestRunner.

To run tests:

Bash
./gradlew test connectedAndroidTest