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

package com.davils.kiro.application.addon.instance

import com.davils.kore.core.validation.report.ValidationException
import com.davils.kore.core.validation.violation.ViolationCode
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.shouldBe
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Duration.Companion.seconds

private const val SCHEME: String = "myapp"

private fun built(block: InstanceBuilder.() -> Unit): InstanceConfiguration {
    val builder = InstanceBuilder()
    builder.block()
    return builder.build()
}

private fun refused(block: InstanceBuilder.() -> Unit): List<ViolationCode> {
    val refusal = shouldThrow<ValidationException> { built(block) }
    return refusal.report.errors.map { violation -> violation.code }
}

class InstanceBuilderTest : FunSpec({
    test("has the defaults of a single instance") {
        val configuration = built {}
        configuration.mode shouldBe InstanceMode.Single
        configuration.handoff shouldBe Handoff.Show
        configuration.handoffTimeout shouldBe Limits.DEFAULT_HANDOFF_TIMEOUT
        configuration.schemes shouldBe emptySet()
        configuration.arguments.flags shouldBe emptySet()
        configuration.toString() shouldBe "InstanceConfiguration(mode=Single, schemes=0, arguments=" +
            "InstanceArguments(flags=0, options=0), handoff=Show, handoffTimeout=10s)"
    }

    test("takes the schemes, the arguments and the handoff") {
        val configuration = built {
            mode = InstanceMode.Multiple
            handoff = Handoff.Quiet
            handoffTimeout = 3.seconds
            schemes(SCHEME, "my.app+x")
            arguments {
                flag("--minimized")
                option("--profile")
            }
        }
        configuration.mode shouldBe InstanceMode.Multiple
        configuration.handoff shouldBe Handoff.Quiet
        configuration.handoffTimeout shouldBe 3.seconds
        configuration.schemes shouldBe setOf(SCHEME, "my.app+x")
        configuration.arguments.flags shouldBe setOf("--minimized")
        configuration.arguments.options shouldBe setOf("--profile")
    }

    test("refuses schemes, arguments and timeouts that are not valid") {
        refused { schemes("My-App") } shouldContain ViolationCodes.INVALID_SCHEME
        refused { schemes("1app") } shouldContain ViolationCodes.INVALID_SCHEME
        refused { schemes(*Array(Limits.MAX_SCHEMES + 1) { index -> "s$index" }) } shouldContain
            ViolationCodes.TOO_MANY_SCHEMES
        refused { handoffTimeout = 1.minutes } shouldContain ViolationCodes.INVALID_HANDOFF_TIMEOUT
        refused { arguments { flag("-x") } } shouldContain ViolationCodes.INVALID_ARGUMENT
        refused { arguments { flag("--Upper") } } shouldContain ViolationCodes.INVALID_ARGUMENT
        refused { arguments { flag("--" + "a".repeat(Limits.MAX_ARGUMENT_NAME_LENGTH)) } } shouldContain
            ViolationCodes.INVALID_ARGUMENT
        refused {
            arguments {
                flag("--x")
                option("--x")
            }
        } shouldContain ViolationCodes.DUPLICATE_ARGUMENT
        refused { arguments { flag(Limits.AUTOSTART_ARGUMENT) } } shouldContain ViolationCodes.RESERVED_ARGUMENT
        refused { arguments { repeat(Limits.MAX_DECLARED_ARGUMENTS + 1) { index -> flag("--f$index") } } } shouldContain
            ViolationCodes.TOO_MANY_ARGUMENTS
    }

    test("cannot be changed once it was built") {
        val builder = InstanceBuilder()
        val _ = builder.build()
        shouldThrow<IllegalStateException> { builder.mode = InstanceMode.Multiple }
        shouldThrow<IllegalStateException> { builder.handoff = Handoff.Quiet }
        shouldThrow<IllegalStateException> { builder.handoffTimeout = 2.seconds }
        shouldThrow<IllegalStateException> { builder.schemes(SCHEME) }
        val arguments = ArgumentsBuilder()
        val _ = arguments.build()
        shouldThrow<IllegalStateException> { arguments.flag("--x") }
        shouldThrow<IllegalStateException> { arguments.option("--y") }
    }
})
