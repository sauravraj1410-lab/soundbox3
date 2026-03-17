# 📱 Android App Troubleshooting Guide

## 🚨 **Common Issues & Solutions**

---

## ❌ **Issue 1: No Voice/TTS Sound**

### **🔍 Possible Causes:**
1. **TTS not initialized**
2. **Audio permissions missing**
3. **Volume too low**
4. **TTS language not installed**

### **🔧 Solutions:**

#### **Check TTS Settings:**
1. Go to **Phone Settings** → **System** → **Language & input**
2. **Text-to-speech output**
3. **Install Google TTS** (if not installed)
4. **Test voice**: "Hello, this is a test"

#### **App Volume Settings:**
1. **Enable Loud Mode** in app
2. Check **Media Volume** is not muted
3. **Grant Audio Permission**: `MODIFY_AUDIO_SETTINGS`

#### **Code Check:**
```kotlin
// In SoundboxForegroundService.kt
private fun initializeTextToSpeech() {
    Handler(Looper.getMainLooper()).post {
        textToSpeech = TextToSpeech(applicationContext) { status ->
            if (!ttsReady.isCompleted) {
                ttsReady.complete(status == TextToSpeech.SUCCESS)
            }
        }
    }
}
```

---

## ❌ **Issue 2: No Language Change Button**

### **🔍 Current Implementation:**
The app **HAS** language selection but it might be hidden/not working.

### **🔧 Check These Components:**

#### **1. Layout XML:**
```xml
<!-- activity_main.xml lines 72-76 -->
<Spinner
    android:id="@+id/spinnerLanguage"
    android:layout_width="match_parent"
    android:layout_height="wrap_content"
    android:layout_marginTop="8dp" />
```

#### **2. String Resources:**
```xml
<!-- strings.xml -->
<string name="language_label">Announcement language</string>
<string name="english">English</string>
<string name="hindi">Hindi</string>
```

#### **3. Arrays:**
```xml
<!-- arrays.xml -->
<string-array name="language_options">
    <item>@string/english</item>
    <item>@string/hindi</item>
</string-array>
```

#### **4. MainActivity Code:**
```kotlin
// Lines 74-82: Spinner setup
private fun setupLanguageSpinner() {
    val adapter = ArrayAdapter.createFromResource(
        this,
        R.array.language_options,
        android.R.layout.simple_spinner_item,
    )
    binding.spinnerLanguage.adapter = adapter
}
```

---

## ❌ **Issue 3: No ON/OFF Button**

### **🔍 Current Implementation:**
The app **HAS** ON/OFF switch:

#### **Layout:**
```xml
<!-- activity_main.xml lines 50-55 -->
<com.google.android.material.switchmaterial.SwitchMaterial
    android:id="@+id/switchSoundbox"
    android:layout_width="match_parent"
    android:layout_height="wrap_content"
    android:text="@string/soundbox_toggle" />
```

#### **Code:**
```kotlin
// MainActivity.kt lines 95-108
binding.switchSoundbox.setOnCheckedChangeListener { _, isChecked ->
    if (isChecked) {
        if (allRuntimePermissionsGranted()) {
            enableSoundbox()
        } else {
            requestRequiredPermissions()
        }
    } else {
        disableSoundbox()
    }
}
```

---

## 🔧 **Step-by-Step Troubleshooting**

### **Step 1: Verify UI Elements**
1. **Open Android Studio**
2. **Run app** on device/emulator
3. **Check if you see:**
   - ✅ "Soundbox ON/OFF" switch
   - ✅ "Announcement language" dropdown
   - ✅ "Loud soundbox mode" switch

### **Step 2: Grant Permissions**
1. **SMS Permissions**: `RECEIVE_SMS`, `READ_SMS`
2. **Notification Permission**: `POST_NOTIFICATIONS`
3. **Audio Permission**: `MODIFY_AUDIO_SETTINGS`
4. **Background Permission**: `FOREGROUND_SERVICE`

### **Step 3: Test TTS Manually**
```kotlin
// Add this test in MainActivity
private fun testTTS() {
    val tts = TextToSpeech(this) { status ->
        if (status == TextToSpeech.SUCCESS) {
            tts.speak("Test voice announcement", TextToSpeech.QUEUE_FLUSH, null, "test")
        }
    }
}
```

### **Step 4: Check Backend Connection**
1. **Backend URL**: `https://soundbox-1.onrender.com/`
2. **API Key**: `sk_soundbox_secure_123456`
3. **Test API**: Use curl or Postman

---

## 🎯 **Debug Mode Checklist**

### **Enable Debug Logging:**
```kotlin
// In SoundboxForegroundService.kt
Log.d(TAG, "TTS Ready: $ready")
Log.d(TAG, "Language: ${settingsRepository.getLanguage()}")
Log.d(TAG, "Loud Mode: ${settingsRepository.isLoudModeEnabled()}")
```

### **Check SMS Receiver:**
```kotlin
// In SmsReceiver.kt
Log.d(TAG, "SMS received from: $sender")
Log.d(TAG, "Message: $body")
Log.d(TAG, "Parsed payment: ${PaymentParser.parse(sender, body)}")
```

---

## 🚀 **Quick Fix Commands**

### **Rebuild App:**
```bash
cd soundbox_android
./gradlew clean
./gradlew build
```

### **Install Fresh APK:**
```bash
./gradlew installDebug
```

---

## 📱 **Testing Checklist**

### **Before Testing:**
- [ ] Phone volume > 50%
- [ ] TTS installed in system
- [ ] All permissions granted
- [ ] Backend URL correct
- [ ] API key correct

### **Test Flow:**
1. **Enable Soundbox**: Toggle ON
2. **Send Test SMS**: Use emulator SMS feature
3. **Check Logs**: Look for TTS initialization
4. **Listen**: Should hear "₹500 received"

---

## 🆘 **If Still Not Working**

### **Check These Files:**
1. **AndroidManifest.xml** - All permissions present
2. **build.gradle** - All dependencies included
3. **MainActivity.kt** - UI elements bound correctly
4. **SoundboxForegroundService.kt** - TTS logic working

### **Common Fixes:**
- **Restart phone** after installing app
- **Clear app data** and reconfigure
- **Reinstall app** completely
- **Test on different device**

---

**🎯 The UI elements ARE implemented - check if they're visible and functional on your device!**
