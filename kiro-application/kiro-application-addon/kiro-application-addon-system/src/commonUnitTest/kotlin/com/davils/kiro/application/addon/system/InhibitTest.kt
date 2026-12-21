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
import com.davils.kiro.application.addon.system.fixture.FakePlatform
import com.davils.kiro.application.addon.system.fixture.Plant
import com.davils.kiro.application.addon.system.fixture.eventually
import com.davils.kiro.application.addon.system.fixture.scoped
import com.davils.kiro.application.addon.system.fixture.system
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldContain
import io.kotest.matchers.types.shouldBeInstanceOf
import kotlin.time.Duration
import kotlin.time.Duration.Companion.hours
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.minutes

private val HOLDER: AddonId = AddonId("com.acme.backup")

private val REASON: InhibitReason = InhibitReason("backup.upload")

private suspend fun SystemSession.held(kind: Inhibition, timeout: Duration = 10.minutes): InhibitResult =
    inhibit(holder = HOLDER, kind = kind, reason = REASON, timeout = timeout)

class InhibitTest : FunSpec({
    test("refuses every kind unless the application allows it and audits the refusal with codes only") {
        scoped { scope ->
            val plant = Plant()
            val application = plant.started(scope)
            Inhibition.entries.forEach { kind ->
                application.system.held(kind) shouldBe InhibitResult.Refused(InhibitRefusal.Policy)
            }
            val refused = plant.awaitAudit { audit -> audit is SystemAudit.InhibitionRefused }
            refused.shouldBeInstanceOf<SystemAudit.InhibitionRefused>().refusal shouldBe InhibitRefusal.Policy
            "$refused" shouldBe "InhibitionRefused(com.acme.backup, Sleep, InhibitReason(backup.upload), Policy)"
            plant.logging.fieldsOf("An inhibitor was refused").first()["reason"] shouldBe "backup.upload"
            plant.platform.held.size shouldBe 0
            application.stop()
        }
    }

    test("grants an allowed kind, holds it in the system and releases it when closed") {
        scoped { scope ->
            val plant = Plant()
            val application = plant.started(scope) { allow(Inhibition.Sleep) }
            val granted = application.system.held(Inhibition.Sleep).shouldBeInstanceOf<InhibitResult.Granted>()
            val handle = granted.handle
            handle.kind shouldBe Inhibition.Sleep
            handle.reason shouldBe REASON
            handle.isHeld shouldBe true
            "$granted" shouldBe "Granted(Sleep)"
            "$handle" shouldContain "isHeld=true"
            val hold = plant.platform.held.single()
            hold.reason shouldBe REASON
            plant.awaitAudit { audit -> audit is SystemAudit.InhibitionGranted }
            handle.close()
            handle.close()
            handle.isHeld shouldBe false
            hold.isClosed shouldBe true
            val ended = plant.awaitAudit { audit -> audit is SystemAudit.InhibitionEnded }
            ended.shouldBeInstanceOf<SystemAudit.InhibitionEnded>().ending shouldBe InhibitionEnding.Released
            plant.audits.count { audit -> audit is SystemAudit.InhibitionEnded } shouldBe 1
            application.stop()
        }
    }

    test("ends an inhibitor when its timeout passes") {
        scoped { scope ->
            val plant = Plant()
            val application = plant.started(scope) { allow(Inhibition.Display) }
            val granted = application.system.held(Inhibition.Display, timeout = 200.milliseconds)
            val handle = granted.shouldBeInstanceOf<InhibitResult.Granted>().handle
            eventually { !handle.isHeld }
            val ended = plant.awaitAudit { audit -> audit is SystemAudit.InhibitionEnded }
            ended.shouldBeInstanceOf<SystemAudit.InhibitionEnded>().ending shouldBe InhibitionEnding.Expired
            val hold = plant.platform.held.single()
            hold.isClosed shouldBe true
            application.stop()
        }
    }

    test("ends every inhibitor when the addon stops") {
        scoped { scope ->
            val plant = Plant()
            val application = plant.started(scope) { allow(Inhibition.Sleep, Inhibition.Idle) }
            val first = application.system.held(Inhibition.Sleep).shouldBeInstanceOf<InhibitResult.Granted>()
            val second = application.system.held(Inhibition.Idle).shouldBeInstanceOf<InhibitResult.Granted>()
            val session = application.system
            application.stop()
            first.handle.isHeld shouldBe false
            second.handle.isHeld shouldBe false
            plant.platform.held.all { hold -> hold.isClosed } shouldBe true
            val endings = plant.logging.fieldsOf("An inhibitor ended").map { fields -> fields["ending"] }
            endings shouldContain InhibitionEnding.Stopped.name
            session.held(Inhibition.Sleep) shouldBe InhibitResult.Refused(InhibitRefusal.System)
        }
    }

    test("refuses a timeout that is not positive or longer than the policy allows") {
        scoped { scope ->
            val plant = Plant()
            val application = plant.started(scope) {
                allow(Inhibition.Sleep)
                maxInhibition = 1.hours
            }
            val limit = InhibitResult.Refused(InhibitRefusal.Limit)
            application.system.held(Inhibition.Sleep, timeout = Duration.ZERO) shouldBe limit
            application.system.held(Inhibition.Sleep, timeout = 2.hours) shouldBe limit
            application.system.held(Inhibition.Sleep, timeout = Duration.INFINITE) shouldBe limit
            application.stop()
        }
    }

    test("refuses a kind the platform cannot hold and one the system refuses") {
        scoped { scope ->
            val platform = FakePlatform(capabilities = setOf(SystemCapability.InhibitSleep))
            val plant = Plant(platform)
            val application = plant.started(scope) { allow(Inhibition.Sleep, Inhibition.Shutdown) }
            application.system.held(Inhibition.Shutdown) shouldBe InhibitResult.Refused(InhibitRefusal.Unsupported)
            platform.isRefusing = true
            application.system.held(Inhibition.Sleep) shouldBe InhibitResult.Refused(InhibitRefusal.System)
            application.stop()
        }
    }

    test("refuses more inhibitors than the limit allows") {
        scoped { scope ->
            val plant = Plant()
            val application = plant.started(scope) { allow(Inhibition.Idle) }
            repeat(Limits.MAX_INHIBITIONS) {
                application.system.held(Inhibition.Idle).shouldBeInstanceOf<InhibitResult.Granted>()
            }
            application.system.held(Inhibition.Idle) shouldBe InhibitResult.Refused(InhibitRefusal.Limit)
            application.stop()
        }
    }
})
