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

package com.davils.kiro.application.addon.autostart.internal

import com.davils.katalog.core.fileSystem
import com.davils.katalog.files.FilePath
import com.davils.kiro.application.addon.autostart.AutostartFailure
import com.davils.kiro.application.addon.autostart.AutostartState
import com.davils.kiro.application.addon.autostart.UnsupportedReason
import com.davils.kiro.application.addon.autostart.config.internal.AutostartConnector
import com.davils.kiro.application.addon.autostart.config.internal.AutostartSettings
import com.davils.kiro.application.addon.autostart.fixture.FakeInspection
import com.davils.kiro.application.addon.autostart.fixture.disk
import com.davils.kiro.application.addon.autostart.fixture.io
import com.davils.kiro.application.addon.autostart.fixture.scoped
import com.davils.kiro.platform.foreign.macos.FakeLoginItems
import com.davils.kiro.platform.foreign.windows.FakePackageIdentity
import com.davils.kiro.platform.foreign.windows.FakeRegistry
import com.davils.kore.core.annotation.DavilsInternal
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe
import kotlin.time.Duration.Companion.seconds

private const val OPT: String = "/opt/plant"

class ValuesTest : FunSpec({
    test("the readings show their kind and compare by their code") {
        val readings = listOf(
            Reading.Absent,
            Reading.Ours,
            Reading.Foreign,
            Reading.DisabledByUser,
            Reading.AwaitingApproval,
            Reading.Managed,
            Reading.Stale,
            Reading.Unconfirmed,
            Reading.Unknown,
            Reading.Failed(AutostartFailure.Storage),
            Reading.Unsupported(UnsupportedReason.Platform),
        )
        readings.map(Reading::toString) shouldBe listOf(
            "Absent",
            "Ours",
            "Foreign",
            "DisabledByUser",
            "AwaitingApproval",
            "Managed",
            "Stale",
            "Unconfirmed",
            "Unknown",
            "Failed(Storage)",
            "Unsupported(Platform)",
        )
        Reading.Failed(AutostartFailure.Storage).hashCode() shouldBe AutostartFailure.Storage.hashCode()
        Reading.Unsupported(UnsupportedReason.Platform).hashCode() shouldBe UnsupportedReason.Platform.hashCode()
        Readings.stateOf(Reading.Foreign) shouldBe AutostartState.Disabled
        Readings.stateOf(Reading.Unknown) shouldBe AutostartState.Disabled
        Readings.stateOf(Reading.Stale) shouldBe AutostartState.Enabled
        Readings.stateOf(Reading.Unconfirmed) shouldBe AutostartState.Enabled
    }

    test("the values of the session show states and flags, never a path") {
        val desire = Desire(isPolicyOn = null, isLocked = true, isWished = false)
        "$desire" shouldBe "Desire(isPolicyOn=none, isLocked=true, isWished=false)"
        desire.hashCode() shouldBe Desire(isPolicyOn = null, isLocked = true, isWished = false).hashCode()
        "${Settled(AutostartState.Enabled)}" shouldBe "Settled(Enabled, isChanged=false, isTampered=false)"
        "${PortalAnswer(response = 0, isAutostart = null)}" shouldBe "PortalAnswer(response=0, isAutostart=unknown)"
        "${AutostartOverlay()}" shouldBe "AutostartOverlay(hasDesire=false)"
        val entry = UnsupportedEntry(UnsupportedReason.Platform)
        val reconciler = Reconciler(entry = entry, inspection = FakeInspection())
        "${Change(reconciler = reconciler, entry = entry, overlay = AutostartOverlay(), isWished = true)}" shouldBe
            "Change(isWished=true)"
        "$reconciler" shouldBe "Reconciler(UnsupportedEntry(Platform))"
        val settings = AutostartSettings(isEnabled = true)
        "$settings" shouldBe "AutostartSettings(isSet=true, isLocked=false, hasWish=false)"
        settings.hashCode() shouldBe AutostartSettings(isEnabled = true).hashCode()
        settings shouldNotBe settings.withWish(isNext = true)
        settings shouldBe AutostartSettings(isEnabled = true)
        "${settings.withWish(isNext = true)}" shouldBe "AutostartSettings(isSet=true, isLocked=false, hasWish=true)"
        "${AutostartSettings(isLocked = true)}" shouldBe "AutostartSettings(isSet=false, isLocked=true, hasWish=false)"
        "${Desire(isPolicyOn = true, isLocked = false, isWished = null)}" shouldBe
            "Desire(isPolicyOn=true, isLocked=false, isWished=none)"
        desire shouldNotBe Desire(isPolicyOn = true, isLocked = true, isWished = false)
        Reading.Failed(AutostartFailure.Storage) shouldNotBe Reading.Failed(AutostartFailure.Registry)
        Reading.Unsupported(UnsupportedReason.Platform) shouldNotBe Reading.Unsupported(UnsupportedReason.NoMount)
        "${AutostartConnector()}" shouldBe "AutostartConnector"
    }

    test("an unsupported entry and an unknown platform do nothing and say why") {
        val entry = UnsupportedEntry(UnsupportedReason.Package)
        entry.launcher shouldBe null
        entry.write() shouldBe Reading.Unsupported(UnsupportedReason.Package)
        entry.remove() shouldBe Reading.Unsupported(UnsupportedReason.Package)
        UnknownPlatform.inspection.failureOf(OPT) shouldBe null
        "$UnknownPlatform" shouldBe "UnknownPlatform"
    }

    test("platforms, entries and the portal name themselves only") {
        val inspection = FakeInspection()
        "${MacosPlatform(items = FakeLoginItems(), inspection = inspection)}" shouldBe "MacosPlatform"
        val registry = FakeRegistry()
        val windows = WindowsPlatform(registry = registry, packages = FakePackageIdentity(), inspection = inspection)
        "$windows" shouldBe "WindowsPlatform"
        "${LinuxPlatform(environment = { _ -> null }, inspection = inspection)}" shouldBe "LinuxPlatform"
        val runKey = RunKeyEntry(registry = FakeRegistry(), name = "plant", launcher = OPT, dispatcher = io())
        "$runKey" shouldBe "RunKeyEntry"
        "${ServiceEntry(items = FakeLoginItems(), launcher = OPT, dispatcher = io())}" shouldBe "ServiceEntry"
        val portal = BackgroundPortal(
            bus = FilePath.parse("/run/bus"),
            dispatcher = io(),
            busTimeout = 1.seconds,
            responseTimeout = 1.seconds,
        )
        "$portal" shouldBe "BackgroundPortal"
        "${DiskInspection(disk())}" shouldBe "DiskInspection"
        scoped { scope ->
            val files = fileSystem(scope) {}
            val marker = PortalMarker(files)
            "$marker" shouldBe "PortalMarker"
            val asking = PortalEntry(portal = portal, marker = marker, launcher = OPT, reason = null)
            "$asking" shouldBe "PortalEntry"
            val unsupported = UnsupportedEntry(UnsupportedReason.Package)
            "${PairedEntry(unsupported, asking)}" shouldBe "PairedEntry(UnsupportedEntry(Package), PortalEntry)"
            val placement = Placement(files = files, appId = "plant", name = "Plant", launcher = OPT, reason = null)
            "$placement" shouldBe "Placement(appId=plant, hasLauncher=true)"
            val nameless = FileEntry(files = files, name = "plant.desktop", launcher = OPT, content = null)
            nameless.write() shouldBe Reading.Failed(AutostartFailure.InvalidLauncher)
            "$nameless" shouldBe "FileEntry"
            files.close()
        }
    }
})
