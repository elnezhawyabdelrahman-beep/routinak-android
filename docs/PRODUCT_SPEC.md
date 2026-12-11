# Routinak — Product Specification

## Product direction
Routinak (روتينك) is an independent, men-focused daily-life companion. It takes inspiration from the broad interaction patterns described by the user for the women's Routiny app, but uses its own identity, content, implementation, and assets. The existing `routiny-men` repository is not part of this project and must not be modified.

## Product principles
1. Local-first: core routines and records work without an account or internet.
2. User control: never create tasks automatically. Suggested plans require explicit approval.
3. Clear privacy: private notes and personal records remain on-device unless the user explicitly enables an optional backup.
4. Arabic-first: Egyptian Arabic is the default, with Modern Standard Arabic and English options. Support RTL and LTR throughout.
5. Responsive: phone and tablet layouts, portrait and landscape.
6. Honest functionality: do not display controls that do nothing; explain platform permission requirements when relevant.

## Navigation
Bottom navigation, ordered right-to-left in Arabic:
- عبادة
- تطوير ولياقة
- روتيني (home)
- تايمر
- اختبار

Do not use the women's-app profile tab labelled "أنا".

## Home
- Time-aware greeting.
- Weekly calendar strip with Gregorian date and optional Hijri date.
- Progress and task summary.
- Notification and settings entry points.
- Coach assistant entry point.
- Educational/inspirational cards.
- User-created routine/task cards only. When the user has no tasks, show a useful empty state and a clear add action.

## First-run setup
Ask five concise questions about schedule, commitments, goals, preferred routine and available time. Present a suggested plan for review. Do not save it as tasks until the user approves.

## Tasks and routines
Support create, edit, delete, complete, reorder and nested subtasks. A task may include:
- Title, description, notes and color.
- Category and Eisenhower-style priority.
- Start/end dates and times.
- Repeat schedule.
- Reminder choice: none, notification, or alarm (subject to Android permissions).
- Optional location.
- Optional completion sound/vibration.
- Subtask-level timing and reminders where practical.

Destructive or bulk assistant actions require a clear confirmation step.

## Coach assistant
- Offline command parsing for core task operations.
- Optional richer online assistance when connectivity is available.
- Understand common Egyptian Arabic variants for adding, editing, postponing and deleting tasks.
- Preview the interpreted action and ask for confirmation when ambiguous or consequential.
- Convert suggestions and plans into actual tasks only after explicit approval.
- Do not claim to provide a fully capable offline large language model.

## Main sections
### Worship (عبادة)
Prayer times, Qibla, prayer reminders and log, Quran reading with search and saved position, adhkar, daily wird and tasbih. Use trustworthy, properly licensed content and make offline downloads optional where permitted. Location access for prayer calculations must be optional and explained.

### Development and fitness (تطوير ولياقة)
Habits, mood/energy journaling, breathing exercises, hydration reminders, personal expense tracking, nutrition and workout planning, and educational articles. These are organizational tools, not medical diagnosis or treatment.

### Timer (تايمر)
Pomodoro and free timer, configurable work/rest intervals, optional task association, sound and notifications. Ongoing timer notification behavior must follow Android foreground-service and notification rules. Do Not Disturb integration is opt-in and requires the platform's special access.

### Tests (اختبار)
Reflection questionnaires about discipline, priorities and lifestyle. Results are informational prompts, not clinical diagnoses or scientifically validated personality assessments unless independently validated.

## Settings
Language, appearance, notification preferences, sounds, privacy lock/PIN/biometrics, optional backup, widgets, data export/deletion, support and app information.

## Design direction
Modern, calm, polished UI with rounded cards, clear hierarchy, consistent iconography, subtle transitions, accessible contrast and clear loading/empty/error/success states. Use a distinct masculine-neutral visual identity without relying on stereotypes. No generated logo or image assets are assumed at this stage.

## Technical architecture
- Kotlin + Jetpack Compose.
- MVVM with repository boundaries.
- Room for structured local persistence.
- Navigation Compose.
- WorkManager for deferrable background work.
- Android notification APIs for reminders.
- DataStore for preferences.
- Offline-first repositories.

## Platform constraints and safeguards
- Exact alarms may require special access depending on Android version and use case.
- Notifications require runtime permission on supported Android versions.
- Do Not Disturb requires explicit special access.
- Android ongoing notifications are the supported analogue for persistent timer status; do not promise iOS Live Activities.
- Google sign-in alone is not a backup system. Cloud backup is a separate optional feature requiring clear consent.
- Quran text/audio and other third-party content must use trustworthy sources with appropriate licensing.
- Do not present recovery timelines or health estimates as medical facts.
- Any premium entitlement must be validated securely; never include a universal client-side unlock bypass.

## Delivery approach
Build in verifiable stages: project foundation, navigation/design system, local data layer, task/routine flows, timer and notifications, worship and development modules, assistant command layer, settings/accessibility, tests and release validation. Each stage should compile before expanding.
