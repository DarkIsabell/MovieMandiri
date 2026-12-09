# Capstone Movie

Android Movie Explorer application built with Kotlin, XML, Retrofit, Room, and Clean Architecture.

## Getting Started

### 1. Clone Repository

```bash
git clone https://github.com/DarkIsabell/MovieMandiri.git
```

### 2. Configure Local Properties

Before running the application, create a `local.properties` file in the root project directory.

Add the following configuration:

```properties
BASE_URL="https://api.themoviedb.org/3/"
TOKEN="eyJhbGciOiJIUzI1NiJ9.eyJhdWQiOiI4MGFhYTA5YWUyMGE4MDJlNjIyN2ZkM2I0OWIwNmVjOSIsIm5iZiI6MTU2Mzg4MzA1NS41MjEsInN1YiI6IjVkMzZmNjJmYWI2ODQ5MDAwZjg1NzdlMSIsInNjb3BlcyI6WyJhcGlfcmVhZCJdLCJ2ZXJzaW9uIjoxfQ.v98X0OD9FWXParBtsL_2_pa6GNchamQfaHkmWC7RVxM"
```


**Important:**
- Make sure `local.properties` is located in the project root directory.
- Do not commit `local.properties` to the Git repository.
- Keep your API key private.

### 3. Sync Gradle

Open the project in Android Studio and wait for Gradle Sync to complete.

### 4. Run the Application

Select the desired emulator or Android device and click Run.

## Requirements

- Android Studio
- JDK compatible with the configured Gradle version
- Android SDK
- TMDB API Key

## Tech Stack

- Kotlin
- XML Layout
- Clean Architecture
- MVVM
- Retrofit
- Room Database
- Kotlin Coroutines & Flow
- Koin
