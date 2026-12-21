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

package com.davils.kiro.gallery.demo

import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.davils.kiro.gallery.theme
import com.davils.kiro.ui.components.relativetime.RelativeTime
import com.davils.kiro.ui.components.relativetime.RelativeTimeZone
import com.davils.kiro.ui.components.relativetime.relativeTimeStyle
import kotlinx.datetime.UtcOffset
import kotlin.time.Duration.Companion.minutes

private val markets: List<RelativeTimeZone> = listOf(
    RelativeTimeZone(label = "New York", offset = UtcOffset(hours = -5)),
    RelativeTimeZone(label = "London", offset = UtcOffset.ZERO),
    RelativeTimeZone(label = "Mumbai", offset = UtcOffset(hours = 5, minutes = 30)),
)

@Composable
internal fun RelativeTimeMinutesDemo() {
    val formats = theme.formats
    RelativeTime(
        zones = markets,
        modifier = Modifier.width(320.dp),
        tick = 1.minutes,
        style = relativeTimeStyle().copy(timeText = { time -> formats.time(time) }),
    )
}
