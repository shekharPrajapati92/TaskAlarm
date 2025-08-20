# Alarmop - Advanced Android Alarm Clock

A sophisticated Android alarm clock application featuring task-based alarm dismissal, similar to popular apps like Alarmy. Built with Kotlin, Jetpack Compose, and follows modern Android development best practices.

## Features

🚀 **Task-Based Dismissal**
- Math Quiz: Solve mathematical problems to dismiss alarms
- Shake Phone: Physically shake your device to turn off the alarm
- QR Code Scan: Scan a specific QR code to dismiss
- Photo Capture: Take a photo to stop the alarm

📱 **Modern Android Design**
- Material Design 3 UI with dynamic theming
- Jetpack Compose for reactive UI development
- Clean MVP (Model-View-Presenter) architecture
- Room database for persistent alarm storage

⏰ **Advanced Alarm Features**
- Precise alarm scheduling with AlarmManager
- Recurring alarms with customizable repeat patterns
- Full-screen alarm notifications
- Vibration and custom ringtone support
- Snooze functionality with configurable intervals

## Technical Stack

- **Language**: Kotlin
- **UI Framework**: Jetpack Compose
- **Architecture**: MVP (Model-View-Presenter)
- **Database**: Room + SQLite
- **Scheduling**: AlarmManager + WorkManager
- **Camera**: CameraX for QR scanning and photo capture
- **ML**: ML Kit for barcode detection

## Project Structure

```
app/src/main/java/app/alarmop/com/
├── data/
│   ├── database/          # Room entities, DAOs, database
│   └── repository/        # Data access layer
├── domain/
│   ├── model/            # Business logic models
│   └── usecase/          # Business use cases
├── presentation/
│   ├── presenter/        # MVP presenters
│   ├── view/            # View interfaces
│   ├── ui/              # Compose screens and components
│   └── navigation/      # Navigation setup
├── service/             # Alarm services and receivers
└── utils/               # Utility classes
```

## Getting Started

### Prerequisites

- Android Studio Arctic Fox or later
- Android SDK 24 or higher
- Kotlin 1.9.10 or later

### Installation

1. Clone this repository:
   ```bash
   git clone https://github.com/yourusername/alarmop-android.git
   ```

2. Open the project in Android Studio

3. Sync the project with Gradle files

4. Run the app on an emulator or physical device

### Permissions

The app requires the following permissions:
- `SCHEDULE_EXACT_ALARM` - For precise alarm scheduling
- `USE_EXACT_ALARM` - Alternative exact alarm permission
- `WAKE_LOCK` - To wake the device when alarm triggers
- `VIBRATE` - For vibration patterns
- `CAMERA` - For QR code scanning and photo tasks
- `SYSTEM_ALERT_WINDOW` - For full-screen alarm display
- `FOREGROUND_SERVICE` - For persistent alarm service
- `POST_NOTIFICATIONS` - For alarm notifications

## Architecture

The app follows the MVP (Model-View-Presenter) pattern:

- **Model**: Data layer with Room database, entities, and repositories
- **View**: UI layer built with Jetpack Compose
- **Presenter**: Business logic that connects Model and View

This architecture ensures:
- Separation of concerns
- Testability
- Maintainability
- Clean code organization

## Contributing

1. Fork the repository
2. Create a feature branch (`git checkout -b feature/amazing-feature`)
3. Commit your changes (`git commit -m 'Add amazing feature'`)
4. Push to the branch (`git push origin feature/amazing-feature`)
5. Open a Pull Request

## License

This project is licensed under the MIT License - see the [LICENSE](LICENSE) file for details.

## Acknowledgments

- Material Design 3 guidelines
- Android Jetpack best practices
- Inspired by Alarmy and similar task-based alarm apps

## Screenshots

*Screenshots will be added once the app is built and tested on devices*

---

Built with ❤️ using modern Android development practices