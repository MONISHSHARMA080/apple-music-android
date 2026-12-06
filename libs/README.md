# Apple MusicKit Android SDK Binaries

Apple's proprietary MusicKit Android SDK `.aar` files are intentionally excluded from Git (`.gitignore`).

## Local Setup (from `AndroidMusicKitSDK1.1.4.zip`)

1. Extract `AndroidMusicKitSDK1.1.4.zip`.
2. Copy the two `.aar` binaries to their owning core modules:
   - `Android-MusicKit-SDK-1.1.4/MusicKitAuth-release-1.1.5.aar` → `core/auth/libs/MusicKitAuth-release-1.1.5.aar`
   - `Android-MusicKit-SDK-1.1.4/MediaPlayback-release-1.1.4.aar` → `core/playback/libs/MediaPlayback-release-1.1.4.aar`
3. Add your Apple Music Developer Token (ES256 JWT) to `local.properties`:
   ```properties
   APPLE_MUSIC_DEVELOPER_TOKEN=eyJhbGciOiJFUzI1NiIs...
   ```
4. Select the `musickitDebug` build variant in Android Studio.

> **CI / Preview without AARs:** Select the `mockDebug` or `mockRelease` build variant to build and preview the full Liquid Glass UI without proprietary SDK binaries.
