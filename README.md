# 📚 Bookpedia - Kotlin Multiplatform App

> **Note**: This project is originally copied from [Philipp Lackner's YouTube Channel](https://www.youtube.com/watch?v=WT9-4DXUqsM) for study purposes.

A cross-platform book discovery application built with **Kotlin Multiplatform (KMP)** and **Compose Multiplatform**, allowing users to search for books, view detailed information, and manage their favorite books.

## 🎯 Features

### Book Search
- Search books using the **Open Library API**
- Real-time search results
- Display book information:
  - Cover images
  - Title & authors
  - Average ratings with stars
  - Number of pages

### Book Details
- Comprehensive book information:
  - Synopsis/description
  - Available languages
  - Number of editions
  - First publish year
  - Ratings and page count
- Beautiful blurred background with book cover
- Favorite toggle functionality

### Favorites Management
- Mark/unmark books as favorites
- Persistent local storage using **Room Database**
- Dedicated favorites tab
- Real-time sync across app sessions

### User Interface
- **Search Results Tab**: Browse books from API searches
- **Favorites Tab**: View all saved favorite books
- Smooth navigation between list and detail screens
- Loading states and empty state messages
- Error handling with user-friendly messages

## 🏗️ Architecture

This project follows **Clean Architecture** principles with **MVVM** pattern:

```
📁 book/
├── domain/              # Business logic & entities
│   ├── Book.kt         # Core book model
│   └── BookRepository.kt
├── data/               # Data sources & implementations
│   ├── network/        # API calls (Ktor)
│   ├── database/       # Room database for favorites
│   ├── repository/     # Repository implementation
│   ├── mappers/        # DTO to Domain mapping
│   └── dto/            # Data transfer objects
└── presentation/       # UI layer (MVVM)
    ├── book_list/      # Search & favorites screen
    │   ├── BookListScreen.kt
    │   ├── BookListViewModel.kt
    │   ├── BookListState.kt
    │   └── components/
    └── book_detail/    # Book details screen
        ├── BookDetailScreen.kt
        ├── BookDetailViewModel.kt
        └── components/
```

### Modular UI Components

Components are broken down into small, reusable pieces following **SwiftUI ViewBuilder** patterns:

**BookListItem** - 10 focused components:
- `BookCoverImageLoader` - Async image loading with error states
- `BookDetailsColumn` - Book information container
- `BookTitleText`, `BookAuthorText` - Text displays
- `BookRatingDisplay`, `RatingStarIcon` - Rating components
- `NavigationArrowIcon` - Navigation indicator

**BookSearchBar** - 4 components:
- `SearchPlaceholderText` - Search hint
- `SearchLeadingIcon` - Search icon
- `ClearSearchButton` - Clear search functionality

**BookListScreen** - 15 well-organized components for better maintainability

## 🛠️ Technology Stack

### Platforms
- ✅ **Android** - Primary target
- ✅ **iOS** - iOS 64, ARM64, Simulator ARM64

### Key Libraries

| Library | Purpose | Version |
|---------|---------|---------|
| **Compose Multiplatform** | Shared declarative UI | Latest |
| **Ktor Client** | HTTP client for API requests | Latest |
| **Room Database** | Local SQLite database | Latest |
| **Koin** | Dependency injection | Latest |
| **Coil3** | Async image loading | v3.x |
| **Kotlinx Serialization** | JSON parsing | Latest |
| **Navigation Compose** | Screen navigation | Latest |
| **Lifecycle ViewModel** | State management | Latest |

## 📊 Data Flow

### Search Flow
```
User Search Input
    ↓
BookListViewModel
    ↓
BookRepository
    ↓
KtorRemoteBookDataSource → Open Library API
    ↓
SearchResponseDto → Book (Domain Model)
    ↓
BookListScreen → Display Results
```

### Favorites Flow
```
User Clicks Favorite
    ↓
BookDetailViewModel
    ↓
BookRepository
    ↓
FavoriteBookDao (Room) → Local SQLite Database
    ↓
Flow<List<Book>> → Real-time UI updates
```

## 🌐 API Integration

**Base URL**: `https://openlibrary.org`

### Endpoints:
1. **Search Books**: 
   ```
   GET /search.json?q={query}&limit={limit}&language=eng
   ```
   
2. **Book Details**: 
   ```
   GET /works/{bookId}.json
   ```
   
3. **Book Covers**: 
   ```
   https://covers.openlibrary.org/b/id/{coverId}-L.jpg
   ```

### Features:
- Custom JSON pretty-printing logger for debugging
- Thread-safe HTTP logging
- Error handling with sealed class hierarchy
- Automatic retry logic via Ktor

## 💾 Database Schema

Room Database with custom type converters:

```kotlin
@Entity
data class BookEntity(
    @PrimaryKey val id: String,
    val title: String,
    val imageUrl: String,
    val authors: List<String>,      // Custom TypeConverter
    val description: String?,
    val languages: List<String>,    // Custom TypeConverter
    val firstPublishYear: String?,
    val averageRating: Double?,
    val ratingCount: Int?,
    val numPages: Int?,
    val numEditions: Int
)
```

## 📱 Project Structure

### Multiplatform Setup

* `/composeApp` - Shared code across platforms
  - `commonMain` - Common Kotlin code for all targets
  - `androidMain` - Android-specific implementations
  - `iosMain` - iOS-specific implementations

* `/iosApp` - iOS application entry point
  - Contains iOS-specific SwiftUI code if needed

### Gradle Configuration

- **Min SDK**: Android API Level 24+
- **Target SDK**: Latest Android
- **Compile SDK**: Latest Android
- **JVM Target**: Java 11
- **iOS Targets**: x64, ARM64, Simulator ARM64

## 🚀 Getting Started

### Prerequisites
- Android Studio Hedgehog or later
- Xcode 15+ (for iOS development)
- JDK 11 or higher
- Kotlin 2.0+

### Running the Project

**Android:**
```bash
./gradlew :composeApp:installDebug
```

**iOS:**
```bash
# Open iosApp in Xcode
open iosApp/iosApp.xcodeproj
```

## 🎨 UI/UX Highlights

- **Material 3 Design** - Modern, consistent UI
- **Custom Color Palette** - Desert theme (SandYellow, DarkBlue, DesertWhite)
- **Smooth Animations** - AnimatedVisibility for UI elements
- **Responsive Layout** - Adapts to different screen sizes
- **Loading States** - Proper feedback for async operations
- **Error Handling** - User-friendly error messages

## 📝 Key Learnings

This project demonstrates:
- ✅ Kotlin Multiplatform architecture
- ✅ Clean Architecture with MVVM
- ✅ Compose Multiplatform UI development
- ✅ Network requests with Ktor
- ✅ Local persistence with Room
- ✅ Dependency injection with Koin
- ✅ Async image loading with Coil
- ✅ Navigation in Compose Multiplatform
- ✅ State management with StateFlow
- ✅ Component-based UI design

## 🙏 Credits

Originally created by **Philipp Lackner** for educational purposes.

**YouTube Tutorial**: [Kotlin Multiplatform Tutorial](https://www.youtube.com/watch?v=WT9-4DXUqsM)

This repository is used for study and learning purposes.

## 📄 License

This is an educational project. Please refer to the original tutorial for licensing information.

## 🔗 Resources

- [Kotlin Multiplatform Documentation](https://www.jetbrains.com/help/kotlin-multiplatform-dev/get-started.html)
- [Compose Multiplatform](https://www.jetbrains.com/lp/compose-multiplatform/)
- [Open Library API](https://openlibrary.org/developers/api)
- [Philipp Lackner's Channel](https://www.youtube.com/@PhilippLackner)

---

**Made with ❤️ using Kotlin Multiplatform**
