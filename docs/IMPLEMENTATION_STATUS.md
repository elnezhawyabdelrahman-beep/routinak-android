# Implementation status

This file distinguishes working code from planned work. A feature is not complete merely because a screen or placeholder exists.

## Implemented in the current starter
- Kotlin and Jetpack Compose application entry point.
- Five main navigation destinations: Worship, Development & Fitness, Home, Timer, Quiz.
- Arabic-first layout direction and basic English direction toggle.
- Light/dark theme toggle.
- Five-question first-run introduction flow (answers are currently session-only).
- Create and delete simple tasks; mark tasks complete.
- Task title, note, category, optional free-text deadline and priority.
- Local persistence of task records and basic preferences using Android SharedPreferences.
- Daily completion percentage display.
- In-app countdown timer with 15/25/45/60-minute presets.
- Limited local command parser for adding tasks and deleting completed tasks.
- Initial placeholder destinations for worship, habits/wellbeing and reflective quiz content.

## Not yet implemented
- Verified successful Android build and device testing.
- Pixel-level visual matching against Routiny screenshots; exact parity cannot be asserted without the reference images.
- Room database and migrations; current task storage is SharedPreferences.
- Nested subtasks, editing, drag-and-drop ordering, repeat schedules, date/time pickers, location fields and per-subtask reminders.
- Scheduled notifications, alarms, notification channels, foreground timer service and reboot rescheduling.
- Full offline Arabic natural-language understanding, voice input and speech output.
- Actual prayer-time calculation, Qibla sensor integration, Quran text/audio/search and verified licensed adhkar content.
- Persistent habit, water, mood, expense, nutrition and workout records.
- Complete quiz library and result history.
- Backup/export/import, biometric lock, widgets and advanced privacy controls.
- Complete English translations and accessibility/localization review.
- Release signing, APK generation and installation verification.

## Product safeguards
- No tasks are preloaded or silently created.
- Suggested schedules must be approved before becoming tasks.
- Location is not requested in this starter.
- Worship content must use trustworthy, properly licensed sources.
- Reflective quizzes are not medical or psychological diagnoses.
