# DocBook - Doctor Booking Android App

A professional Native Android application for booking doctor appointments. Built with Kotlin, Jetpack Compose, and Firebase Realtime Database.

## Features

### For Patients
- Browse and search doctors by specialization
- View detailed doctor profiles (experience, qualification, fees, hospital)
- Book appointments with date and time slot selection
- View appointment history and status
- Cancel appointments
- Manage personal profile

### For Doctors
- Professional dashboard with appointment statistics
- Manage availability and profile information
- View incoming appointment requests
- Accept/reject appointment requests
- Mark appointments as completed

### General
- Secure authentication (Email/Password)
- Real-time appointment status tracking
- Material 3 Design with professional UI
- Clean MVVM architecture with Hilt DI

## Tech Stack

| Component | Technology |
|-----------|-----------|
| **Language** | Kotlin |
| **UI** | Jetpack Compose + Material 3 |
| **Architecture** | MVVM with Repository Pattern |
| **DI** | Dagger Hilt |
| **Navigation** | Jetpack Navigation Compose (Type-Safe) |
| **Backend** | Firebase Authentication + Realtime Database |
| **Build** | Gradle with Kotlin DSL |

## Project Structure

```
DoctorBookingApp/
├── app/
│   ├── src/main/
│   │   ├── java/com/doctorbooking/app/
│   │   │   ├── data/
│   │   │   │   ├── model/          # Data classes (Doctor, Patient, Appointment, User)
│   │   │   │   ├── remote/         # Firebase service (Auth + Realtime Database)
│   │   │   │   └── repository/     # (Optional) Repository layer
│   │   │   ├── di/                 # Hilt dependency injection module
│   │   │   ├── navigation/         # Screen routes + NavGraph
│   │   │   ├── ui/
│   │   │   │   ├── auth/           # Login, Register, RoleSelection screens
│   │   │   │   ├── doctor/         # Doctor dashboard, profile, appointments
│   │   │   │   ├── patient/        # Patient home, doctor detail, appointments, profile
│   │   │   │   ├── booking/        # Booking screen + ViewModel
│   │   │   │   ├── common/         # Shared UI components
│   │   │   │   └── theme/          # Colors, Typography, Theme
│   │   │   └── util/               # Constants
│   │   └── res/                    # Resources (strings, colors, themes, icons)
│   └── build.gradle.kts
├── build.gradle.kts
├── settings.gradle.kts
├── gradle/libs.versions.toml       # Version catalog
├── database-rules.json             # Firebase Realtime Database security rules
└── .github/workflows/build.yml     # GitHub Actions CI
```

## Firebase Setup

### 1. Enable Firebase Services
Go to [Firebase Console](https://console.firebase.google.com) and open your project:

#### Authentication
- Go to **Authentication** → **Sign-in method**
- Enable **Email/Password** provider

#### Realtime Database
- Go to **Realtime Database** → **Create Database**
- Start in **test mode** (we'll apply proper rules next)
- Copy the database URL (e.g., `https://homigo-care-8360e-default-rtdb.firebaseio.com`)

### 2. Security Rules
Go to **Realtime Database** → **Rules** tab and paste the content from `database-rules.json`:

```json
{
  "rules": {
    ".read": false,
    ".write": false,
    "users": {
      "$uid": {
        ".read": "$uid === auth.uid",
        ".write": "$uid === auth.uid"
      }
    },
    "doctors": {
      ".read": "auth != null",
      "$doctorId": {
        ".write": "auth != null && (!data.exists() || data.child('userId').val() === auth.uid)"
      }
    },
    "patients": {
      ".read": "auth != null",
      "$patientId": {
        ".write": "auth != null && (!data.exists() || data.child('userId').val() === auth.uid)"
      }
    },
    "appointments": {
      "$appointmentId": {
        ".read": "auth != null",
        ".write": "auth != null"
      }
    }
  }
}
```

### 3. Database Structure
The app automatically creates this data structure:

```
/users/{uid}
  ├── name: "John Doe"
  ├── email: "john@example.com"
  ├── role: "doctor" | "patient"
  └── createdAt: 1234567890

/doctors/{doctorId}
  ├── userId: "..."
  ├── name: "Dr. John Doe"
  ├── specialization: "Cardiologist"
  ├── experience: 10
  ├── qualification: "MBBS, MD"
  ├── hospitalName: "City Hospital"
  ├── hospitalAddress: "123 Main St"
  ├── consultationFee: 500
  ├── availableTimeStart: "09:00 AM"
  ├── availableTimeEnd: "05:00 PM"
  ├── about: "..."
  ├── isAvailable: true
  └── rating: 4.5

/patients/{patientId}
  ├── userId: "..."
  ├── name: "Jane Doe"
  ├── email: "jane@example.com"
  ├── phone: "+92xxxxxxxxx"
  ├── dateOfBirth: "DD/MM/YYYY"
  ├── gender: "Female"
  ├── address: "..."
  └── bloodGroup: "O+"

/appointments/{appointmentId}
  ├── doctorId: "..."
  ├── patientId: "..."
  ├── doctorName: "Dr. John Doe"
  ├── patientName: "Jane Doe"
  ├── specialization: "Cardiologist"
  ├── hospitalName: "City Hospital"
  ├── date: "DD/MM/YYYY"
  ├── timeSlot: "10:00 AM - 10:30 AM"
  ├── status: "pending" | "confirmed" | "completed" | "cancelled"
  ├── symptoms: "..."
  ├── fee: 500
  └── createdAt: 1234567890
```

## Building the App

### Option 1: GitHub Actions (Automatic)
- Push code to the `main` branch
- The `.github/workflows/build.yml` workflow automatically builds the APK
- Go to **Actions** tab → Select the workflow → Download the APK artifact

### Option 2: Android Studio
1. Open the project in **Android Studio**
2. Wait for Gradle sync to complete
3. Go to **Build** → **Build Bundle(s) / APK(s)** → **Build APK(s)**
4. Find the APK at `app/build/outputs/apk/debug/`

### Option 3: Command Line
```bash
export ANDROID_HOME=/path/to/android/sdk
./gradlew assembleDebug
```

## Development Setup

1. **Clone the repository**
   ```bash
   git clone https://github.com/haiderfxbot-ai/DocBook.git
   ```

2. **Set up Firebase**
   - Download `google-services.json` from Firebase Console
   - Place it in `app/google-services.json`

3. **Open in Android Studio**
   - File → Open → Select the project folder
   - Let Gradle sync complete

4. **Run the app**
   - Select a device/emulator
   - Click Run

## Screenshots

*(Add screenshots here after building)*

## License

This project is private and proprietary.

## Author

**haiderfxbot-ai**
