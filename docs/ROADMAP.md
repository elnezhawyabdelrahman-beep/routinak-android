# Routinak implementation roadmap

## Stage 1 — Foundation
- [x] Create Android application module and Compose entry point.
- [x] Define product requirements and platform constraints.
- [ ] Add Gradle wrapper and verify a clean debug build.
- [ ] Add app theme, typography, spacing and reusable card components.
- [ ] Verify RTL and tablet/landscape behavior.

## Stage 2 — Navigation and onboarding
- [ ] Implement real navigation destinations for the five main sections.
- [ ] Build the five-question first-run setup.
- [ ] Show a proposed routine for review without silently creating tasks.

## Stage 3 — Local routines and tasks
- [ ] Add Room entities, DAOs and repositories.
- [ ] Add task and nested-subtask create/edit/complete/delete flows.
- [ ] Add repeat rules, priorities, categories and reminders.
- [ ] Add reorder interactions and empty/loading/error states.

## Stage 4 — Timer and reminders
- [ ] Add configurable Pomodoro and free timer.
- [ ] Add notification channels and permission-aware reminders.
- [ ] Add ongoing timer notification using supported Android APIs.

## Stage 5 — Main content modules
- [ ] Build worship tools with verified content sources.
- [ ] Build development, habits and fitness organization tools.
- [ ] Build reflective quizzes with clear non-diagnostic wording.

## Stage 6 — Coach and settings
- [ ] Add deterministic offline command parsing for common task commands.
- [ ] Add confirmation and preview for ambiguous or bulk actions.
- [ ] Add preferences, language, theme, privacy and optional export/backup.

## Stage 7 — Quality and release
- [ ] Add unit and UI tests.
- [ ] Validate accessibility, localization and responsive layouts.
- [ ] Test on supported Android versions and physical devices.
- [ ] Produce and verify a release APK/AAB.

A checkbox is marked complete only after the corresponding implementation and verification have actually been performed.
