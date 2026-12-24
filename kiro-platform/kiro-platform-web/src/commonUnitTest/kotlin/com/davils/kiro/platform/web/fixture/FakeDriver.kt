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

package com.davils.kiro.platform.web.fixture

import com.davils.kiro.platform.web.drive.internal.WebDriver
import com.davils.kiro.platform.web.page.WebFailure
import com.davils.kore.core.outcome.Outcome

internal class FakeDriver(private val answer: suspend (String) -> Outcome<String, WebFailure>) : WebDriver {
    val calls: MutableList<String> = mutableListOf()
    val sent: MutableList<String> = mutableListOf()

    override val surface: Any = "surface"

    override fun load(address: String) {
        calls += "load $address"
    }

    override fun reload() {
        calls += "reload"
    }

    override fun stop() {
        calls += "stop"
    }

    override fun move(steps: Int) {
        calls += "move $steps"
    }

    override fun zoom(factor: Float) {
        calls += "zoom $factor"
    }

    override fun print() {
        calls += "print"
    }

    override fun send(text: String, origin: String) {
        sent += "$origin|$text"
    }

    override suspend fun evaluate(script: String): Outcome<String, WebFailure> = answer(script)

    override suspend fun find(text: String, isBackward: Boolean): Boolean = text == "found" && !isBackward

    override suspend fun close() {
        calls += "close"
    }
}
