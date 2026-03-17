# 📱 Android App Build & Installation Guide

## 🚨 **Issue: Gradle Build Failing**

The build is failing due to network connectivity issues with Gradle downloads. Here are the solutions:

---

## 🔧 **Solution 1: Use Android Studio (Recommended)**

### **Step 1: Open in Android Studio**
1. **Open Android Studio**
2. **File** → **Open** → Select `soundbox_android` folder
3. **Wait for Gradle sync** (Android Studio handles network issues better)
4. **Build** → **Build Bundle(s)/APK(s)** → **Build APK(s)**

### **Step 2: Run on Device/Emulator**
1. **Connect Android device** (enable USB debugging)
2. **Or start emulator** in Android Studio
3. **Click "Run"** button (▶️) in Android Studio
4. **App will install and launch**

---

## 🔧 **Solution 2: Manual Gradle Setup**

### **Step 1: Install Gradle Manually**
```bash
# Download Gradle
curl -L -o gradle-8.5-bin.zip https://services.gradle.org/distributions/gradle-8.5-bin.zip

# Extract
unzip gradle-8.5-bin.zip

# Set environment variable
set GRADLE_HOME=C:\path\to\gradle-8.5
set PATH=%PATH%;%GRADLE_HOME%\bin
```

### **Step 2: Build with Local Gradle**
```bash
cd soundbox_android
gradle assembleDebug
```

---

## 🔧 **Solution 3: Use Android Studio's Gradle**

### **Step 1: Let Android Studio Handle Everything**
1. **Delete gradle folder** (if exists)
2. **Open project in Android Studio**
3. **Android Studio will download correct Gradle version**
4. **Build automatically** when you click Run

---

## 📱 **Installation Methods**

### **Method 1: Direct from Android Studio**
1. **Open project** in Android Studio
2. **Connect device** or **start emulator**
3. **Click Run button** (▶️)
4. **App installs automatically**

### **Method 2: APK File**
1. **Build APK** in Android Studio
2. **Find APK** at: `app/build/outputs/apk/debug/app-debug.apk`
3. **Transfer to phone**
4. **Install** (enable "Unknown sources")

### **Method 3: ADB Command**
```bash
# Install via ADB
adb install app/build/outputs/apk/debug/app-debug.apk

# Run app
adb shell am start -n com.soundbox.app/.ui.MainActivity
```

---

## 🎯 **Quick Test Without Building**

### **Use Android Studio Preview**
1. **Open activity_main.xml**
2. **Click "Preview"** tab
3. **See UI layout** without building

### **Check Code Structure**
```
soundbox_android/
├── app/
│   ├── src/main/
│   │   ├── java/com/soundbox/app/
│   │   │   ├── ui/MainActivity.kt
│   │   │   ├── service/SoundboxForegroundService.kt
│   │   │   ├── receiver/SmsReceiver.kt
│   │   │   └── parser/PaymentParser.kt
│   │   ├── res/
│   │   │   ├── layout/activity_main.xml
│   │   │   ├── values/strings.xml
│   │   │   └── AndroidManifest.xml
│   └── build.gradle.kts
├── build.gradle.kts
├── settings.gradle.kts
└── gradlew.bat
```

---

## 🔍 **What the App Looks Like**

### **Main Screen Features:**
- ✅ **Soundbox ON/OFF** toggle switch
- ✅ **Language selection** dropdown (English/Hindi)
- ✅ **Loud mode** toggle switch
- ✅ **Backend URL** input field
- ✅ **API Key** input field
- ✅ **Save settings** button
- ✅ **Grant permissions** button
- ✅ **Transaction history** list

### **UI Design:**
- **Material Design** with cards
- **Dark theme** support
- **Clean layout** with status indicators
- **Transaction history** with timestamps

---

## 🚀 **After Installation**

### **Setup Steps:**
1. **Open app** on phone
2. **Grant permissions** (SMS, Notifications, Audio)
3. **Set backend URL**: `https://soundbox-1.onrender.com/`
4. **Set API key**: `sk_soundbox_secure_123456`
5. **Toggle ON** the soundbox
6. **Test with SMS** payment message

### **Expected Behavior:**
- **App listens** for UPI SMS in background
- **Detects payments** automatically
- **Speaks announcement**: "₹500 received"
- **Shows history** of all payments
- **Works even when screen is off**

---

## 📱 **Alternative: View App Screenshots**

### **If you want to see the UI without building:**

1. **Check layout files**:
   - `activity_main.xml` - Main screen layout
   - `strings.xml` - All text labels
   - `colors.xml` - Theme colors

2. **Preview in Android Studio**:
   - Open `activity_main.xml`
   - Click "Preview" tab
   - See exactly how it looks

---

## 🎯 **Next Steps**

### **For Testing:**
1. **Use Android Studio** (easiest method)
2. **Build and install** on device/emulator
3. **Test with backend API**
4. **Send test SMS** to verify functionality

### **For Production:**
1. **Build release APK**
2. **Sign with keystore**
3. **Publish to Play Store** or distribute directly

---

**🚀 Android Studio is the recommended approach - it handles all Gradle/network issues automatically!**
