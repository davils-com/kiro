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

import com.davils.kore.core.validation.violation.ViolationCode

/**
 * The codes of the violations by which the addon [System] refuses a description or the settings of an administrator.
 *
 * @since 1.0.0
 */
public object ViolationCodes {
    /**
     * The longest inhibitor is not positive or longer than [Limits.MAX_INHIBITION].
     *
     * @since 1.0.0
     */
    public val INVALID_MAX_INHIBITION: ViolationCode = ViolationCode("kiro.application.system.invalid-max-inhibition")

    /**
     * The interval of the detector lies outside of [Limits.MIN_DETECTOR_INTERVAL] to [Limits.MAX_DETECTOR_INTERVAL].
     *
     * @since 1.0.0
     */
    public val INVALID_DETECTOR_INTERVAL: ViolationCode =
        ViolationCode("kiro.application.system.invalid-detector-interval")

    /**
     * The tolerance of the detector lies outside of [Limits.MIN_DETECTOR_TOLERANCE] to [Limits.MAX_DETECTOR_TOLERANCE].
     *
     * @since 1.0.0
     */
    public val INVALID_DETECTOR_TOLERANCE: ViolationCode =
        ViolationCode("kiro.application.system.invalid-detector-tolerance")

    /**
     * The settings name an inhibitor or a kind of event that does not exist.
     *
     * @since 1.0.0
     */
    public val UNKNOWN_NAME: ViolationCode = ViolationCode("kiro.application.system.unknown-name")
}
