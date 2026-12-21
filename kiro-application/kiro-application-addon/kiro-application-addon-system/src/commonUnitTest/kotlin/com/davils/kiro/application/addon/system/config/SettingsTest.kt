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

package com.davils.kiro.application.addon.system.config

import com.davils.kiro.application.addon.system.Inhibition
import com.davils.kiro.application.addon.system.SystemEventKind
import com.davils.kiro.application.addon.system.ViolationCodes
import com.davils.kiro.application.addon.system.config.internal.DetectorSettings
import com.davils.kiro.application.addon.system.config.internal.InhibitSettings
import com.davils.kiro.application.addon.system.config.internal.SystemSettings
import com.davils.kore.core.validation.validate
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe
import kotlin.time.Duration
import kotlin.time.Duration.Companion.hours
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Duration.Companion.seconds

private fun codesOf(settings: SystemSettings) = settings.validate("system").errors.map { violation -> violation.code }

class SettingsTest : FunSpec({
    test("settings become a policy and compare their values") {
        val settings = SystemSettings(
            inhibit = InhibitSettings(allowed = listOf("sleep", "display"), maxDuration = 1.hours),
            detector = DetectorSettings(interval = 1.seconds, tolerance = 3.seconds),
            events = mapOf("timeZone" to false, "power" to true),
        )
        val policy = settings.toPolicy()
        policy.inhibitions shouldBe setOf(Inhibition.Sleep, Inhibition.Display)
        policy.maxInhibition shouldBe 1.hours
        policy.detectorInterval shouldBe 1.seconds
        policy.detectorTolerance shouldBe 3.seconds
        policy.events shouldBe mapOf(SystemEventKind.TimeZone to false, SystemEventKind.Power to true)
        codesOf(settings) shouldBe emptyList()
        settings shouldBe SystemSettings(settings.inhibit, settings.detector, settings.events)
        settings.hashCode() shouldBe SystemSettings(settings.inhibit, settings.detector, settings.events).hashCode()
        settings shouldNotBe SystemSettings()
        "$settings" shouldBe "SystemSettings(inhibit=InhibitSettings(allowed=2, maxDuration=1h), " +
            "detector=DetectorSettings(interval=1s, tolerance=3s), events=2)"
        "${SystemSettings()}" shouldBe "SystemSettings(inhibit=InhibitSettings(allowed=none, maxDuration=none), " +
            "detector=DetectorSettings(interval=none, tolerance=none), events=0)"
        settings.inhibit.hashCode() shouldBe InhibitSettings(listOf("sleep", "display"), 1.hours).hashCode()
        settings.detector.hashCode() shouldBe DetectorSettings(interval = 1.seconds, tolerance = 3.seconds).hashCode()
        SystemSettings().toPolicy().inhibitions shouldBe null
        InhibitSettings(allowed = emptyList()).toInhibitions() shouldBe emptySet()
    }

    test("settings that break a bound or name what does not exist are refused with their codes") {
        codesOf(SystemSettings(inhibit = InhibitSettings(allowed = listOf("coffee")))) shouldBe
            listOf(ViolationCodes.UNKNOWN_NAME)
        codesOf(SystemSettings(inhibit = InhibitSettings(maxDuration = Duration.ZERO))) shouldBe
            listOf(ViolationCodes.INVALID_MAX_INHIBITION)
        codesOf(SystemSettings(inhibit = InhibitSettings(maxDuration = 9.hours))) shouldBe
            listOf(ViolationCodes.INVALID_MAX_INHIBITION)
        codesOf(SystemSettings(detector = DetectorSettings(interval = 1.milliseconds))) shouldBe
            listOf(ViolationCodes.INVALID_DETECTOR_INTERVAL)
        codesOf(SystemSettings(detector = DetectorSettings(tolerance = 1.hours))) shouldBe
            listOf(ViolationCodes.INVALID_DETECTOR_TOLERANCE)
        codesOf(SystemSettings(events = mapOf("weather" to true))) shouldBe listOf(ViolationCodes.UNKNOWN_NAME)
        codesOf(SystemSettings(detector = DetectorSettings(interval = 1.minutes))) shouldBe emptyList()
    }
})
