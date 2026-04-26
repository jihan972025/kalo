# Kalo - AI Food Analysis App

Kalo is an Android application that uses AI to analyze food images and provide nutritional information.

## Features

- **Camera Integration**: Capture food images using CameraX
- **AI Analysis**: Analyze food images using GLM-4.5-Flash AI model
- **Nutritional Breakdown**: View detailed ingredient and calorie information
- **Material Design 3**: Modern UI with emerald green theme

## Screens

### 1. Camera Screen (MainActivity)
- Full-screen camera viewfinder
- Capture button with shutter animation
- Gallery and flip camera controls
- Bottom navigation

### 2. Analysis Screen (AnalysisActivity)
- Blurred background with captured image
- Animated scanning bar
- Loading animation with pulsing dots
- Real-time AI analysis using GLM-4.5-Flash API

### 3. Results Screen (ResultActivity)
- Hero image display
- Food name with confidence percentage
- Ingredient breakdown with icons and calories
- Total calories vs daily limit
- Retake and Save to Diary buttons

## Tech Stack

- **Language**: Kotlin
- **UI**: Material Design 3, ViewBinding
- **Camera**: CameraX
- **Networking**: Retrofit + OkHttp
- **Image Loading**: Glide
- **AI Model**: GLM-4.5-Flash (BigModel API)
- **Architecture**: MVVM with Coroutines

## Setup Instructions

### Prerequisites
- Android Studio Hedgehog (2023.1.1) or later
- Android SDK 26+
- Target SDK 34

### Installation

1. Clone the repository:
```bash
git clone https://github.com/yourusername/kalo.git
cd kalo
```

2. Open the project in Android Studio

3. Sync Gradle files (File > Sync Project with Gradle Files)

4. Update API Key (if needed):
   - Open `app/src/main/java/com/kalo/api/RetrofitClient.kt`
   - Update the `API_KEY` constant with your GLM API key

5. Run the app:
   - Connect an Android device or start an emulator
   - Click Run (Shift+F10)

### Permissions

The app requires the following permissions:
- **CAMERA**: To capture food images
- **INTERNET**: To communicate with AI API
- **WRITE_EXTERNAL_STORAGE**: For devices below Android 10

## API Integration

### GLM-4.5-Flash API

**Endpoint**: `https://open.bigmodel.cn/api/paas/v4/chat/completions`

**Authentication**: Bearer token in Authorization header

**Model**: `glm-4v-flash`

**API Key**: `035ed9c34d864452a8f251be631e0396.mU5HvYImGC5d4tjR`

### Request Format

The app sends multipart requests with:
- Image file (JPEG format)
- Model name
- Analysis prompt requesting JSON response with:
  - Food name
  - Confidence percentage
  - Ingredients array (name + calories)
  - Total calories

### Response Parsing

The AI response is parsed to extract:
- Food identification
- Ingredient breakdown
- Calorie calculations

Fallback data is provided if parsing fails.

## Project Structure

```
kalo/
├── app/
│   ├── src/
│   │   └── main/
│   │       ├── java/com/kalo/
│   │       │   ├── api/
│   │       │   │   ├── GLMApiService.kt      # API interface
│   │       │   │   └── RetrofitClient.kt     # Network configuration
│   │       │   ├── model/
│   │       │   │   └── FoodAnalysis.kt       # Data models
│   │       │   └── ui/
│   │       │       ├── MainActivity.kt        # Camera screen
│   │       │       ├── AnalysisActivity.kt    # AI analysis screen
│   │       │       ├── ResultActivity.kt      # Results screen
│   │       │       └── adapter/
│   │       │           └── IngredientAdapter.kt
│   │       ├── res/
│   │       │   ├── layout/                    # XML layouts
│   │       │   ├── drawable/                  # Icons and backgrounds
│   │       │   ├── values/                    # Colors, strings, themes
│   │       │   ├── menu/                      # Navigation menus
│   │       │   └── xml/                       # File provider paths
│   │       └── AndroidManifest.xml
│   └── build.gradle.kts
├── build.gradle.kts
├── settings.gradle.kts
└── README.md
```

## Dependencies

```kotlin
// Core
androidx.core:core-ktx:1.12.0
androidx.appcompat:appcompat:1.6.1
com.google.android.material:material:1.11.0

// CameraX
androidx.camera:camera-camera2:1.3.1
androidx.camera:camera-lifecycle:1.3.1
androidx.camera:camera-view:1.3.1

// Networking
com.squareup.retrofit2:retrofit:2.9.0
com.squareup.retrofit2:converter-gson:2.9.0
com.squareup.okhttp3:okhttp:4.12.0

// Image Loading
com.github.bumptech.glide:glide:4.16.0

// Coroutines
org.jetbrains.kotlinx:kotlinx-coroutines-android:1.7.3
```

## Color Scheme

The app uses Material Design 3 with an emerald green theme:

- **Primary**: `#0F5238` (Dark Green)
- **Primary Container**: `#2D6A4F` (Medium Green)
- **Secondary**: `#2B694D` (Teal Green)
- **Background**: `#FCF9F8` (Off-white)

## Features Roadmap

- [ ] Save analysis results to local database
- [ ] History screen with past analyses
- [ ] Daily calorie tracking
- [ ] Multiple language support
- [ ] Dark mode
- [ ] Share results feature
- [ ] Nutrition goals and recommendations

## Troubleshooting

### Camera Permission Denied
Ensure camera permission is granted in device settings:
Settings > Apps > Kalo > Permissions > Camera

### API Request Failed
- Check internet connection
- Verify API key is valid
- Check API endpoint is accessible
- Review logs in Logcat for detailed error messages

### Build Errors
```bash
# Clean and rebuild
./gradlew clean
./gradlew build
```

## License

This project is licensed under the MIT License.

## Credits

- **UI Design**: Based on HTML prototypes (1.html, 2.html, 3.html)
- **AI Model**: GLM-4.5-Flash by BigModel
- **Icons**: Material Symbols
- **Design System**: Material Design 3

## Contact

For issues or questions, please open an issue on GitHub.

---

**Built with ❤️ using Kotlin and Android**
