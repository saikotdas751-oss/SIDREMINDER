# SIDS REMINDER

Offline Android study-routine reminder app (Kotlin, Jetpack Compose, Material 3, Room).
Package: `com.sids.reminder`. Android 11 (API 30) and newer. No login, no internet, no Firebase.

## Get the APK on your phone
Every push to `main` builds the app with GitHub Actions.
Open the **Releases** page of this repository on your phone, download `SidsReminder.apk` from the newest
release and install it (allow "install unknown apps" for your browser when Android asks).

## What it does
- Home: live clock, date, next reminder with countdown, today's progress, reminders on/off button, weekly motivation.
- Routine: add / edit / delete tasks, change times, pick weekdays, custom title and message, per-task reminder switch,
  restore defaults (with confirmation).
- Progress: today's percentage, last-7-days bars, honest statistics (days before setup show "No data").
- Settings: master switches, Bengali/English voice, speed and volume, snooze length, permission status,
  test notification, test voice, battery advice.

## How reminders work
- One `AlarmManager` alarm per routine item, always for the next occurrence. When it fires, the next one is scheduled.
- Exact alarms (`setExactAndAllowWhileIdle`) are used only when Android allows them. Otherwise the app falls back to
  `setAndAllowWhileIdle` (may be late by several minutes) and tells the user in Settings.
- Alarms are rebuilt after reboot, app update, time-zone change, clock change, date change and exact-alarm permission change.
- Notification buttons: Complete, Snooze 5 min, Snooze 10 min. Snooze schedules a real new alarm and survives a reboot.
- Tasks are never completed automatically.
- The 10:00 PM - 12:30 AM session belongs to the day it started and ends at 12:30 AM on the next day.

## Limits (please read)
Phone makers can stop background apps. Reminders cannot be guaranteed on every phone. See the Settings screen for tips.

## Build
`./gradlew assembleDebug` (JDK 17, Android SDK 34). Output: `app/build/outputs/apk/debug/app-debug.apk`.
