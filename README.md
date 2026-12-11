# DMClient

## Overview

DMClient is an Android client for nhentai.net with extra features for browsing, organizing, downloading, and reading galleries.

## Features

- Browse with a language filter and pull-to-refresh.
- Search with tag suggestions, include/exclude filters, sorting, and language selection.
- Library with favorites, custom reading statuses, and reading history with resume.
- Offline downloads with progress, retry, and ZIP export.
- Reader with left-to-right or right-to-left paging, vertical scrolling, and zoom.
- App lock with PIN or biometrics and a configurable lock timeout.
- Secure DNS (DNS-over-HTTPS) to work around ISP DNS blocking.
- Backup export and import.
- Material 3 Expressive design with dynamic color, pure black theme, and adaptive tablet navigation.

## Screenshots

<p>
  <img src="fastlane/metadata/android/en-US/images/phoneScreenshots/1.png" width="180" alt="Browse gallery grid">
  <img src="fastlane/metadata/android/en-US/images/phoneScreenshots/2.png" width="180" alt="Search results with a language filter">
  <img src="fastlane/metadata/android/en-US/images/phoneScreenshots/3.png" width="180" alt="Gallery details and page thumbnails">
  <img src="fastlane/metadata/android/en-US/images/phoneScreenshots/4.png" width="180" alt="Reader with page controls">
</p>

<p>
  <img src="fastlane/metadata/android/en-US/images/phoneScreenshots/5.png" width="180" alt="Library reading history with resume buttons">
  <img src="fastlane/metadata/android/en-US/images/phoneScreenshots/6.png" width="180" alt="Downloaded galleries">
  <img src="fastlane/metadata/android/en-US/images/phoneScreenshots/7.png" width="180" alt="App settings">
  <img src="fastlane/metadata/android/en-US/images/phoneScreenshots/8.png" width="180" alt="Reading status editor">
</p>

## Building

Use JDK 21 to build both the Android app and the search exporter. The Android build also uses SDK 37.2 and Build Tools 37.0.0.

```sh
./gradlew assembleDebug
```

## Contributing

1. Fork the repository.
2. Create a new branch for your feature or bug fix.
3. Make your changes and commit them.
4. Submit a pull request.

## License

This project is licensed under the [BSD 3-Clause] - see the [LICENSE.md](LICENSE.md) file for details.
