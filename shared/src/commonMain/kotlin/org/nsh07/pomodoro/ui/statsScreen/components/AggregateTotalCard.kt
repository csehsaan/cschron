/*
 * Copyright (c) 2027 CSchron by EHSAAN ULLAH
 *
 * This file is part of CSchron - a minimalist pomodoro timer for Android.
 */

package org.nsh07.pomodoro.ui.statsScreen.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme.colorScheme
import androidx.compose.material3.MaterialTheme.typography
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.nsh07.pomodoro.ui.theme.CustomColors.listItemColors
import org.nsh07.pomodoro.ui.theme.TomatoShapeDefaults.cardShape

/**
 * Editorial monochrome Material 3 Expressive total card featuring oversized,
 * bottom-cropped aggregate duration typography inside a rounded container.
 *
 * Numbers use [colorScheme.onSurface] when [monochrome] is true, or
 * [colorScheme.primary] otherwise.
 */
@Composable
fun AggregateTotalCard(
    title: String,
    formattedDuration: String,
    subtitle: String = "total",
    monochrome: Boolean = false,
    showFullNumbers: Boolean = false,
    modifier: Modifier = Modifier
) {
    val numberColor = if (monochrome) colorScheme.onSurface else colorScheme.primary
    val unitColor = if (monochrome) colorScheme.onSurface.copy(alpha = 0.42f) else colorScheme.onSurfaceVariant

    val styledDuration = remember(formattedDuration, numberColor, unitColor) {
        buildAnnotatedString {
            var i = 0
            while (i < formattedDuration.length) {
                val start = i
                val isDigit = formattedDuration[i].isDigit()
                while (i < formattedDuration.length && formattedDuration[i].isDigit() == isDigit) {
                    i++
                }
                withStyle(
                    SpanStyle(
                        color = if (isDigit) numberColor else unitColor,
                        fontWeight = if (isDigit) FontWeight.Bold else FontWeight.Medium
                    )
                ) {
                    append(formattedDuration.substring(start, i))
                }
            }
        }
    }

    BoxWithConstraints(
        contentAlignment = Alignment.BottomCenter,
        modifier = modifier
            .fillMaxWidth()
            .then(
                if (showFullNumbers) Modifier.padding(vertical = 8.dp)
                else Modifier.height(74.dp).clipToBounds()
            )
    ) {
        val charCount = formattedDuration.length.coerceAtLeast(1)
        val fontSize = remember(maxWidth, charCount) {
            val estimated = (maxWidth.value / (charCount * 0.56f))
            estimated.coerceIn(52f, 96f).sp
        }

        Box(
            contentAlignment = Alignment.BottomCenter,
            modifier = Modifier
                .fillMaxWidth()
                .then(if (showFullNumbers) Modifier else Modifier.offset(y = 6.dp))
        ) {
            Text(
                text = styledDuration,
                fontSize = fontSize,
                lineHeight = fontSize,
                letterSpacing = (-3).sp,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Clip
            )
        }
    }
}
