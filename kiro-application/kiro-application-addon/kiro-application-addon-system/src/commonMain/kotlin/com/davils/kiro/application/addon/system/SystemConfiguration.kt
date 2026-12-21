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

package com.davils.kiro.application.addon.system

import com.davils.kiro.application.addon.system.internal.SystemPlatform
import com.davils.kore.core.validation.Validatable
import com.davils.kore.core.validation.ValidationScope
import kotlin.time.Duration

/**
 * The validated description of the addon [System], made by [SystemBuilder].
 *
 * Immutable and safe to share between threads.
 *
 * @property inhibitions the kinds of inhibitors the application allows; none unless it names them.
 * @property maxInhibition the longest an inhibitor may be held.
 * @property detectorInterval the time between two samples of the detector.
 * @property detectorTolerance the difference between the wall clock and the monotonic time source the detector
 * tolerates.
 * @property ignored the kinds of events that are switched off.
 * @property platform the platform a test hands in, or `null` for the one the application runs on.
 * @property dedupeWindow within how long an event of the system and one of the detector count as the same change.
 * @since 1.0.0
 */
public class SystemConfiguration internal constructor(
    public val inhibitions: Set<Inhibition>,
    public val maxInhibition: Duration,
    public val detectorInterval: Duration,
    public val detectorTolerance: Duration,
    public val ignored: Set<SystemEventKind>,
    internal val platform: SystemPlatform?,
    internal val dedupeWindow: Duration = Limits.DEDUPE_WINDOW,
) : Validatable {
    override fun ValidationScope.validate() {
        if (!maxInhibition.isPositive() || maxInhibition > Limits.MAX_INHIBITION) {
            val message = "must be more than zero and at most ${Limits.MAX_INHIBITION}"
            fail(::maxInhibition, message, ViolationCodes.INVALID_MAX_INHIBITION)
        }
        if (detectorInterval !in Limits.MIN_DETECTOR_INTERVAL..Limits.MAX_DETECTOR_INTERVAL) {
            val message = "must be from ${Limits.MIN_DETECTOR_INTERVAL} to ${Limits.MAX_DETECTOR_INTERVAL}"
            fail(::detectorInterval, message, ViolationCodes.INVALID_DETECTOR_INTERVAL)
        }
        if (detectorTolerance !in Limits.MIN_DETECTOR_TOLERANCE..Limits.MAX_DETECTOR_TOLERANCE) {
            val message = "must be from ${Limits.MIN_DETECTOR_TOLERANCE} to ${Limits.MAX_DETECTOR_TOLERANCE}"
            fail(::detectorTolerance, message, ViolationCodes.INVALID_DETECTOR_TOLERANCE)
        }
    }

    /**
     * Shows the bounds and the kinds.
     *
     * @return the configuration as text.
     * @since 1.0.0
     */
    override fun toString(): String = "SystemConfiguration(inhibitions=$inhibitions, maxInhibition=$maxInhibition, " +
        "detectorInterval=$detectorInterval, detectorTolerance=$detectorTolerance, ignored=$ignored)"
}
