# 🌍 Traveler - Travel Booking Application

A modern Android travel booking application built with **Kotlin**, **Jetpack Compose**, and **Firebase** featuring real-time synchronization between customer and owner apps.


##  Features

### Customer App
-  **Email Verification Authentication** - Secure email-based login
-  **Browse Destinations** - Horizontal scrolling location cards
-  **Book Destinations** - Send booking requests with one tap
-  **Real-time Status Updates** - See acceptance/rejection instantly without refresh
-  **Beautiful UI** - Modern Material 3 design matching Figma specifications

### Owner App
-  **Location Management** - Select and activate Kolkata/Bombay locations
-  **Real-time Request Handling** - Instant booking request notifications
-  **Background Notifications** - Receive requests even when app is closed
-  **Accept/Reject Functionality** - One-tap response to booking requests
-  **Instant Customer Updates** - Changes reflect immediately on customer side

---

##  Demo

### Customer App Flow
```
Splash → Onboarding → Email Verification → Home → Destination Details → Booking
```

### Owner App Flow
```
Search Locations → Select Location → Active → Receive Requests → Accept/Reject
```

---

##  Architecture

The app follows **Clean Architecture** with **MVVM** pattern:

```
┌─────────────────────────────────────┐
│     Presentation Layer              │
│  (UI + ViewModels + Navigation)     │
├─────────────────────────────────────┤
│       Domain Layer                  │
│  (Use Cases + Models + Interfaces)  │
├─────────────────────────────────────┤
│        Data Layer                   │
│ (Repositories + Firebase + Remote)  │
└─────────────────────────────────────┘
```

---

##  Tech Stack

### Core Technologies
- **Language**: Kotlin 1.9.20
- **UI Framework**: Jetpack Compose
- **Architecture**: Clean Architecture + MVVM
- **Dependency Injection**: Hilt/Dagger
- **Async**: Kotlin Coroutines + Flow

### Firebase Services
- **Authentication**: Email Link Authentication
- **Database**: Cloud Firestore (Real-time sync)
- **Cloud Messaging**: FCM for push notifications
- **Functions**: Cloud Functions (backend - see `functions/index.js`)

### Libraries
- **Navigation**: Navigation Compose
- **Image Loading**: Coil
- **Material Design**: Material 3
- **Logging**: Timber

---

## 📂 Project Structure

```
com.example.traveler/
├── customer/                      # Customer App Module
│   ├── presentation/
│   │   ├── splash/               # Splash screen
│   │   ├── onboarding/           # Onboarding screen
│   │   ├── auth/                 # Email verification
│   │   ├── home/                 # Destinations list
│   │   ├── details/              # Booking screen
│   │   └── navigation/           # Navigation graph
│   ├── domain/
│   │   ├── model/                # Domain models
│   │   ├── repository/           # Repository interface
│   │   └── usecase/              # Business logic
│   └── data/
│       └── repository/           # Repository implementation
│
├── owner/                         # Owner App Module
│   ├── presentation/
│   │   ├── search/               # Location search
│   │   ├── chats/                # Request handling
│   │   └── navigation/           # Navigation graph
│   ├── domain/
│   │   ├── model/                # Domain models
│   │   ├── repository/           # Repository interface
│   │   └── usecase/              # Business logic
│   ├── data/
│   │   └── repository/           # Repository implementation
│   └── service/
│       └── BookingNotificationService.kt  # FCM service
│
└── core/                          # Shared Module
    ├── di/                       # Dependency Injection
    ├── network/                  # Firebase Manager
    ├── ui/
    │   ├── theme/                # Theme, Colors, Typography
    │   └── components/           # Reusable UI components
    └── util/                     # Constants, Extensions, Resource

functions/                         # Firebase Cloud Functions
└── index.js                      # Backend logic (OTP system)
```

---

## 🚀 Getting Started

### Prerequisites

- **Android Studio**: Hedgehog (2023.1.1) or higher
- **JDK**: 17 or higher
- **Android SDK**: 34
- **Firebase Account**: For backend services
- **Minimum SDK**: 24 (Android 7.0)
- **Target SDK**: 34 (Android 14)

### Installation

1. **Clone the repository**
```bash
git clone https://github.com/pratish444/Traveler.git
cd Traveler
```

2. **Open in Android Studio**
```
File → Open → Select project folder
```

3. **Add `google-services.json`**
- Download from [Firebase Console](https://console.firebase.google.com/)
- Place in `app/` directory

4. **Sync Gradle**
```
File → Sync Project with Gradle Files
```

5. **Build and Run**
```bash
./gradlew clean
./gradlew assembleDebug
```

---

##  Firebase Setup

### Step 1: Create Firebase Project

1. Go to [Firebase Console](https://console.firebase.google.com/)
2. Create new project: **"Traveler"**
3. Add Android app with package name: `com.example.traveler`

### Step 2: Enable Services

#### Authentication
```
Firebase Console → Authentication → Sign-in method
→ Enable "Email/Password"
```

#### Firestore Database
```
Firebase Console → Firestore Database → Create Database
→ Production mode → Select location
```

**Collections to create:**
- `users` - User profiles
- `destinations` - Travel locations
- `booking_requests` - Booking data
- `active_locations` - Owner's active locations

#### Cloud Messaging
```
Firebase Console → Cloud Messaging
→ Note Server Key for notifications
```

### Step 3: Add Sample Data

Add destinations to Firestore:

```json
{
  "name": "Kolkata Reservoir",
  "location": "Kolkata, India",
  "city": "Kolkata",
  "imageUrl": "",
  "rating": 4.7,
  "reviewCount": 2498,
  "pricePerPerson": 894,
  "description": "Beautiful reservoir with scenic views.",
  "amenities": ["wifi", "food", "hotel", "car", "flight"],
  "ownerId": "owner_123"
}
```

---

## Email Verification Setup

The app uses **Firebase Email Link Authentication** (FREE - no Cloud Functions needed).

### How It Works

1. User enters email
2. Firebase sends verification link
3. User clicks link in email
4. App verifies and logs in
5. User accesses app features

### Configuration

Email link settings are in:
```kotlin
// CustomerRepositoryImpl.kt
val settings = ActionCodeSettings.newBuilder()
    .setUrl("https://traveler.page.link/login")
    .setHandleCodeInApp(true)
    .setAndroidPackageName("com.example.traveler", true, null)
    .build()
```

---

##  Cloud Functions (Optional - Backend)

The `functions/index.js` file contains **Email OTP system** that can be used instead of Email Link Auth.

### Features
- Send OTP via email
- Verify OTP with expiry (10 minutes)
- Resend OTP functionality
- Beautiful HTML email template

### To Deploy (Requires Blaze Plan)

```bash
# Install Firebase CLI
npm install -g firebase-tools

# Login
firebase login

# Initialize functions
firebase init functions

# Deploy
firebase deploy --only functions
```

**Note**: This requires upgrading to Firebase Blaze (Pay-as-you-go) plan.

---

##  Key Features Implementation

### 1. Real-time Booking Sync

**Customer Side:**
```kotlin
fun observeBookingStatus(requestId: String): Flow<BookingRequest?> {
    return firestore
        .collection("booking_requests")
        .document(requestId)
        .snapshots()
        .map { snapshot -> snapshot.toObject(BookingRequest::class.java) }
}
```

**Owner Side:**
```kotlin
fun observeBookingRequests(ownerId: String): Flow<List<BookingRequest>> {
    return firestore
        .collection("booking_requests")
        .whereEqualTo("ownerId", ownerId)
        .whereEqualTo("status", "pending")
        .addSnapshotListener { ... }
}
```





## Author

**Pratish**





---
