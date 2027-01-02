# Changelog

## v3.0.6 (2027-01-02)
- **Time-Bracket Fix:** Fixed `Morn` (`Q2`), `Aftn` (`Q3`), `Eve` (`Q4`), and `Night` (`Q1`) pills in the floating `+` add-on sheet by wiring `onQuarterSelected` in `AppScreen.kt` and adding `targetQuarter` support to `StatsViewModel.addTodayFocusTime`.
- **Tablet / Landscape Sidebar:** Replaced the 3-line collapse/expand button in `AppNavigationRail` with the tertiary circular `+` quick-add button and kept the sidebar always collapsed.
- **Dynamic Sidebar Theme:** Wrapped `AppNavigationRail` in `SeededTheme(seedColor = currentTopic.color)` so it matches the active page/topic color.

## v3.0.5 (2027-01-02)
- **Active Topic Sync (`+` button):** Added `StatsViewModel.addTodayFocusTime(deltaMillis)` and wired it to the floating `+` button so added minutes go directly into the active topic (or Overall when on Overall) and update live via Room.
- **4 Time-Bracket Pills:** Added compact **`Morn` · `Aftn` · `Eve` · `Night`** (`Q2`, `Q3`, `Q4`, `Q1`) selector pills in `EditStatBottomSheet` (shown only on the floating `+` add-on sheet, no conflict with pencil edit sheets).
- **Dynamic Topic Colors:** Wrapped the add-on `EditStatBottomSheet` in `SeededTheme(seedColor = currentTopic.color)`.
- **In-App Changelog:** Added `v3.0.5` notes at the top of `UpdatesScreen.kt`.

## v3.0.4 (2027-01-02)
- **Bottom Navigation Bar Fix:** Removed the wrapping `Box(weight(1f))` that pushed the **Settings** tab out of view behind the `+` button; the 3-tab floating toolbar and circular tertiary `+` button now sit centered side-by-side cleanly.
- **Quick Add (`+`) Fix:** Wired `if (showQuickAddSheet)` in `AppScreen.kt` so tapping `+` now opens the empty-by-default `EditStatBottomSheet` with synced presets.
- **Developer Avatar:** Kept `ehsaan_pfp` steady/upright in a `72.dp` circle while only the `84.dp` wavy `Cookie12Sided` frame rotates behind it.
- **In-App Changelog:** Added `v3.0.3` and `v3.0.4` notes at the top of the Updates screen.

## v3.0.3 (2027-01-02)
- **In-App Changelog:** Added release notes for `v2.1.2`, `v3.0.0`, `v3.0.1`, `v3.0.2`, and `v3.0.3` in the Updates screen.
- **Bottom Navigation Bar:** Reduced floating toolbar height from `56.dp` to `46.dp` and selected label size from `16.sp` to `14.sp`.
- **Quick Add (`+`) Button:** Added an independent tertiary-colored circular `+` button beside the Settings tab to open an empty-by-default add-on focus sheet.
- **About Page:** Enlarged and animated the developer cookie profile picture (`84.dp` rotating `Cookie12Sided`), renamed `BuyMeACoffee` to **Support the development** globally, and added the rounded dynamic-color attribution line at the bottom with **`nsh07`** linked to `github.com/nsh07/tomato`.
- **Lighter Backup & Restore:** Removed the auto `.csh` backup section and deleted `AutoBackupHelper.kt`, `AutoBackupWorker.kt`, and `PlatformBackupHooks.kt`, keeping only the clean `.db` Backup & Restore system.

## v3.0.2 (2027-01-01)
- **Backup & Restore:** Fixed manual backup export extension from `.csh` to `.db` so standard `.db` import accepts exported files cleanly.
- **Auto-Backup (`.csh`):** Implemented `AutoBackupHelper` following the Storage Access Framework blueprint (`ACTION_CREATE_DOCUMENT`, persistable read/write URI permissions, `"wt"` overwrite mode with no duplicates, SQLite header validation on restore).
- **Remembered Backup Folder:** Added `getSavedBackupFolderUri()` / `performBackupToSavedFolder()` so both manual and auto-backups reuse the chosen folder without prompting every time.
- **Reset Data Dialog:** Simplified to a clean Material 3 `AlertDialog` with normal default font/color (no red text) that transforms **Reset all** into **Restart app** after clearing data.
- **Stats Page Cards:** Wired `streakCookieAnimation`, `statsCardOrder`, and `hiddenStatsCards` from `StatsScreen` into `StatsMainScreen`.

## v3.0.1 (2027-01-01)
- Removed cropping from Weekly, Monthly, and Yearly totals (always fully visible) and removed the **Full total numbers** toggle from Tweaks.
- Darkened total numbers contrast to match the **Show chart** and **Back** buttons.
- Added **Streak cookie animation** toggle and **Stats page cards** reorder & hide/unhide section in Tweaks.
- Hardened manual backup/restore (safe filenames, SQLite validation before overwriting) and `.csh` auto-backup (excludes WorkManager DB, overwrites existing file).
- About page: removed Instagram link from `CSchron+` header, updated GitHub links to `csehsaan/cschron`, and fixed hardcoded version text to use `BuildKonfig.VERSION_NAME`.

## v3.0.0 (2027-01-01)
- **Crash fix:** Resolved the `v2.1.2` crash caused by `android:tint="?attr/colorControlNormal"` and `@android:color/white` in `build.xml` under Compose Multiplatform Resources.
- Defaulted **Full total numbers** to enabled so Weekly, Monthly, and Yearly totals display without cropping.
- Kept the **Lifetime** card normal and always fully visible.
- Bumped `versionName` to `3.0.0` (`versionCode` `50`) so About, Updates, and the auto-updater report the correct version.

## v2.1.2 (2027-01-01)
- Quick Focus widget: removed divider lines and added `+15`, `+25`, and `+30` pill buttons per topic.
- Topic Tracker widget: removed background cards from each topic category.
- Added oversized aggregate total duration typography for Weekly, Monthly, and Yearly totals.
- Added **Full total numbers** toggle and updated Tweaks icon.

## v2.1.1 (2027-01-01)
- Previous stable release prior to the v3 series.
