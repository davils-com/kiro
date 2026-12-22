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
import com.davils.kiro.ui.components.relativetime.RelativeTime
import com.davils.kiro.ui.components.relativetime.RelativeTimeZone
import kotlinx.datetime.UtcOffset

private val offices: List<RelativeTimeZone> = listOf(
    RelativeTimeZone.of(label = "San Francisco", id = "America/Los_Angeles", fallback = UtcOffset(hours = -8)),
    RelativeTimeZone.of(label = "Berlin", id = "Europe/Berlin", fallback = UtcOffset(hours = 1)),
    RelativeTimeZone.of(label = "Tokyo", id = "Asia/Tokyo", fallback = UtcOffset(hours = 9)),
)

@Composable
internal fun RelativeTimeDemo() {
    RelativeTime(zones = offices, modifier = Modifier.width(320.dp))
}
