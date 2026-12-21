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
import com.davils.kore.core.annotation.DavilsDsl
import com.davils.kore.core.dsl.ValidatingBuilder
import kotlin.time.Duration

/**
 * Describes the addon [System] in `install(System) { … }`.
 *
 * Not thread-safe; it is used by one thread while the application is described and cannot be changed after it was
 * built.
 *
 * @since 1.0.0
 */
@DavilsDsl
public class SystemBuilder internal constructor() : ValidatingBuilder<SystemConfiguration>() {
    private val inhibitions: MutableSet<Inhibition> = mutableSetOf()
    private val ignored: MutableSet<SystemEventKind> = mutableSetOf()

    override val subject: String get() = "system"

    /**
     * The longest an inhibitor may be held, more than zero and at most [Limits.MAX_INHIBITION];
     * [Limits.DEFAULT_MAX_INHIBITION] by default. The settings of an administrator may only make it shorter.
     *
     * @throws IllegalStateException if the builder was already built.
     * @since 1.0.0
     */
    public var maxInhibition: Duration = Limits.DEFAULT_MAX_INHIBITION
        set(value) {
            checkOpen()
            field = value
        }

    /**
     * The time between two samples of the detector, from [Limits.MIN_DETECTOR_INTERVAL] to
     * [Limits.MAX_DETECTOR_INTERVAL]; [Limits.DEFAULT_DETECTOR_INTERVAL] by default.
     *
     * @throws IllegalStateException if the builder was already built.
     * @since 1.0.0
     */
    public var detectorInterval: Duration = Limits.DEFAULT_DETECTOR_INTERVAL
        set(value) {
            checkOpen()
            field = value
        }

    /**
     * The difference between the wall clock and the monotonic time source that the detector tolerates before it reports
     * a jump, from [Limits.MIN_DETECTOR_TOLERANCE] to [Limits.MAX_DETECTOR_TOLERANCE];
     * [Limits.DEFAULT_DETECTOR_TOLERANCE] by default.
     *
     * @throws IllegalStateException if the builder was already built.
     * @since 1.0.0
     */
    public var detectorTolerance: Duration = Limits.DEFAULT_DETECTOR_TOLERANCE
        set(value) {
            checkOpen()
            field = value
        }

    internal var platform: SystemPlatform? = null

    internal var dedupeWindow: Duration = Limits.DEDUPE_WINDOW

    /**
     * Allows inhibitors of [kinds]. Every kind that is not allowed is refused with [InhibitRefusal.Policy]; the
     * settings of an administrator may name other kinds, and then theirs apply.
     *
     * @param kinds the kinds.
     * @throws IllegalStateException if the builder was already built.
     * @since 1.0.0
     */
    public fun allow(vararg kinds: Inhibition) {
        checkOpen()
        inhibitions += kinds
    }

    /**
     * Switches events of [kinds] off; every kind is on by default. The settings of an administrator may switch a kind
     * on or off again.
     *
     * @param kinds the kinds.
     * @throws IllegalStateException if the builder was already built.
     * @since 1.0.0
     */
    public fun ignore(vararg kinds: SystemEventKind) {
        checkOpen()
        ignored += kinds
    }

    override fun assemble(): SystemConfiguration = SystemConfiguration(
        inhibitions = inhibitions.toSet(),
        maxInhibition = maxInhibition,
        detectorInterval = detectorInterval,
        detectorTolerance = detectorTolerance,
        ignored = ignored.toSet(),
        platform = platform,
        dedupeWindow = dedupeWindow,
    )
}
