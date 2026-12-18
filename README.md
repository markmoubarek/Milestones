# Milestones (Android app + Home screen widget)

Counts down to the next milestone since May 28, 2016: 289 in all (223 still to come as of Dec 17, 2026).
Round days, weeks and anniversaries, repeating digits, palindromes, holiday and history-date hits, hours,
minutes and seconds milestones, math numbers and planet years.

- **App**: a live countdown to the next milestone that ticks every second, a progress bar, your running
  totals, and the full scrolling list.
- **Widget**: the next milestone, days left, a progress bar and the next 3. It refreshes just after midnight.

## Build and install
1. Install Android Studio, then File > Open and pick this folder. Let it sync (it downloads Gradle and the SDK).
2. On the phone: Settings > About phone, tap Build number 7 times, then turn on Developer options > USB debugging.
3. Plug in the phone and press Run. Or use Build > Build APK(s) and copy `app/build/outputs/apk/debug/app-debug.apk` to the phone.
4. Long-press the Home screen > Widgets > Milestones.

Needs Android 8.0 or later. To add or change milestones, edit `curated()` in `Milestones.java`.
Hours, minutes and seconds milestones count from midnight Pacific time on May 28, 2016.
