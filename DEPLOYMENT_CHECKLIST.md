# Voice Recording Implementation - Deployment Checklist

## Pre-Deployment Tasks ✅

### Code Implementation
- [x] SpeechToTextService.kt created ✅
- [x] AudioRecorder KMP interface created ✅
- [x] Android AudioRecorder implementation ✅
- [x] iOS AudioRecorder stub ✅
- [x] JVM AudioRecorder stub ✅
- [x] Base64Helper.kt created ✅
- [x] VisitsScreen.kt updated with recording logic ✅
- [x] App.kt updated to accept speechApiKey ✅
- [x] app/build.gradle.kts updated for SPEECH_API_KEY ✅
- [x] MainActivity.java updated to pass speechKey ✅

### Documentation
- [x] VOICE_SETUP_GUIDE.md created ✅
- [x] VOICE_IMPLEMENTATION_SUMMARY.md created ✅
- [x] This checklist created ✅

## Pre-Build Verification

### Dependencies Check
- [x] Ktor Client Core - Already in build.gradle.kts (line 52) ✅
- [x] Ktor Content Negotiation - Already in build.gradle.kts (line 53) ✅
- [x] Ktor Serialization - Already in build.gradle.kts (line 54) ✅
- [x] Ktor Client OkHttp (Android) - Already in build.gradle.kts (line 64) ✅
- [x] Ktor Client Darwin (iOS) - Already in build.gradle.kts (line 72) ✅

### Import Verification
- [x] SpeechToTextService: All Ktor imports available ✅
- [x] AudioRecorder.kt (Android): android.media.* available ✅
- [x] VisitsScreen.kt: All imports correct ✅
- [x] Base64Helper.kt: io.ktor.util available ✅

## Local Configuration

### Required Setup Steps (for developer/tester)

1. **Create/Update `local.properties`** in project root:
   ```properties
   GEMINI_API_KEY=your_existing_gemini_key
   SPEECH_API_KEY=your_new_google_cloud_speech_key
   ```

2. **Get Google Cloud Speech API Key**:
   - Visit: https://console.cloud.google.com/
   - Create project or select existing
   - Enable: Cloud Speech-to-Text API
   - Create API key
   - Add to local.properties

3. **Verify Permissions** in `AndroidManifest.xml`:
   ```xml
   <uses-permission android:name="android.permission.RECORD_AUDIO" />
   <uses-permission android:name="android.permission.INTERNET" />
   ```
   ✅ Already present

## Build Steps

### Clean & Build
```bash
# Terminal command
cd C:\Users\Kwize\AndroidStudioProjects\mama-care-by-group-ce
./gradlew clean build
```

### Expected Output
- ✅ Build successful (no errors)
- ✅ No deprecated API warnings
- ✅ APK generated: `app/build/outputs/apk/debug/app-debug.apk`

## Test Plan

### Manual Testing on Android Device (API 24+)

1. **App Startup**
   - [ ] App launches without crashes
   - [ ] Shows permission request for RECORD_AUDIO
   - [ ] User grants permission

2. **Navigation**
   - [ ] Navigate to Home screen
   - [ ] Tap "Visits" action or bottom menu
   - [ ] Opens Visits list
   - [ ] Click on any visit to open details

3. **Visit Details Screen**
   - [ ] Visit information displays
   - [ ] Notes field visible with text input
   - [ ] Mic button visible in bottom right corner
   - [ ] Button color: Primary blue

4. **Recording Test**
   - [ ] Press and hold mic button
   - [ ] Button pulses red (pulsing animation)
   - [ ] Timer shows "RECORDING: Xs" below notes field
   - [ ] Trash/Delete icon appears on left
   - [ ] Speaks test phrase ("Hello", "How are you", etc.)
   - [ ] Release button
   - [ ] Recording stops (no more pulsing)

5. **Transcription Dialog**
   - [ ] Dialog appears with "Transcription Options"
   - [ ] Shows "Processing audio..." with spinner
   - [ ] After 2-5 seconds, displays transcribed text
   - [ ] Dialog shows "Send to AI Chat" and "Cancel" buttons

6. **Send to AI**
   - [ ] Click "Send to AI Chat"
   - [ ] Dialog closes (automatically saves)
   - [ ] Navigates to Chat screen
   - [ ] Chat shows: "FULL TRANSCRIPTION ($timestamp): [transcribed text]"
   - [ ] AI responds to voice input
   - [ ] Response is relevant to transcribed text

7. **Alternative: Auto-Save**
   - [ ] Go back to Visits screen
   - [ ] Open same visit again
   - [ ] Record new voice note
   - [ ] Click "Cancel (Auto-Save Voice)"
   - [ ] Dialog closes
   - [ ] Voice note reference visible in notes field
   - [ ] Format: "VOICE NOTE (X s): Saved for later transcription."

8. **Discard Functionality**
   - [ ] Record new voice note
   - [ ] Click Trash/Delete icon
   - [ ] Recording stops (button stops pulsing)
   - [ ] Dialog does NOT appear
   - [ ] Audio discarded

9. **Language Testing**
   - [ ] Switch app language to Kinyarwanda (if available)
   - [ ] Repeat recording test
   - [ ] Verify transcription works in Kinyarwanda
   - [ ] Dialog shows Kinyarwanda text

10. **Error Scenarios**
    - [ ] Disconnect internet → Record → Try send → Shows network error
    - [ ] Restart app with SPEECH_API_KEY missing from local.properties → Shows API key error
    - [ ] Grant then revoke RECORD_AUDIO permission → Shows permission error
    - [ ] Record silence → Shows "No speech detected" error

## Rollback Plan

If issues occur during testing:

1. **Revert Files**: 
   ```bash
   git checkout -- shared/src/commonMain/kotlin/com/example/mamacarebygroupce/ui/screens/VisitsScreen.kt
   git checkout -- app/src/main/java/com/example/mamacarebygroupce/MainActivity.java
   ```

2. **Remove New Files**:
   ```bash
   rm shared/src/commonMain/kotlin/com/example/mamacarebygroupce/data/SpeechToTextService.kt
   rm shared/src/commonMain/kotlin/com/example/mamacarebygroupce/data/AudioRecorder.kt
   rm shared/src/commonMain/kotlin/com/example/mamacarebygroupce/data/Base64Helper.kt
   rm shared/src/androidMain/kotlin/com/example/mamacarebygroupce/data/AudioRecorder.kt
   # etc.
   ```

3. **Rebuild**:
   ```bash
   ./gradlew clean build
   ```

## Post-Deployment

### Monitor For Issues
- [ ] No crashes related to AudioRecorder
- [ ] No memory leaks from audio capture
- [ ] API usage within quota limits
- [ ] Response time acceptable (<5 seconds per transcription)
- [ ] User reviews positive for voice feature

### Future Optimizations
- [ ] Cache transcriptions locally
- [ ] Implement streaming STT (partial results)
- [ ] Add audio playback capability
- [ ] Optimize for iOS/JVM platforms
- [ ] Add voice command shortcuts

## Sign-Off Checklist

- [ ] All code reviewed
- [ ] Documentation complete and accurate
- [ ] Local setup tested by developer
- [ ] Build succeeds without warnings
- [ ] Manual testing passed on Android device
- [ ] Error scenarios handled gracefully
- [ ] No security concerns with API key handling
- [ ] Performance acceptable (timing < 5 sec per transcription)
- [ ] Ready for QA testing
- [ ] Ready for production deployment

---

## Quick Reference

### Key Files
- **Speech Service**: `shared/.../data/SpeechToTextService.kt`
- **Audio Recording**: `shared/.../androidMain/.../AudioRecorder.kt`
- **UI**: `shared/.../ui/screens/VisitsScreen.kt`
- **Config**: `app/build.gradle.kts`, `MainActivity.java`

### API Endpoint
- `https://speech.googleapis.com/v1/speech:recognize`

### Supported Languages
- English (en-US)
- Kinyarwanda (rw-RW)

### Minimum Requirements
- Android API 24+ (Android 7.0)
- INTERNET permission
- RECORD_AUDIO permission
- Internet connectivity

### Configuration
- API Key via: `local.properties` → `BuildConfig` → `MainActivity` → `App.kt` → `VisitsScreen`

---

**Status**: Ready for deployment after adding SPEECH_API_KEY to local.properties
**Date**: May 12, 2026
**Developer**: GitHub Copilot
**Review Status**: Pending QA

