/*
 * Copyright (c) 2026 Nishant Mishra / Modified for CSchron by EHSAAN ULLAH
 *
 * This file is part of CSchron - a minimalist pomodoro timer for Android.
 */

package org.nsh07.pomodoro.utils

object PlatformBackupHooks {
    var isIgnoringBatteryOptimizations: (() -> Boolean)? = null
    var requestIgnoreBatteryOptimizations: (() -> Unit)? = null
    var scheduleAutoBackup: ((String) -> Unit)? = null
    var cancelAutoBackup: (() -> Unit)? = null
}
