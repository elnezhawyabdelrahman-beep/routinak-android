# Routinak implementation roadmap

## Implemented in repository
- [x] Android/Kotlin/Jetpack Compose project structure.
- [x] Arabic-first home shell and five-section bottom navigation.
- [x] Light and dark color schemes and in-app English/Arabic UI toggle.
- [x] Five-question onboarding; answers are saved locally and do not create tasks.
- [x] Room database entity/DAO and repository for local tasks.
- [x] Create, complete and delete task flows with category and priority fields.
- [x] Offline command parser for common Egyptian Arabic add/delete/complete/postpone phrases, with preview/confirmation in the UI.
- [x] Basic foreground-screen Pomodoro timer with selectable durations and pause/reset.
- [x] Settings screen for theme and language.
- [x] WorkManager reminder worker/scheduler foundation and notification channel.
- [x] GitHub Actions workflow configured to attempt a debug build.

## Still required before calling the app complete
- [ ] Run and fix the first Android debug build; verify the GitHub Actions result.
- [ ] Add a Gradle wrapper and verify reproducible builds.
- [ ] Persist theme and language settings.
- [ ] Add task editing, nested subtasks UI, drag sorting, dates/times, repeat rules, reminder scheduling UI and task-specific notifications.
- [ ] Request Android notification permission at the point the user enables reminders.
- [ ] Add timer foreground service/ongoing notification and robust background behavior.
- [ ] Complete the five-question suggested-plan review and explicit task import.
- [ ] Implement full worship features with verified prayer calculation, Qibla and properly licensed Quran/adhkar data.
- [ ] Implement habits, mood/energy journal, hydration, expense tracker, nutrition/workout planning and article library.
- [ ] Implement full quiz flows and saved results.
- [ ] Complete coach edit commands, fuzzy matching, ambiguity handling, bulk-action confirmations and voice input.
- [ ] Add privacy lock, export/import, optional backup, widgets, accessibility and full tablet/landscape QA.
- [ ] Add unit/UI tests, release signing configuration and verified APK/AAB outputs.

A checkbox is marked complete only for code already committed. A configured build workflow is not proof that the build passed.
