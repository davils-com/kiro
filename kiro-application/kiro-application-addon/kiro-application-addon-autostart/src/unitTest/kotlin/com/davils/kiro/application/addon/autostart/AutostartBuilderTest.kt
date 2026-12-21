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

package com.davils.kiro.application.addon.autostart

import com.davils.kiro.application.addon.autostart.fixture.Plant
import com.davils.kiro.application.addon.autostart.fixture.scoped
import com.davils.kore.core.validation.report.ValidationException
import com.davils.kore.core.validation.violation.ViolationCode
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldNotContain

private fun codesOf(block: AutostartBuilder.() -> Unit): List<ViolationCode> {
    val builder = AutostartBuilder()
    builder.block()
    val failure = shouldThrow<ValidationException> { builder.build() }
    return failure.report.violations.map { violation -> violation.code }
}

class AutostartBuilderTest : FunSpec({
    test("every value has a default and the configuration shows no path") {
        val builder = AutostartBuilder()
        builder.launcher = "/opt/plant"
        val configuration = builder.build()
        configuration.isEnabledByDefault shouldBe false
        configuration.appId shouldBe null
        "$configuration" shouldNotContain "/opt"
        shouldThrow<IllegalStateException> { builder.launcher = "/other" }
        shouldThrow<IllegalStateException> { builder.appId = "x" }
        shouldThrow<IllegalStateException> { builder.name = "x" }
        shouldThrow<IllegalStateException> { builder.reason = "x" }
        shouldThrow<IllegalStateException> { builder.isEnabledByDefault = true }
    }

    test("a hostile launcher, id, name or reason is refused with its code") {
        codesOf { launcher = "relative" } shouldContain ViolationCodes.INVALID_LAUNCHER
        codesOf { launcher = "/opt/plant\n" } shouldContain ViolationCodes.INVALID_LAUNCHER
        codesOf { appId = "../evil" } shouldContain ViolationCodes.INVALID_APP_ID
        codesOf { appId = "a".repeat(Limits.MAX_APP_ID + 1) } shouldContain ViolationCodes.INVALID_APP_ID
        codesOf { name = " " } shouldContain ViolationCodes.INVALID_NAME
        codesOf { name = "Plant\nExec=/tmp/evil" } shouldContain ViolationCodes.INVALID_NAME
        codesOf { reason = "x".repeat(Limits.MAX_REASON + 1) } shouldContain ViolationCodes.INVALID_REASON
    }

    test("a refused description refuses the start") {
        scoped { scope -> shouldThrow<ValidationException> { Plant().application(scope) { appId = "a/b" } } }
    }

    test("results, refusals and states show their codes") {
        "${AutostartResult.Done}" shouldBe "Done"
        "${AutostartResult.Refused(AutostartRefusal.Locked)}" shouldBe "Refused(Locked)"
        AutostartResult.Refused(AutostartRefusal.Locked).hashCode() shouldBe AutostartRefusal.Locked.hashCode()
        val states = listOf(
            AutostartState.Enabled,
            AutostartState.Disabled,
            AutostartState.DisabledByUser,
            AutostartState.AwaitingApproval,
            AutostartState.Managed,
            AutostartState.Unsupported(UnsupportedReason.Platform),
            AutostartState.Broken(AutostartFailure.Portal),
        )
        val shown = listOf(
            "Enabled",
            "Disabled",
            "DisabledByUser",
            "AwaitingApproval",
            "Managed",
            "Unsupported(Platform)",
            "Broken(Portal)",
        )
        states.map(AutostartState::toString) shouldBe shown
        val unsupported = AutostartState.Unsupported(UnsupportedReason.Platform)
        unsupported.hashCode() shouldBe UnsupportedReason.Platform.hashCode()
        AutostartState.Broken(AutostartFailure.Portal).hashCode() shouldBe AutostartFailure.Portal.hashCode()
        val refused = AutostartEvent.Refused(AutostartRefusal.Policy)
        refused.hashCode() shouldBe AutostartEvent.Refused(AutostartRefusal.Policy).hashCode()
        "${AutostartEvent.Refused(AutostartRefusal.Policy)}" shouldBe "Refused(Policy)"
        (AutostartEvent.Repaired() == AutostartEvent.Tampered()) shouldBe false
    }
})
