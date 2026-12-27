/*
 * Copyright 2026 Davils
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.davils.kiro.ui.components.calendar

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import kotlinx.coroutines.delay
import kotlinx.datetime.DatePeriod
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.atStartOfDayIn
import kotlinx.datetime.plus
import kotlinx.datetime.toLocalDateTime
import kotlinx.datetime.todayIn
import kotlin.time.Duration
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Instant

private val LONGEST_WAIT: Duration = 1.minutes

@Composable
internal fun rememberCurrentDay(): LocalDate {
    val clock = LocalClock.current
    val zone = LocalTimeZone.current
    var day by remember(clock, zone) { mutableStateOf(clock.todayIn(zone)) }
    LaunchedEffect(clock, zone) {
        while (true) {
            val now = clock.now()
            day = now.toLocalDateTime(zone).date
            delay(untilNextLook(now = now, zone = zone))
        }
    }
    return day
}

internal fun untilNextLook(now: Instant, zone: TimeZone): Duration {
    val tomorrow = now.toLocalDateTime(zone).date + DatePeriod(days = 1)
    return minOf(a = tomorrow.atStartOfDayIn(zone) - now, b = LONGEST_WAIT)
}
