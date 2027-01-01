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

package com.davils.kiro.application.addon.config

import com.davils.kiro.application.addon.config.fixture.Part
import com.davils.kiro.application.addon.config.fixture.ServerConfig
import com.davils.kiro.application.addon.config.fixture.UnsafeConfig
import com.davils.konfig.store.StoreLimits
import com.davils.kore.core.validation.report.ValidationException
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

private fun configured(describe: ConfigBuilder.() -> Unit): ConfigConfiguration {
    val builder = ConfigBuilder()
    builder.describe()
    return builder.build()
}

private fun codesOf(describe: ConfigBuilder.() -> Unit): Map<String, String> {
    val refusal = shouldThrow<ValidationException> { configured(describe) }
    return refusal.report.violations.associate { found -> "${found.path}" to found.code.value }
}

class ConfigBuilderTest : FunSpec({
    test("a description shows ids, parts and profiles") {
        val described = configured {
            profiles("production")
            configuration(ServerConfig) { isFollowed = false }
            connect(Part)
        }
        "$described" shouldBe "ConfigConfiguration(configurations=[server], parts=[part], profiles=[production])"
        "${described.declarations.single()}" shouldBe
            "ConfigDeclaration(server, isProfiled=true, isFollowed=false, onInvalid=Refuse, onNewer=Fail)"
        "${described.profiles}" shouldBe "ProfilesConfiguration(names=[production], active=[])"
    }

    test("a configuration and a part are declared once") {
        codesOf {
            configuration(ServerConfig)
            configuration(ServerConfig)
            connect(Part)
            connect(Part)
        } shouldBe mapOf(
            "declarations" to ViolationCodes.DUPLICATE.value,
            "connectors" to ViolationCodes.DUPLICATE.value,
        )
    }

    test("a configuration with secrets refuses them in plain text, and a prefix is upper snake case") {
        codesOf { configuration(UnsafeConfig) { environmentPrefix = "server" } } shouldBe mapOf(
            "declarations[0].environmentPrefix" to ViolationCodes.INVALID_PREFIX.value,
            "declarations[0].definition" to ViolationCodes.PLAINTEXT_SECRETS.value,
        )
    }

    test("profiles are distinct kebab names, and an active one is declared") {
        codesOf { profiles("Production") } shouldBe mapOf("profiles.names" to ViolationCodes.INVALID_PROFILE.value)
        codesOf { profiles("production") { active("staging") } } shouldBe
            mapOf("profiles.active" to ViolationCodes.UNKNOWN_PROFILE.value)
    }

    test("no more profiles are active at once than konfig lays over each other") {
        val names = List(StoreLimits.MAX_PROFILES + 1) { index -> "profile-$index" }
        val builder = ProfilesBuilder(names)
        names.forEach { name -> builder.active(name) }
        val refusal = shouldThrow<ValidationException> { builder.build() }
        refusal.report.violations.map { found -> found.code } shouldBe listOf(ViolationCodes.TOO_MANY)
    }
})
