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

package com.davils.kiro.application.core.activation

import com.davils.katalog.files.FilePath
import com.davils.katalog.files.PathStyle
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe
import io.kotest.matchers.string.shouldNotContain

private const val SECRET: String = "--token=hunter2"
private const val LINK: String = "studio://servers/3"
private const val BELL: String = "studio://\u0007"
private const val FILE: String = "/tmp/a"
private const val TOKEN: String = "t"

private fun pathOf(text: String): FilePath = FilePath.parseOrNull(text, PathStyle.Posix).shouldNotBeNull()

private fun launchWith(token: String): Activation =
    Activation(source = ActivationSource.Launch, arguments = listOf(SECRET), links = listOf(LINK), token = token)

class ActivationTest : FunSpec({
    context("an activation") {
        test("keeps copies of what came") {
            val arguments = mutableListOf(SECRET)
            val activation = Activation(
                source = ActivationSource.Forwarded,
                arguments = arguments,
                files = listOf(pathOf(FILE)),
                links = listOf(LINK),
            )
            arguments.clear()

            activation.arguments shouldBe listOf(SECRET)
            activation.files shouldBe listOf(pathOf(FILE))
            activation.links shouldBe listOf(LINK)
            activation.token shouldBe null
        }

        test("compares by its values and shows only their counts") {
            val activation = launchWith(TOKEN)

            activation shouldBe launchWith(TOKEN)
            activation.hashCode() shouldBe launchWith(TOKEN).hashCode()
            activation shouldNotBe Activation(ActivationSource.System, listOf(SECRET), links = listOf(LINK))
            activation.equals(SECRET) shouldBe false
            activation.toString() shouldBe "Activation(Launch, arguments=1, files=0, links=1)"
            activation.toString() shouldNotContain "hunter2"
        }

        test("refuses more or longer arguments than allowed") {
            val many = List(Limits.MAX_ARGUMENTS + 1) { "a" }
            val long = listOf("a".repeat(Limits.MAX_ARGUMENT_LENGTH + 1))

            shouldThrow<IllegalArgumentException> { Activation(ActivationSource.Forwarded, many) }
            shouldThrow<IllegalArgumentException> { Activation(ActivationSource.Forwarded, long) }
            Activation(ActivationSource.Forwarded, List(Limits.MAX_ARGUMENTS) { "a" }).arguments.size shouldBe
                Limits.MAX_ARGUMENTS
        }

        test("refuses relative files and too many of them") {
            val relative = FilePath.parseOrNull("a/b", PathStyle.Posix).shouldNotBeNull()
            val many = List(Limits.MAX_FILES + 1) { pathOf(FILE) }

            shouldThrow<IllegalArgumentException> { Activation(ActivationSource.Forwarded, files = listOf(relative)) }
            shouldThrow<IllegalArgumentException> { Activation(ActivationSource.Forwarded, files = many) }
        }

        test("refuses empty, long, controlled and too many links") {
            val many = List(Limits.MAX_LINKS + 1) { LINK }
            val long = "a".repeat(Limits.MAX_LINK_LENGTH + 1)

            listOf(listOf(""), listOf(long), listOf(BELL), listOf("studio://\u007F"), many).forEach { links ->
                shouldThrow<IllegalArgumentException> { Activation(ActivationSource.Forwarded, links = links) }
            }
        }

        test("refuses empty, long and controlled tokens") {
            val long = "a".repeat(Limits.MAX_TOKEN_LENGTH + 1)

            listOf("", long, "a\nb").forEach { token ->
                shouldThrow<IllegalArgumentException> { Activation(ActivationSource.Autostart, token = token) }
            }
        }
    }
})
