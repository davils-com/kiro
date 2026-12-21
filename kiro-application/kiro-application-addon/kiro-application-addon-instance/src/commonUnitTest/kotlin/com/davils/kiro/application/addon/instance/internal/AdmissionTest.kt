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

package com.davils.kiro.application.addon.instance.internal

import com.davils.kiro.application.addon.instance.ForwardRejection
import com.davils.kiro.application.addon.instance.InstanceArguments
import com.davils.kiro.application.addon.instance.InstanceBuilder
import com.davils.kiro.application.addon.instance.Limits
import com.davils.kiro.application.addon.instance.fixture.LINK
import com.davils.kiro.application.addon.instance.fixture.MINIMIZED
import com.davils.kiro.application.addon.instance.fixture.PROFILE
import com.davils.kiro.application.addon.instance.fixture.SCHEME
import com.davils.kiro.application.addon.instance.fixture.absolute
import com.davils.kiro.application.addon.instance.fixture.forwardOf
import com.davils.kiro.application.addon.instance.fixture.rejectionOf
import com.davils.kiro.application.addon.instance.fixture.valueOf
import com.davils.kiro.application.core.activation.ActivationSource
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe

private const val FILE: String = "a.txt"

private const val IGNORED: Int = 3

private val GRAMMAR: Grammar = Grammar(declared())

private fun declared(): InstanceArguments {
    val builder = InstanceBuilder()
    builder.arguments {
        flag(MINIMIZED)
        option(PROFILE)
    }
    return builder.build().arguments
}

private val ADMISSION: Admission = Admission(GRAMMAR, setOf(SCHEME), Bounds())

class AdmissionTest : FunSpec({
    test("takes links of allowed schemes without a user") {
        ADMISSION.rejectionOf(LINK) shouldBe null
        ADMISSION.rejectionOf("MYAPP:servers") shouldBe null
        ADMISSION.rejectionOf("myapp://host?q=a@b") shouldBe null
        ADMISSION.rejectionOf("myapp://me@host/x") shouldBe ForwardRejection.InvalidLink
        ADMISSION.rejectionOf("myapp://host/a b") shouldBe ForwardRejection.InvalidLink
        ADMISSION.rejectionOf("myapp://host/\\x") shouldBe ForwardRejection.InvalidLink
        ADMISSION.rejectionOf("myapp://host/ü") shouldBe ForwardRejection.InvalidLink
        ADMISSION.rejectionOf("myapp:" + "x".repeat(Limits.MAX_TEXT_LENGTH)) shouldBe ForwardRejection.InvalidLink
        ADMISSION.rejectionOf("1app://x") shouldBe ForwardRejection.InvalidLink
        ADMISSION.rejectionOf("noscheme") shouldBe ForwardRejection.InvalidLink
        ADMISSION.rejectionOf("other://x") shouldBe ForwardRejection.DisallowedScheme
    }

    test("takes only declared arguments") {
        GRAMMAR.isDeclared(listOf(MINIMIZED, PROFILE, "work", "$PROFILE=home")) shouldBe true
        GRAMMAR.isDeclared(listOf("$MINIMIZED=1")) shouldBe false
        GRAMMAR.isDeclared(listOf(PROFILE)) shouldBe false
        GRAMMAR.isDeclared(listOf("work")) shouldBe false
    }

    test("splits a start into arguments, files, links and what it does not know") {
        val file = absolute(FILE)
        val split = GRAMMAR.split(listOf(MINIMIZED, PROFILE, "work", file, LINK, "x", "--y", Limits.AUTOSTART_ARGUMENT))
        split.arguments shouldBe listOf(MINIMIZED, PROFILE, "work")
        split.files shouldBe listOf(file)
        split.links shouldBe listOf(LINK)
        split.unknown shouldBe listOf("x", "--y")
        split.isAutostart shouldBe true
        split.toString() shouldBe "Split(arguments=3, files=1, links=1, unknown=2, autostart=true)"
    }

    test("refuses files that are relative or climb") {
        val forwarded = ADMISSION.forwarded(forwardOf(files = listOf(absolute(FILE))))
        valueOf(forwarded).shouldNotBeNull().source shouldBe ActivationSource.Forwarded
        rejectionOf(ADMISSION.forwarded(forwardOf(files = listOf("a.txt")))) shouldBe ForwardRejection.InvalidFile
        rejectionOf(ADMISSION.forwarded(forwardOf(files = listOf(absolute("../a"))))) shouldBe
            ForwardRejection.InvalidFile
        rejectionOf(ADMISSION.forwarded(forwardOf(files = listOf(absolute("./a"))))) shouldBe
            ForwardRejection.InvalidFile
    }

    test("refuses what the activation cannot carry") {
        rejectionOf(ADMISSION.forwarded(forwardOf(token = "a\u0001b"))) shouldBe ForwardRejection.TooLarge
        val bounded = Admission(GRAMMAR, setOf(SCHEME), Bounds(arguments = 0, files = 0, links = 0))
        rejectionOf(bounded.forwarded(forwardOf(arguments = listOf(MINIMIZED)))) shouldBe ForwardRejection.TooLarge
        rejectionOf(bounded.forwarded(forwardOf(files = listOf(absolute("a"))))) shouldBe ForwardRejection.TooLarge
        rejectionOf(bounded.forwarded(forwardOf(links = listOf(LINK)))) shouldBe ForwardRejection.TooLarge
    }

    test("keeps what it takes of its own start and counts the rest") {
        val launch = ADMISSION.launched(listOf(MINIMIZED, "x", "other://y", absolute("../z"), LINK))
        launch.ignored shouldBe IGNORED
        launch.activation.shouldNotBeNull().source shouldBe ActivationSource.Launch
        launch.toString() shouldBe "Launch(Activation(Launch, arguments=1, files=0, links=1), ignored=$IGNORED)"
    }
})
