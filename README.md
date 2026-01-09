# Time Tracker Android App

A comprehensive Time Tracking application built for Android that helps users manage their projects and track time efficiently.

## Features

- **Project Management**: Create, track, and archive projects.
- **Time Tracking**: Real-time timer to track work durations.
- **User Authentication**: Secure login and sign-up using Firebase Auth (Email/Password and Google Sign-In).
- **Data Persistence**: Uses Firebase Realtime Database for storing project and user data.
- **Visual Analytics**: View project durations and summaries.
- **Modern UI**: Uses View Binding, Bottom Navigation, and Material Design components.

## Technologies Used

- **Language**: Java
- **UI Framework**: Android XML (Layouts)
- **Architecture**: MVC/Standard Android Pattern with View Binding
- **Backend/Database**: 
    - [Firebase Authentication](https://firebase.google.com/docs/auth)
    - [Firebase Realtime Database](https://firebase.google.com/docs/database)
    - [Firebase Storage](https://firebase.google.com/docs/storage)
    - [Firebase Cloud Messaging](https://firebase.google.com/docs/cloud-messaging)
- **Libraries**:
    - `Firebase BoM`: Manages Firebase dependency versions.
    - `Picasso`: Image loading and caching.
    - `Lottie`: For smooth animations.
    - `Meow Bottom Navigation`: A customizable bottom navigation bar.
    - `CircularImageView`: Custom circular image views.
    - `Android-Image-Cropper`: Cropping user profile images.

## Project Structure

- `Activities/`: Contains all screen controllers (Home, Login, SignUp, Timer, etc.).
- `Models/`: Data objects (User, Project, etc.).
- `Helpers/`: Utility classes and configurations.
- `res/layout/`: XML design files.

## Code Snippets

### 1. Firebase Authentication (Google Sign-In)
The app integrates Google Sign-In for a seamless onboarding experience.

```java
private void FirebaseGoogleAuth(GoogleSignInAccount acct) {
    AuthCredential authCredential = GoogleAuthProvider.getCredential(acct.getIdToken(), null);
    mAuth.signInWithCredential(authCredential)
        .addOnCompleteListener(this, task -> {
            if (task.isSuccessful()) {
                FirebaseUser user = mAuth.getCurrentUser();
                StaticConfig.saveLoginInfo(this, user.getUid());
                updateUI(user);
            } else {
                Toast.makeText(this, "Authentication Failed", Toast.LENGTH_SHORT).show();
            }
        });
}
```

### 2. View Binding in Activities
The app uses View Binding for type-safe interaction with UI components.

```java
@Override
protected void onCreate(Bundle savedInstanceState) {
    super.onCreate(savedInstanceState);
    binding = ActivityLogInBinding.inflate(getLayoutInflater());
    setContentView(binding.getRoot());
    
    binding.logIn.setOnClickListener(view -> {
        // Handle login logic using binding.email and binding.Password
    });
}
```

## How to Build

1. **Prerequisites**: 
   - Android Studio Iguana or newer.
   - Gradle 8.5+ (configured in `gradle-wrapper.properties`).
   - Android Gradle Plugin 8.2.2.

2. **Setup Firebase**:
   - Create a project on the [Firebase Console](https://console.firebase.google.com/).
   - Add an Android app with the package name `dev.timetracker`.
   - Download `google-services.json` and place it in the `app/` directory.

3. **Build & Run**:
   - Sync the project with Gradle files.
   - Click the "Run" button in Android Studio to deploy to an emulator or physical device.


