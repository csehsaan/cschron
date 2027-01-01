/*
 * Copyright (c) 2027 CSchron by EHSAAN ULLAH
 *
 * This file is part of CSchron - a minimalist pomodoro timer for Android.
 */

package org.nsh07.pomodoro.ui.statsScreen.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme.colorScheme
import androidx.compose.material3.MaterialTheme.typography
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import org.nsh07.pomodoro.ui.theme.CustomColors.listItemColors
import org.nsh07.pomodoro.ui.theme.TomatoShapeDefaults.cardShape

/**
 * Monochrome Material 3 Expressive total card where ONLY the numeric values
 * dynamically adopt [colorScheme.primary] (unless [monochrome] is true).
 */
@Composable
fun AggregateTotalCard(
    title: String,
    formattedDuration: String,
    subtitle: String = "total",
    monochrome: Boolean = false,
    modifier: Modifier = Modifier
) {
    val numberColor = if (monochrome) colorScheme.onSurface else colorScheme.primary
    val unitColor = colorScheme.onSurface

    val styledDuration = remember(formattedDuration, numberColor, unitColor) {
        buildAnnotatedString {
            var i = 0
            while (i < formattedDuration.length) {
                val start = i
                val isDigit = formattedDuration[i].isDigit()
                while (i < formattedDuration.length && formattedDuration[i].isDigit() == isDigit) {
                    i++
                }
                withStyle(SpanStyle(color = if (isDigit) numberColor else unitColor)) {
                    append(formattedDuration.substring(start, i))
                }
            }
        }
    }

    Column(
        verticalArrangement = Arrangement.spacedBy(16.dp),
        modifier = modifier
            .fillMaxWidth()
            .clip(cardShape)
            .background(listItemColors.containerColor)
            .padding(20.dp)
    ) {
        Text(
            text = title,
            style = typography.headlineSmall,
            color = colorScheme.onSurface
        )

        Row(
            verticalAlignment = Alignment.Bottom,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = styledDuration,
                style = typography.displaySmall
            )
            Text(
                text = subtitle,
                style = typography.titleSmall,
                color = colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(bottom = 5.2.dp)
            )
        }
    }
}
