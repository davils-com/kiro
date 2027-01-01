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

package com.davils.kiro.application.addon.config.text

import com.davils.kiro.application.addon.config.fixture.Server
import com.davils.kiro.application.addon.config.fixture.ServerConfig
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldContain
import io.kotest.matchers.types.shouldBeInstanceOf

class ConfigDefinitionTextsTest : FunSpec({
    context("the text of a value") {
        test("leads back to it") {
            val server = Server(host = "studio", port = 81)
            val text = ServerConfig.textOf(server).shouldNotBeNull()
            text shouldContain "port: 81"
            val reading = ServerConfig.valueOf(text).shouldBeInstanceOf<ConfigTextReading.Read<Server>>()
            reading.value shouldBe server
            "$reading" shouldBe "Read"
        }

        test("is there for the defaults as well") {
            ServerConfig.textOf(Server()).shouldNotBeNull()
        }
    }

    context("a text that is not readable") {
        test("is told apart from one of a newer version") {
            ServerConfig.valueOf("port: many") shouldBe ConfigTextReading.Invalid
            ServerConfig.valueOf("{") shouldBe ConfigTextReading.Invalid
            ServerConfig.valueOf("\$version: 9") shouldBe ConfigTextReading.Newer
        }
    }
})
