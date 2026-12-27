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

import com.davils.kaddon.core.health.HealthStatus
import com.davils.kiro.application.addon.system.fixture.ALL_NATIVE
import com.davils.kiro.application.addon.system.fixture.FakePlatform
import com.davils.kiro.application.addon.system.fixture.Plant
import com.davils.kiro.application.addon.system.fixture.eventually
import com.davils.kiro.application.addon.system.fixture.scoped
import com.davils.kiro.application.addon.system.fixture.system
import com.davils.kiro.application.addon.system.internal.LocaleReading
import com.davils.kiro.translation.core.tag.LanguageTag
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.collections.shouldNotContain
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldContain
import io.kotest.matchers.string.shouldNotContain
import io.kotest.matchers.types.shouldBeInstanceOf
import kotlinx.coroutines.async
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.filterIsInstance
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.withTimeout
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Duration.Companion.seconds

private const val SESSION_EVENTS: Int = 4

private const val HOLDS: Int = 3

private const val OPENED: String = "The system tells and does what its platform supports"

private const val GONE: String = "The bus of the system is gone, so its events are missing until it is back"

private const val CHANGED: String = "What the system tells and does changed"

private const val UNOPENED: String = "A source of the system could not be opened, so its events are missing"

private val QUIET: SystemBuilder.() -> Unit = { detectorInterval = 1.minutes }

class SystemTest : FunSpec({
    test("reports the capabilities of the platform and the detector and logs what is missing once") {
        scoped { scope ->
            val platform = FakePlatform(capabilities = setOf(SystemCapability.NetworkEvents))
            val plant = Plant(platform)
            val application = plant.started(scope)
            application.system.capabilities shouldBe setOf(SystemCapability.NetworkEvents, SystemCapability.Detector)
            val opened = plant.logging.fieldsOf(OPENED).single()
            opened["supported"] shouldBe "2"
            opened.getValue("missing") shouldContain SystemCapability.LockEvents.name
            platform.holder shouldBe "plant"
            application.host.health().status shouldBe HealthStatus.Up
            application.stop().isClean shouldBe true
            platform.isClosed shouldBe true
        }
    }

    test("runs with the detector alone when the platform fails to open and degrades the health") {
        scoped { scope ->
            val platform = FakePlatform().apply { isFailing = true }
            val plant = Plant(platform)
            val application = plant.started(scope)
            application.system.capabilities shouldBe setOf(SystemCapability.Detector)
            val failed = "The sources of the system could not be opened, so only the detector runs"
            plant.logging.messages shouldContain failed
            application.host.health().status shouldBe HealthStatus.Degraded
            application.stop()
        }
    }

    test("hands out the lock and the session once per change") {
        scoped { scope ->
            val plant = Plant()
            val application = plant.started(scope, describe = QUIET)
            val sink = plant.platform.sink()
            sink.locked(true)
            sink.locked(true)
            sink.locked(false)
            sink.active(false)
            sink.active(true)
            sink.active(true)
            eventually { plant.events.size >= SESSION_EVENTS }
            delay(100.milliseconds)
            plant.events.map { event -> event::class.simpleName } shouldBe
                listOf("ScreenLocked", "ScreenUnlocked", "SessionInactive", "SessionActive")
            plant.events.forEach { event -> event.source shouldBe EventSource.Os }
            plant.events.first().kind shouldBe SystemEventKind.Session
            application.stop()
        }
    }

    test("follows the network in its state and in the events") {
        scoped { scope ->
            val plant = Plant()
            val application = plant.started(scope, describe = QUIET)
            application.system.connectivity.value shouldBe Connectivity.Unknown
            val sink = plant.platform.sink()
            sink.connectivity(Connectivity.Online, isMetered = false)
            sink.connectivity(Connectivity.Online, isMetered = false)
            sink.connectivity(Connectivity.Online, isMetered = true)
            eventually { plant.events.size >= 2 }
            val changed = plant.events.last().shouldBeInstanceOf<SystemEvent.ConnectivityChanged>()
            changed.connectivity shouldBe Connectivity.Online
            changed.isMetered shouldBe true
            changed.kind shouldBe SystemEventKind.Network
            "$changed" shouldBe "ConnectivityChanged(source=Os, connectivity=Online)"
            application.system.connectivity.value shouldBe Connectivity.Online
            application.stop()
        }
    }

    test("reads a new zone and leaves out the same one and one that is not known") {
        scoped { scope ->
            val plant = Plant()
            val application = plant.started(scope, describe = QUIET)
            val sink = plant.platform.sink()
            sink.zoneChanged("Europe/Berlin")
            sink.zoneChanged("Mars/Olympus")
            sink.zoneChanged("x".repeat(Limits.MAX_NAME_LENGTH + 1))
            sink.zoneChanged("UTC")
            val changed = plant.awaitEvent { event -> event is SystemEvent.TimeZoneChanged }
            changed.shouldBeInstanceOf<SystemEvent.TimeZoneChanged>().zone.id shouldBe "UTC"
            "$changed" shouldNotContain "UTC"
            plant.events.size shouldBe 1
            plant.logging.messages shouldContain "The system named a time zone that is not known, so it was left out"
            application.stop()
        }
    }

    test("reads new languages and a region and leaves out what did not change") {
        scoped { scope ->
            val plant = Plant()
            val application = plant.started(scope, describe = QUIET)
            val sink = plant.platform.sink()
            sink.localeChanged(LocaleReading(languages = listOf("en-US"), region = "US"))
            sink.localeChanged(LocaleReading(languages = listOf("de-DE", "not a tag", "en"), region = "at"))
            val changed = plant.awaitEvent { event -> event is SystemEvent.LocaleChanged }
            val locale = changed.shouldBeInstanceOf<SystemEvent.LocaleChanged>()
            locale.locales shouldBe listOf(LanguageTag.of("de-DE"), LanguageTag.of("en"))
            locale.region shouldBe "AT"
            "$locale" shouldBe "LocaleChanged(source=Os, locales=2)"
            plant.events.size shouldBe 1
            application.stop()
        }
    }

    test("hands out every language of the system from the start on and after a change") {
        scoped { scope ->
            val start = LocaleReading(languages = listOf("ca-ES", "es-ES", "not a tag", "en"), region = "ES")
            val plant = Plant(FakePlatform(locale = start))
            val application = plant.started(scope) {
                QUIET()
                ignore(SystemEventKind.Locale)
            }
            val session = application.system
            session.locales.value shouldBe listOf("ca-ES", "es-ES", "en").map(LanguageTag::of)
            plant.platform.sink().localeChanged(LocaleReading(languages = listOf("de", "en"), region = "DE"))
            session.locales.first { found -> found.first() == LanguageTag.of("de") }.size shouldBe 2
            plant.events.none { event -> event is SystemEvent.LocaleChanged } shouldBe true
            application.stop()
            val silent = Plant(FakePlatform(locale = null))
            val other = silent.started(scope, describe = QUIET)
            other.system.locales.value shouldBe emptyList()
            other.stop()
        }
    }

    test("logs what the platform could not open and what it no longer does") {
        scoped { scope ->
            val plant = Plant()
            val application = plant.started(scope, describe = QUIET)
            val sink = plant.platform.sink()
            sink.unavailable(SystemCapability.NetworkEvents, IllegalStateException("The source is gone"))
            sink.unavailable(SystemCapability.LockEvents, cause = null)
            sink.capabilitiesChanged()
            plant.platform.capabilities = ALL_NATIVE - SystemCapability.NetworkEvents
            sink.capabilitiesChanged()
            eventually { CHANGED in plant.logging.messages }
            val missing = plant.logging.fieldsOf(UNOPENED)
            missing.map { fields -> fields["capability"] } shouldBe listOf("NetworkEvents", "LockEvents")
            missing.first()["cause"] shouldBe "IllegalStateException"
            plant.logging.messages.count { message -> message == CHANGED } shouldBe 1
            application.stop()
        }
    }

    test("takes the region of the first language when the system names none") {
        scoped { scope ->
            val plant = Plant()
            val application = plant.started(scope, describe = QUIET)
            plant.platform.sink().localeChanged(LocaleReading(languages = listOf("fr-CA"), region = "nowhere"))
            val changed = plant.awaitEvent { event -> event is SystemEvent.LocaleChanged }
            changed.shouldBeInstanceOf<SystemEvent.LocaleChanged>().region shouldBe "CA"
            application.stop()
        }
    }

    test("hands out the events through the session as well as on the topic") {
        scoped { scope ->
            val plant = Plant()
            val application = plant.started(scope, describe = QUIET)
            val session = application.system
            val sink = plant.platform.sink()
            val received = withTimeout(5.seconds) {
                val waiting = scope.async {
                    session.events.filterIsInstance<SystemEvent.ScreenLocked>().first()
                }
                delay(100.milliseconds)
                sink.locked(true)
                waiting.await()
            }
            received.source shouldBe EventSource.Os
            plant.awaitEvent { event -> event is SystemEvent.ScreenLocked }
            "$session" shouldContain "capabilities="
            application.stop()
        }
    }

    test("leaves out the kinds the application switched off") {
        scoped { scope ->
            val plant = Plant()
            val application = plant.started(scope) {
                detectorInterval = 1.minutes
                ignore(SystemEventKind.Session, SystemEventKind.Power)
            }
            val sink = plant.platform.sink()
            val released = MutableStateFlow(false)
            sink.locked(true)
            sink.suspending(5.seconds) { released.value = true }
            sink.connectivity(Connectivity.Offline, isMetered = null)
            plant.awaitEvent { event -> event is SystemEvent.ConnectivityChanged }
            eventually { released.value }
            plant.events.map { event -> event.kind } shouldNotContain SystemEventKind.Session
            plant.events.map { event -> event.kind } shouldNotContain SystemEventKind.Power
            application.stop()
        }
    }

    test("starts the shutdown of the application once when the system shuts down") {
        scoped { scope ->
            val plant = Plant()
            val application = plant.started(scope, describe = QUIET)
            val sink = plant.platform.sink()
            val releases = MutableStateFlow(0)
            sink.shutdownPending { releases.update { count -> count + 1 } }
            sink.shutdownPending { releases.update { count -> count + 1 } }
            plant.awaitEvent { event -> event is SystemEvent.ShutdownPending }
            val report = withTimeout(10.seconds) { application.shutdown.awaitTermination() }
            "${report.reason}" shouldContain "com.davils.kiro.system"
            eventually { releases.value == 2 }
            plant.logging.messages shouldContain "The system shuts down, so the application shuts down as well"
        }
    }

    test("holds the shutdown of the system until the whole application ended") {
        scoped { scope ->
            val plant = Plant()
            val releases = MutableStateFlow(0)
            val seen = MutableStateFlow<Pair<Int, Boolean>?>(null)
            val application = plant.started(scope, describe = QUIET)
            val sink = plant.platform.sink()
            val _ = application.shutdown.register {
                flush {
                    task("last") {
                        after("kaddon.plant.finish")
                        action {
                            sink.shutdownPending { releases.update { count -> count + 1 } }
                            seen.value = releases.value to plant.platform.isClosed
                        }
                    }
                }
            }
            repeat(2) { sink.shutdownPending { releases.update { count -> count + 1 } } }
            val _ = withTimeout(10.seconds) { application.shutdown.awaitTermination() }
            seen.value shouldBe (0 to false)
            eventually { releases.value == HOLDS && plant.platform.isClosed }
        }
    }

    test("degrades while the bus of the system is gone") {
        scoped { scope ->
            val plant = Plant()
            val application = plant.started(scope, describe = QUIET)
            val sink = plant.platform.sink()
            sink.reachable(false)
            eventually { GONE in plant.logging.messages }
            application.host.health().status shouldBe HealthStatus.Degraded
            sink.reachable(true)
            eventually { "The bus of the system is back" in plant.logging.messages }
            application.host.health().status shouldBe HealthStatus.Up
            application.stop()
        }
    }

    test("lets the shutdown of the system go at once when the kind is switched off") {
        scoped { scope ->
            val plant = Plant()
            val application = plant.started(scope) {
                detectorInterval = 1.minutes
                ignore(SystemEventKind.Shutdown)
            }
            val released = MutableStateFlow(false)
            plant.platform.sink().shutdownPending { released.value = true }
            eventually { released.value }
            application.shutdown.isStarted shouldBe false
            application.stop()
        }
    }

    test("compares a new zone with the one the platform read when it opened") {
        scoped { scope ->
            val platform = FakePlatform(capabilities = ALL_NATIVE, zone = "Asia/Tokyo", locale = null)
            val plant = Plant(platform)
            val application = plant.started(scope, describe = QUIET)
            plant.platform.sink().zoneChanged("Asia/Tokyo")
            plant.platform.sink().zoneChanged("UTC")
            plant.awaitEvent { event -> event is SystemEvent.TimeZoneChanged }.shouldNotBeNull()
            plant.events.size shouldBe 1
            application.stop()
        }
    }

    test("takes the zone of the system when the platform reads none") {
        scoped { scope ->
            val platform = FakePlatform(capabilities = emptySet(), zone = null, locale = null)
            val plant = Plant(platform)
            val application = plant.started(scope, describe = QUIET)
            application.system.capabilities shouldBe setOf(SystemCapability.Detector)
            application.stop()
        }
    }
})
