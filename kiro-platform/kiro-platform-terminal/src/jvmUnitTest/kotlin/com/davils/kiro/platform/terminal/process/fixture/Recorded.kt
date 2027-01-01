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

package com.davils.kiro.platform.terminal.process.fixture

import com.davils.kiro.platform.terminal.process.ProcessOutput
import io.kotest.assertions.nondeterministic.eventually
import io.kotest.matchers.string.shouldContain
import kotlin.time.Duration.Companion.seconds

private val LONGEST = 10.seconds

internal class Recorded : ProcessOutput {
    private val text = StringBuilder()

    val said: String get() = synchronized(text) { text.toString() }

    override fun receive(bytes: ByteArray, count: Int) {
        synchronized(text) { text.append(bytes.decodeToString(endIndex = count)) }
    }

    suspend fun shouldSay(words: String) {
        eventually(LONGEST) { said shouldContain words }
    }
}
