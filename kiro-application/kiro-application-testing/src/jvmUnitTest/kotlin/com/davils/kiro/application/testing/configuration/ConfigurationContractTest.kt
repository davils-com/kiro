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

package com.davils.kiro.application.testing.configuration

import com.davils.kiro.application.testing.configuration.fixture.changedPlace
import com.davils.kiro.application.testing.configuration.fixture.firstPlace
import com.davils.kiro.application.testing.configuration.fixture.movedPlace
import com.davils.konfig.core.ConfigDefinition
import com.davils.konfig.testing.ContractViolation
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.FunSpec
import io.kotest.engine.spec.tempdir
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldContain
import java.nio.file.Path
import kotlin.io.path.createParentDirectories
import kotlin.io.path.exists
import kotlin.io.path.readText
import kotlin.io.path.writeText

private const val LOCK: String = "versions.lock"
private const val OLD: String = "address: example.com"

private fun Path.sample(version: Int, text: String, name: String = "kept") {
    val file = resolve("place/v$version/samples/$name.yaml")
    val _ = file.createParentDirectories()
    file.writeText(text)
}

private suspend fun Path.refusalOf(vararg definitions: ConfigDefinition<*>): String {
    val contract = ConfigurationContract(definitions = definitions.toList(), directory = this)
    val violation = shouldThrow<ContractViolation> { contract.verify(isFreezing = false) }
    return violation.message.orEmpty()
}

private suspend fun Path.freeze(definition: ConfigDefinition<*>) {
    ConfigurationContract(definitions = listOf(definition), directory = this).verify(isFreezing = true)
}

class ConfigurationContractTest : FunSpec({
    fun directory(): Path = tempdir().toPath()

    context("a version that is new") {
        test("is refused until it is frozen, and holds from then on") {
            val directory = directory()
            directory.sample(version = 1, text = OLD)
            directory.refusalOf(firstPlace) shouldContain "place"
            directory.resolve(LOCK).exists() shouldBe false
            directory.freeze(firstPlace)
            directory.resolve(LOCK).readText() shouldContain "place"
            directory.resolve("place/v1/place.schema.json").exists() shouldBe true
            ConfigurationContract(definitions = listOf(firstPlace), directory = directory).verify(isFreezing = false)
        }

        test("needs a sample of itself") {
            val directory = directory()
            val refusal = shouldThrow<ContractViolation> { directory.freeze(firstPlace) }
            refusal.message.orEmpty() shouldContain "There is no sample in"
        }
    }

    context("a version that is frozen") {
        test("never changes, not even while it is to be frozen") {
            val directory = directory()
            directory.sample(version = 1, text = OLD)
            directory.freeze(firstPlace)
            val frozen = directory.resolve(LOCK).readText()
            val _ = shouldThrow<ContractViolation> { directory.freeze(changedPlace) }
            directory.resolve(LOCK).readText() shouldBe frozen
        }

        test("is followed by one with a migration and a sample of each") {
            val directory = directory()
            directory.sample(version = 1, text = OLD)
            directory.freeze(firstPlace)
            directory.refusalOf(movedPlace) shouldContain "v2"
            directory.sample(version = 2, text = "\$version: 2\nhost: example.com\nport: 80")
            directory.freeze(movedPlace)
        }
    }

    context("a sample") {
        test("that no version reads is named") {
            val directory = directory()
            directory.sample(version = 1, text = OLD)
            directory.freeze(firstPlace)
            directory.sample(version = 1, text = "address: [1, 2]", name = "broken")
            directory.refusalOf(firstPlace) shouldContain "v1-broken"
        }
    }

    test("a contract without a definition checks nothing and says so") {
        val empty = ConfigurationContract(definitions = emptyList(), directory = directory())
        val _ = shouldThrow<IllegalStateException> { empty.verify(isFreezing = false) }
        "$empty" shouldContain "definitions=0"
    }
})
