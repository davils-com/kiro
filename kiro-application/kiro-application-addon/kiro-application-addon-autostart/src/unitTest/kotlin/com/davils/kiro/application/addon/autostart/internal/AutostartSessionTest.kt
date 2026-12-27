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

import com.davils.kiro.application.addon.autostart.AutostartFailure
import com.davils.kiro.application.addon.autostart.AutostartRefusal
import com.davils.kiro.application.addon.autostart.AutostartResult
import com.davils.kiro.application.addon.autostart.AutostartState
import com.davils.kiro.application.addon.autostart.fixture.ENTRY
import com.davils.kiro.application.addon.autostart.fixture.FakeInspection
import com.davils.kiro.application.addon.autostart.fixture.FakePortal
import com.davils.kiro.application.addon.autostart.fixture.Plant
import com.davils.kiro.application.addon.autostart.fixture.control
import com.davils.kiro.application.addon.autostart.fixture.scoped
import com.davils.kiro.platform.foreign.dbus.DbusMock
import com.davils.kore.core.annotation.DavilsInternal
import io.kotest.assertions.nondeterministic.continually
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.shouldBe
import java.util.concurrent.atomic.AtomicBoolean
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.seconds

private val FREE: Desire = Desire(isPolicyOn = null, isLocked = false, isWished = null)

private val LOCKED: Desire = Desire(isPolicyOn = null, isLocked = true, isWished = null)

private val OFF: Desire = Desire(isPolicyOn = false, isLocked = false, isWished = null)

class AutostartSessionTest : FunSpec({
    test("a policy that comes while the wish is kept refuses the change and takes the wish back") {
        mapOf(LOCKED to AutostartRefusal.Locked, OFF to AutostartRefusal.Policy).forEach { [policy, refusal] ->
            scoped { scope ->
                val isTakenBack = AtomicBoolean()
                val overlay = AutostartOverlay()
                overlay.desire.value = FREE
                overlay.keeper.set(
                    WishKeeper {
                        overlay.desire.value = policy
                        KeptWish { isTakenBack.compareAndSet(false, true) }
                    },
                )
                val plant = Plant(overlay = overlay)
                val application = plant.started(scope)

                application.control.enable() shouldBe AutostartResult.Refused(refusal)
                isTakenBack.get() shouldBe true
                plant.read(ENTRY).shouldBeNull()
                application.stop().isClean shouldBe true
            }
        }
    }

    test("a change before the first look at the system keeps the state it led to") {
        scoped { scope ->
            val overlay = AutostartOverlay()
            overlay.follow.set { overlay.desire.value = FREE }
            overlay.keeper.set(WishKeeper { KeptWish { true } })
            val portal = FakePortal()
            DbusMock { call -> portal.answer(this, call) }.use { bus ->
                bus.start(scope)
                val environment = { name: String ->
                    bus.environment(name) ?: "com.acme.Plant".takeIf { name == "FLATPAK_ID" }
                }
                val inspection = FakeInspection()
                val platform =
                    LinuxPlatform(environment = environment, inspection = inspection, responseTimeout = 1.seconds)
                val plant = Plant(inspection = inspection, platform = platform, overlay = overlay)
                val application = plant.started(scope) { launcher = """C:\plant.exe""" }

                application.control.enable() shouldBe AutostartResult.Refused(AutostartRefusal.System)
                continually(300.milliseconds) {
                    application.control.state.value shouldBe AutostartState.Broken(AutostartFailure.InvalidLauncher)
                }
                application.stop().isClean shouldBe true
            }
        }
    }
})
