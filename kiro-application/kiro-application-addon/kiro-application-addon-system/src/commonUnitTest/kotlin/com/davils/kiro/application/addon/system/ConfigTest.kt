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

import com.davils.kaddon.core.addon.AddonId
import com.davils.kiro.application.addon.config.Config
import com.davils.kiro.application.addon.system.config.system
import com.davils.kiro.application.addon.system.fixture.Plant
import com.davils.kiro.application.addon.system.fixture.eventually
import com.davils.kiro.application.addon.system.fixture.scoped
import com.davils.kiro.application.addon.system.fixture.system
import com.davils.kore.core.outcome.failureOrNull
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldContain
import io.kotest.matchers.types.shouldBeInstanceOf
import kotlin.time.Duration
import kotlin.time.Duration.Companion.hours
import kotlin.time.Duration.Companion.minutes

private const val PATH: String = "config://system.yaml"

private val HOLDER: AddonId = AddonId("com.acme.backup")

private val REASON: InhibitReason = InhibitReason("backup.upload")

private const val INHIBIT: String = "inhibit:"

private const val DETECTOR: String = "detector:"

private const val EVENTS: String = "events:"

private const val WITHDRAWN: String = "The settings of the system are gone, so the last ones stay in force"

private val NEWLINE: String = Char(10).toString()

private fun yaml(vararg lines: String): String = lines.joinToString(separator = NEWLINE, postfix = NEWLINE)

private suspend fun SystemSession.held(kind: Inhibition, timeout: Duration = 10.minutes): InhibitResult =
    inhibit(holder = HOLDER, kind = kind, reason = REASON, timeout = timeout)

@Suppress("MissingUseCall")
private suspend fun SystemSession.handleOf(kind: Inhibition): InhibitionHandle {
    val granted = held(kind = kind, timeout = 1.hours)
    return granted.shouldBeInstanceOf<InhibitResult.Granted>().handle
}

class ConfigTest : FunSpec({
    test("lets the settings allow and shorten what the application did not") {
        scoped { scope ->
            val plant = Plant()
            val text = yaml(INHIBIT, "  allowed: [display]", "  maxDuration: 30m", EVENTS, "  network: false")
            plant.write(scope = scope, path = PATH, text = text)
            val application = plant.started(scope, config = { system() }) {
                allow(Inhibition.Sleep)
                detectorInterval = 1.minutes
            }
            val session = application.system
            session.held(Inhibition.Sleep) shouldBe InhibitResult.Refused(InhibitRefusal.Policy)
            session.held(Inhibition.Display, timeout = 1.hours) shouldBe InhibitResult.Refused(InhibitRefusal.Limit)
            session.held(Inhibition.Display).shouldBeInstanceOf<InhibitResult.Granted>()
            plant.platform.sink().connectivity(Connectivity.Online, isMetered = null)
            plant.platform.sink().locked(true)
            plant.awaitEvent { event -> event is SystemEvent.ScreenLocked }
            plant.events.none { event -> event is SystemEvent.ConnectivityChanged } shouldBe true
            application.stop()
        }
    }

    test("keeps the kinds of the application when the settings name none and switches a kind on again") {
        scoped { scope ->
            val plant = Plant()
            val text = yaml(DETECTOR, "  interval: 1m", "  tolerance: 5s", EVENTS, "  session: true")
            plant.write(scope = scope, path = PATH, text = text)
            val application = plant.started(scope, config = { system(environmentPrefix = null) }) {
                allow(Inhibition.Idle)
                ignore(SystemEventKind.Session)
            }
            application.system.held(Inhibition.Idle).shouldBeInstanceOf<InhibitResult.Granted>()
            plant.platform.sink().locked(true)
            plant.awaitEvent { event -> event is SystemEvent.ScreenLocked }.shouldNotBeNull()
            application.stop()
        }
    }

    test("ends the inhibitors a changed policy no longer allows and shortens those it allows for less") {
        scoped { scope ->
            val plant = Plant()
            plant.write(scope = scope, path = PATH, text = yaml(INHIBIT, "  allowed: [display, idle]"))
            val application = plant.started(scope, config = { system() }) { detectorInterval = 1.minutes }
            val session = application.system

            @Suppress("MissingUseCall")
            val display = session.handleOf(Inhibition.Display)

            @Suppress("MissingUseCall")
            val idle = session.handleOf(Inhibition.Idle)
            val changed = yaml(INHIBIT, "  allowed: [idle]", "  maxDuration: 1s")
            plant.write(scope = scope, path = PATH, text = changed)
            eventually { !display.isHeld && !idle.isHeld }
            val ended = plant.logging.fieldsOf("An inhibitor ended")
            ended.map { fields -> fields["ending"] }.toSet() shouldBe
                setOf(InhibitionEnding.Revoked.name, InhibitionEnding.Expired.name)
            application.stop()
        }
    }

    test("holds nothing that a changed policy forbade while the system was asked") {
        scoped { scope ->
            val plant = Plant()
            plant.write(scope = scope, path = PATH, text = yaml(INHIBIT, "  allowed: [display, sleep]"))
            val application = plant.started(scope, config = { system() }) { detectorInterval = 1.minutes }
            val session = application.system

            @Suppress("MissingUseCall")
            val display = session.handleOf(Inhibition.Display)
            plant.platform.onInhibit = {
                plant.write(scope = scope, path = PATH, text = yaml(INHIBIT, "  allowed: [idle]"))
                eventually { !display.isHeld }
            }
            session.held(Inhibition.Sleep) shouldBe InhibitResult.Refused(InhibitRefusal.Policy)
            plant.platform.held.all { hold -> hold.isClosed } shouldBe true
            application.stop()
        }
    }

    test("keeps the last settings in force when Config is unloaded") {
        scoped { scope ->
            val plant = Plant()
            plant.write(scope = scope, path = PATH, text = yaml(INHIBIT, "  allowed: [display]"))
            val application = plant.started(scope, config = { system() }) {
                allow(Inhibition.Sleep)
                detectorInterval = 1.minutes
            }
            val session = application.system
            session.held(Inhibition.Sleep) shouldBe InhibitResult.Refused(InhibitRefusal.Policy)
            application.host.unload(Config.id).failureOrNull() shouldBe null
            eventually { WITHDRAWN in plant.logging.messages }
            session.held(Inhibition.Sleep) shouldBe InhibitResult.Refused(InhibitRefusal.Policy)
            session.held(Inhibition.Display).shouldBeInstanceOf<InhibitResult.Granted>()
            application.stop()
        }
    }

    test("refuses the start for settings that name what does not exist or break a bound") {
        scoped { scope ->
            listOf(
                yaml(INHIBIT, "  allowed: [coffee]"),
                yaml(INHIBIT, "  maxDuration: 9h"),
                yaml(DETECTOR, "  interval: 1ms"),
                yaml(DETECTOR, "  tolerance: 1h"),
                yaml(EVENTS, "  weather: true"),
            ).forEach { text ->
                val plant = Plant()
                plant.write(scope = scope, path = PATH, text = text)
                plant.refused(scope, config = { system() }).shouldNotBeNull()
            }
        }
    }

    test("refuses a description that breaks a bound") {
        val builder = SystemBuilder().apply {
            maxInhibition = 9.hours
            detectorInterval = 2.hours
            detectorTolerance = Duration.ZERO
        }
        builder.validate().errors.map { violation -> violation.code } shouldBe listOf(
            ViolationCodes.INVALID_MAX_INHIBITION,
            ViolationCodes.INVALID_DETECTOR_INTERVAL,
            ViolationCodes.INVALID_DETECTOR_TOLERANCE,
        )
        val built = SystemBuilder().apply { allow(Inhibition.Sleep) }
        "${built.build()}" shouldContain "inhibitions=[Sleep]"
    }
})
