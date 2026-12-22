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

import com.davils.kiro.application.addon.system.fixture.FakeHold
import com.davils.kiro.application.addon.system.fixture.FakePage
import com.davils.kiro.application.addon.system.fixture.PageSink
import com.davils.kiro.application.addon.system.fixture.SCREEN
import com.davils.kiro.application.addon.system.fixture.scoped
import com.davils.kiro.application.addon.system.internal.BrowserPlatform
import com.davils.kiro.application.addon.system.internal.Listeners
import com.davils.kiro.application.addon.system.internal.LocaleReading
import com.davils.kiro.application.addon.system.internal.PageTarget
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldContain
import io.kotest.matchers.types.shouldBeInstanceOf
import kotlinx.coroutines.CoroutineScope

private const val HOLDER: String = "plant"

private suspend fun followed(scope: CoroutineScope) {
    val page = FakePage()
    val sink = PageSink()
    val source = BrowserPlatform(page).open(sink, scope, HOLDER)
    source.capabilities shouldBe setOf(
        SystemCapability.SuspendEvents,
        SystemCapability.NetworkEvents,
        SystemCapability.LocaleEvents,
        SystemCapability.TimeZoneEvents,
        SystemCapability.ShutdownEvents,
        SystemCapability.InhibitDisplay,
    )
    source.zone shouldBe "Europe/Paris"
    source.locale shouldBe LocaleReading(listOf("fr-FR"), null)
    page.fire(PageTarget.Document, "freeze")
    page.fire(PageTarget.Document, "resume")
    page.isReachable = false
    page.type = "cellular"
    page.fire(PageTarget.Window, "offline")
    page.isReachable = null
    page.type = null
    page.fire(PageTarget.Connection, "change")
    page.fire(PageTarget.Window, "languagechange")
    page.fire(PageTarget.Document, "visibilitychange")
    page.zone = null
    page.fire(PageTarget.Document, "visibilitychange")
    page.fire(PageTarget.Window, "pagehide", isKept = true)
    page.fire(PageTarget.Window, "pagehide")
    sink.calls shouldBe listOf(
        "connectivity:Online:false",
        "suspending:none",
        "resumed",
        "connectivity:Offline:true",
        "connectivity:Unknown:none",
        "locale:[fr-FR]",
        "zone:Europe/Paris",
        "shutdown",
    )
    source.inhibit(Inhibition.Display, InhibitReason(SCREEN)).shouldBeInstanceOf<FakeHold>()
    source.inhibit(Inhibition.Sleep, InhibitReason(SCREEN)) shouldBe null
    "$source" shouldContain "BrowserSource"
    source.close()
    page.listeners.size shouldBe 0
}

private suspend fun bare(scope: CoroutineScope) {
    val sink = PageSink()
    BrowserPlatform(FakePage(isPresent = false)).open(sink, scope, HOLDER).capabilities shouldBe emptySet()
    val bare = FakePage(hasLifecycle = false, hasNetwork = false, hasWakeLock = false)
    bare.isBroken = true
    val source = BrowserPlatform(bare).open(sink, scope, HOLDER)
    source.capabilities shouldBe setOf(
        SystemCapability.LocaleEvents,
        SystemCapability.TimeZoneEvents,
        SystemCapability.ShutdownEvents,
    )
    "${BrowserPlatform(bare)}" shouldBe "BrowserPlatform"
    "${Listeners(bare)}" shouldBe "Listeners(0)"
}

class BrowserTest : FunSpec({
    test("follows the page lifecycle, the network, the languages, the zone and the end of the page") {
        scoped { scope -> followed(scope) }
    }

    test("reports nothing outside of a page and only what a page offers") {
        scoped { scope -> bare(scope) }
    }
})
