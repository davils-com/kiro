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

package com.davils.kiro.application.addon.job.internal

import com.davils.kiro.application.addon.system.SystemEvent
import com.davils.kron.core.ClockDisruption
import kotlin.time.Duration

internal fun disruptionOf(event: SystemEvent, isZoneFollowed: Boolean): ClockDisruption? {
    val resumed = (event as? SystemEvent.Resumed)?.let { found ->
        ClockDisruption.Resumed(found.asleepFor?.takeUnless(Duration::isNegative))
    }
    val jumped = (event as? SystemEvent.ClockJumped)?.let { found -> ClockDisruption.Jumped(found.delta) }
    val zoned = (event as? SystemEvent.TimeZoneChanged)?.let { found -> ClockDisruption.ZoneChanged(found.zone) }
    return resumed ?: jumped ?: zoned.takeIf { isZoneFollowed }
}
