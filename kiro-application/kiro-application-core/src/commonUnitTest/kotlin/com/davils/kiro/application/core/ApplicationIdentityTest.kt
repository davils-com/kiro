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

package com.davils.kiro.application.core

import com.davils.kore.core.identity.UuidV7
import com.davils.kore.core.validation.violation.ViolationCode
import com.davils.kore.core.version.SemanticVersion
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContainExactlyInAnyOrder
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe
import io.kotest.property.Arb
import io.kotest.property.arbitrary.string
import io.kotest.property.checkAll

private const val NAME: String = "payment-desk"
private const val VERSION: String = "1.4.0"
private const val FIRST: String = "019ad1e0-0000-7000-8000-000000000001"
private const val SECOND: String = "019ad1e0-0000-7000-8000-000000000002"
private const val NAME_PATH: String = "name"
private const val VERSION_PATH: String = "version"

private fun builderOf(name: String, version: String, instance: String = FIRST): ApplicationIdentityBuilder {
    val builder = ApplicationIdentityBuilder(UuidV7.parse(instance))
    builder.name = name
    builder.version = version
    return builder
}

private fun identity(name: String = NAME, version: String = VERSION, instance: String = FIRST): ApplicationIdentity =
    builderOf(name = name, version = version, instance = instance).build()

private fun refusalsOf(name: String, version: String): List<Pair<String, ViolationCode>> {
    val report = builderOf(name = name, version = version).validate()
    return report.errors.map { violation -> violation.path.toString() to violation.code }
}

private fun nameRefusalOf(name: String): List<Pair<String, ViolationCode>> = refusalsOf(name = name, version = VERSION)

class ApplicationIdentityTest : FunSpec({
    context("a valid identity") {
        test("keeps its name, its version and the drawn instance") {
            val described = identity(version = "2.0.0-rc.1")
            described.name shouldBe NAME
            described.version shouldBe SemanticVersion.parse("2.0.0-rc.1")
            described.instance shouldBe UuidV7.parse(FIRST)
        }

        test("accepts a name of the longest length") {
            val longest = "a".repeat(Limits.MAX_APPLICATION_NAME_LENGTH)
            identity(name = longest).name shouldBe longest
        }
    }

    context("the name") {
        test("refuses a missing name") {
            nameRefusalOf("") shouldContainExactlyInAnyOrder listOf(NAME_PATH to ViolationCodes.INVALID_NAME)
        }

        test("refuses a name one past the longest length") {
            val long = "a".repeat(Limits.MAX_APPLICATION_NAME_LENGTH + 1)
            nameRefusalOf(long) shouldContainExactlyInAnyOrder listOf(NAME_PATH to ViolationCodes.INVALID_NAME)
        }

        test("refuses upper case, a leading digit, a trailing dash and doubled dashes") {
            listOf("Atlas", "1atlas", "atlas-", "pay--ment", "pay ment", "atlas.eu").forEach { name ->
                nameRefusalOf(name) shouldContainExactlyInAnyOrder listOf(NAME_PATH to ViolationCodes.INVALID_NAME)
            }
        }

        test("never accepts a name with a character outside the label alphabet") {
            checkAll(Arb.string(minSize = 1, maxSize = 80)) { candidate ->
                val isLabel = Regex("[a-z]([a-z0-9]*(-[a-z0-9]+)*)?").matches(candidate) &&
                    candidate.length <= Limits.MAX_APPLICATION_NAME_LENGTH
                builderOf(name = candidate, version = VERSION).validate().isValid shouldBe isLabel
            }
        }
    }

    context("the version") {
        test("refuses a missing and a malformed version") {
            listOf("", "1.4", "v1.4.0", "1.4.0-").forEach { version ->
                refusalsOf(name = NAME, version = version) shouldContainExactlyInAnyOrder
                    listOf(VERSION_PATH to ViolationCodes.INVALID_VERSION)
            }
        }

        test("refuses a version one past the longest length") {
            val long = "1.0.0-" + "a".repeat(Limits.MAX_VERSION_LENGTH - "1.0.0-".length + 1)
            refusalsOf(name = NAME, version = long) shouldContainExactlyInAnyOrder
                listOf(VERSION_PATH to ViolationCodes.INVALID_VERSION)
        }

        test("reports a bad name and a bad version at once") {
            refusalsOf(name = "Bad", version = "bad") shouldContainExactlyInAnyOrder listOf(
                NAME_PATH to ViolationCodes.INVALID_NAME,
                VERSION_PATH to ViolationCodes.INVALID_VERSION,
            )
        }
    }

    context("the builder") {
        test("is sealed once it was evaluated") {
            val builder = builderOf(name = NAME, version = VERSION)
            val _ = builder.build()
            shouldThrow<IllegalStateException> { builder.name = "other" }
            shouldThrow<IllegalStateException> { builder.version = "2.0.0" }
        }
    }

    context("equality") {
        test("compares the name, the version and the instance") {
            identity() shouldBe identity()
            identity().hashCode() shouldBe identity().hashCode()
            identity() shouldNotBe identity(instance = SECOND)
            identity() shouldNotBe identity(name = "atlas")
            identity() shouldNotBe identity(version = "1.4.1")
            identity().equals(NAME) shouldBe false
        }

        test("shows the name and the instance") {
            identity().toString() shouldBe "$NAME@$FIRST"
        }
    }
})
