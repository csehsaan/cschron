/*
 * Copyright (c) 2026 Nishant Mishra / Modified for CSchron by EHSAAN ULLAH
 *
 * This file is part of CSchron - a minimalist pomodoro timer for Android.
 */

package org.nsh07.pomodoro.service

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.os.Build
import androidx.core.app.NotificationCompat
import org.nsh07.pomodoro.MainActivity
import org.nsh07.pomodoro.R
import org.nsh07.pomodoro.utils.UpdateInfo
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

object UpdateNotificationHelper {
    private const val CHANNEL_ID = "cschron_updates"
    private const val NOTIFICATION_ID = 2004
    const val EXTRA_OPEN_UPDATE_DIALOG = "open_update_dialog"

    fun showUpdateNotification(context: Context, info: UpdateInfo) {
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "CSchron Updates",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "Notifications when a new version of CSchron is available"
            }
            manager.createNotificationChannel(channel)
        }

        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(EXTRA_OPEN_UPDATE_DIALOG, true)
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            NOTIFICATION_ID,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val downloadTarget = info.apkDownloadUrl ?: info.htmlUrl
        val downloadIntent = Intent(Intent.ACTION_VIEW, Uri.parse(downloadTarget)).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK
        }
        val downloadPendingIntent = PendingIntent.getActivity(
            context,
            NOTIFICATION_ID + 1,
            downloadIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val largeIcon = createWavyCookieBitmap(
            sizePx = 128,
            bgColor = Color.parseColor("#24323D"),
            fgColor = Color.parseColor("#D7E8F7")
        )

        val notesPreview = info.releaseNotes
            .lineSequence()
            .filter { it.isNotBlank() }
            .take(3)
            .joinToString("\n")
            .ifBlank { "Tap to view and download the latest CSchron release." }

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.tomato_logo_quick_tile)
            .setLargeIcon(largeIcon)
            .setContentTitle("CSchron v${info.latestVersion} available")
            .setContentText("Tap to download the latest update.")
            .setStyle(
                NotificationCompat.BigTextStyle()
                    .bigText("A new version of CSchron (v${info.latestVersion}) is ready.\n\n$notesPreview")
            )
            .setSubText("CSchron")
            .setColor(Color.parseColor("#24323D"))
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .addAction(
                R.drawable.tomato_logo_quick_tile,
                "Download",
                downloadPendingIntent
            )
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .build()

        manager.notify(NOTIFICATION_ID, notification)
    }

    /** Draws a Material 3 Expressive wavy 12-lobed cookie badge with a download arrow. */
    private fun createWavyCookieBitmap(sizePx: Int, bgColor: Int, fgColor: Int): Bitmap {
        val bitmap = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        val cx = sizePx / 2f
        val cy = sizePx / 2f
        val baseRadius = sizePx * 0.42f
        val amplitude = sizePx * 0.05f
        val lobes = 12

        val cookiePath = Path()
        val steps = 120
        for (i in 0..steps) {
            val angle = (2.0 * PI * i) / steps
            val r = baseRadius + amplitude * sin(angle * lobes).toFloat()
            val x = cx + r * cos(angle).toFloat()
            val y = cy + r * sin(angle).toFloat()
            if (i == 0) cookiePath.moveTo(x, y) else cookiePath.lineTo(x, y)
        }
        cookiePath.close()

        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = bgColor
            style = Paint.Style.FILL
        }
        canvas.drawPath(cookiePath, bgPaint)

        val fgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = fgColor
            style = Paint.Style.STROKE
            strokeWidth = sizePx * 0.07f
            strokeCap = Paint.Cap.ROUND
            strokeJoin = Paint.Join.ROUND
        }
        val arrowTop = cy - sizePx * 0.16f
        val arrowBottom = cy + sizePx * 0.14f
        val headWidth = sizePx * 0.13f
        canvas.drawLine(cx, arrowTop, cx, arrowBottom, fgPaint)
        canvas.drawLine(cx - headWidth, arrowBottom - headWidth * 0.9f, cx, arrowBottom, fgPaint)
        canvas.drawLine(cx + headWidth, arrowBottom - headWidth * 0.9f, cx, arrowBottom, fgPaint)

        return bitmap
    }
}
