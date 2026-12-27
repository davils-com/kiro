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

@file:OptIn(DavilsInternal::class)

package com.davils.kiro.platform.foreign.macos

import com.davils.kiro.platform.foreign.SystemLocale
import com.davils.kiro.platform.foreign.isMacosSystemTest
import com.davils.kore.core.annotation.DavilsInternal
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.collections.shouldNotBeEmpty
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe
import java.time.ZoneId
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Duration.Companion.seconds

private const val WAIT: Long = 60

private const val UNKNOWN: Int = 42

private const val GERMAN: String = "de-DE"

class SystemReadingsTest : FunSpec({
    test("the fake hands out the network, the zone and the locale and follows the network until it is closed") {
        val system = FakeMacosSystem()
        val paths = mutableListOf<NetworkPath>()
        system.timeZone() shouldBe "Europe/Berlin"
        system.locale() shouldBe SystemLocale(listOf("en-US"), "US")
        system.followNetwork { path -> paths += path }?.use { _ ->
            system.networkFollowers shouldBe 1
            system.emit(NetworkPath(PathStatus.Satisfied, isExpensive = false, isConstrained = true))
        }
        system.networkFollowers shouldBe 0
        system.emit(NetworkPath(PathStatus.Unsatisfied, isExpensive = false, isConstrained = false))
        paths shouldBe listOf(NetworkPath(PathStatus.Satisfied, isExpensive = false, isConstrained = true))
        system.isRefusing = true
        system.timeZone() shouldBe null
        system.locale() shouldBe null
        system.followNetwork {} shouldBe null
    }

    test("paths and locales compare their values and show no language") {
        val path = NetworkPath(PathStatus.Satisfiable, isExpensive = true, isConstrained = false)
        path shouldBe NetworkPath(PathStatus.Satisfiable, isExpensive = true, isConstrained = false)
        path.hashCode() shouldBe "$path".hashCode()
        "$path" shouldBe "NetworkPath(status=Satisfiable, isExpensive=true, isConstrained=false)"
        PathStatus.of(PathStatus.Unsatisfied.code) shouldBe PathStatus.Unsatisfied
        PathStatus.of(UNKNOWN) shouldBe PathStatus.Invalid
        val german = { SystemLocale(listOf(GERMAN), "DE") }
        german() shouldBe german()
        german() shouldNotBe SystemLocale(listOf(GERMAN), null)
        german().hashCode() shouldBe german().hashCode()
        val locale = german()
        "$locale" shouldBe "SystemLocale(languages=1)"
    }

    test("macOS names its zone, its languages and its network").config(enabled = isMacosSystemTest) {
        CocoaSystem(isNativeAllowed = true, timeout = 1.minutes).use { system ->
            ZoneId.getAvailableZoneIds() shouldContain system.timeZone().shouldNotBeNull()
            val locale = system.locale()
            locale.shouldNotBeNull()
            locale.languages.shouldNotBeEmpty()
            val told = CountDownLatch(1)
            val followed = system.followNetwork { _ -> told.countDown() }
            followed.shouldNotBeNull()
            followed.use { _ -> told.await(WAIT, TimeUnit.SECONDS) shouldBe true }
        }
        CocoaSystem(timeout = 1.seconds, isNativeAllowed = false).use { system ->
            system.timeZone() shouldBe null
            system.locale() shouldBe null
            system.followNetwork {} shouldBe null
        }
    }
})
