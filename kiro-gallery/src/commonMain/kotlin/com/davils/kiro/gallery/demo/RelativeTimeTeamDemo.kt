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

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.components.card.Card
import com.davils.kiro.ui.components.card.CardContent
import com.davils.kiro.ui.components.card.CardDescription
import com.davils.kiro.ui.components.card.CardHeader
import com.davils.kiro.ui.components.card.CardTitle
import com.davils.kiro.ui.components.relativetime.RelativeTime
import com.davils.kiro.ui.components.relativetime.RelativeTimeRow
import com.davils.kiro.ui.components.relativetime.RelativeTimeZone
import com.davils.kiro.ui.components.status.Status
import com.davils.kiro.ui.components.status.StatusTone
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.UtcOffset

private val WORKDAY: IntRange = 9..17

private val team: List<RelativeTimeZone> = listOf(
    RelativeTimeZone(label = "Amara · Lagos", offset = UtcOffset(hours = 1)),
    RelativeTimeZone(label = "Jonas · Stockholm", offset = UtcOffset(hours = 1)),
    RelativeTimeZone(label = "Mei · Singapore", offset = UtcOffset(hours = 8)),
    RelativeTimeZone(label = "Diego · Mexico City", offset = UtcOffset(hours = -6)),
)

@Composable
internal fun RelativeTimeTeamDemo() {
    Card(modifier = Modifier.width(400.dp)) {
        CardHeader {
            CardTitle(text = "Team hours")
            CardDescription(text = "A green dot marks who is at work right now.")
        }
        CardContent {
            RelativeTime(zones = team) { zone, time, offset ->
                TeamRow(zone = zone, time = time, offset = offset)
            }
        }
    }
}

@Composable
private fun TeamRow(zone: RelativeTimeZone, time: LocalDateTime, offset: UtcOffset) {
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
        Status(tone = StatusTone.Success.takeIf { time.hour in WORKDAY } ?: StatusTone.Neutral)
        RelativeTimeRow(zone = zone, time = time, offset = offset)
    }
}
