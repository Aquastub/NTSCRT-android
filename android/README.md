# NTSCRT for Android

Native Android application foundation for NTSCRT.

## Current status (0.1.0)

- Kotlin + Jetpack Compose application shell.
- Android Storage Access Framework image import.
- Source-image preview.
- Processing-stage navigation UI for Digital, NTSC, VCR, Glitch and CRT.
- No image effects are applied yet. The Windows Rust workspace is not Android-ready as-is: its media layer uses Windows Media Foundation and the engine's GPU/runtime dependencies still need an Android target integration.

## Build

Open this directory in Android Studio, or run:

```bash
gradle -p android assembleDebug
```

The first implementation milestone is UI and image import. Next, the engine must be split from Windows-only media code, built for Android ABIs with the NDK, and exposed through a JNI interface. GPU rendering and Android MediaCodec integration follow separately.

Package: `com.aquastub.ntscrt`
Minimum Android: 8.0 (API 26)
