# Voice Recording & Speech-to-Text Setup Guide

## Overview
The MamaCare+ app now supports voice recording with automatic speech-to-text transcription using Google Cloud Speech-to-Text API. This allows mothers to record voice notes that are converted to text and sent to the AI assistant for analysis.

## Features
✅ Real audio recording with Press-to-talk UI
✅ Automatic speech-to-text conversion
✅ Support for English and Kinyarwanda languages
✅ Visual feedback while recording (pulsing mic button)
✅ Option to discard recording before transcription
✅ Transcribed text displayed before sending to AI
✅ Integration with MamaCare AI Chat

## Setup Instructions

### Step 1: Obtain Google Cloud Speech API Key

1. Go to [Google Cloud Console](https://console.cloud.google.com/)
2. Create a new project or select an existing one
3. Enable the **Cloud Speech-to-Text API**:
   - Navigate to "APIs & Services" > "Library"
   - Search for "Cloud Speech-to-Text API"
   - Click "Enable"
4. Create a Service Account and get the API key:
   - Go to "APIs & Services" > "Credentials"
   - Click "Create Credentials" > "API Key"
   - Copy the generated API key

### Step 2: Add API Key to local.properties

1. Open or create `local.properties` file in your project root:
   ```properties
   GEMINI_API_KEY=your_gemini_api_key_here
   SPEECH_API_KEY=your_speech_api_key_here
   ```

2. Replace `your_speech_api_key_here` with your Google Cloud Speech API key

### Step 3: Build and Run

1. Clean and rebuild the project:
   ```bash
   ./gradlew clean build
   ```

2. Run on Android device/emulator with API 24+

## How It Works

### Voice Recording Flow:
1. User navigates to **Visits** screen
2. Opens visit details and sees the **Mic button** at the bottom of the notes field
3. **Press and hold** the mic button to start recording
4. **Release** to stop recording
5. App shows transcription dialog with voice command options

### Transcription Dialog:
- Shows "Processing audio..." while transcribing
- Displays transcribed text after STT completes
- User can review/edit before sending to AI
- **"Send to AI Chat"** button transmits to MamaCare AI assistant
- **"Cancel (Auto-Save Voice)"** saves recording reference locally

### Language Support:
- Automatically detects language based on app settings (English or Kinyarwanda)
- Transcription API key is shared with both languages
- AI Assistant detects user's language in the transcription

## Error Handling

The app handles these scenarios gracefully:
- ❌ **Missing API Key**: Shows error message prompting to check local.properties
- ❌ **No Speech Detected**: Inline error with suggestion to try again
- ❌ **Network Error**: Displays connection error message
- ❌ **Microphone Permission Denied**: Requests permission at app startup

## Permissions Required

The app requests these permissions at startup:
- `android.permission.RECORD_AUDIO` - For voice recording
- `android.permission.INTERNET` - For API calls
- `android.permission.ACCESS_FINE_LOCATION` - For location-based services

## File Structure

```
shared/src/
├── commonMain/
│   └── kotlin/com/example/mamacarebygroupce/
│       └── data/
│           └── SpeechToTextService.kt (Cloud Speech API integration)
│       └── ui/screens/
│           └── VisitsScreen.kt (Voice recording UI)
├── androidMain/
│   └── kotlin/com/example/mamacarebygroupce/
│       └── data/
│           └── AudioRecorder.kt (Android audio capture)
├── iosMain/
│   └── kotlin/.../AudioRecorder.kt (iOS stub)
└── jvmMain/
    └── kotlin/.../AudioRecorder.kt (JVM stub)
```

## Testing

### Manual Testing Checklist:
- [ ] Press Mic button - starts recording visualAI (pulsing)
- [ ] Release button - shows transcription dialog
- [ ] Discard button (trash icon) - cancels recording
- [ ] Auto-save - preserves voice note reference
- [ ] Full transcription - sends to AI with transcribed text
- [ ] Kinyarwanda support - transcription works in both languages

### Test Cases:
1. **Happy Path**: Record speech → Transcription → Send to AI
2. **Manual Discard**: Start recording → Click trash → Cancel (no audio saved)
3. **Auto-Save**: Record → Click cancel → Voice note saved as timestamp reference
4. **Error Handling**: Disconnect internet → Try transcription → Show error

## Troubleshooting

### "Speech API Key is missing"
- Ensure `SPEECH_API_KEY` is added to `local.properties`
- Rebuild the app after adding the key

### "No speech detected"
- Ensure microphone is enabled
- Speak clearly during recording
- Avoid background noise
- Minimum recording duration: 1 second

### "Network error"
- Check internet connection
- Verify API key has been enabled in Google Cloud Console
- Ensure API quota hasn't been exceeded

### Microphone not working
- Check that app has RECORD_AUDIO permission
- Verify device has working microphone
- Restart app if permissions were just granted

## Future Enhancements

- Real-time transcription feedback
- Multiple language auto-detection
- Custom vocabulary for medical terms
- Offline mode with cached transcriptions
- Voice sampling rate optimization

## Support

For issues or questions about voice recording:
1. Check local.properties configuration
2. Verify Google Cloud API key and permissions
3. Review logcat for detailed error messages
4. Ensure minimum Android API 24 (Android 7.0)

---

*Last Updated: May 2026*
*Status: Production Ready*

