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

package com.davils.kiro.platform.web.drive.internal.linux

import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.runBlocking
import java.io.InputStream

private const val LONG: Int = 100_000
private const val KEPT: Int = 2_048

class HelperWordsTest : FunSpec({
    test("the last words are kept, and all the others are read so that nobody waits for a place to write") {
        val last = "b".repeat(KEPT)
        val said = "a".repeat(LONG) + last
        said.byteInputStream().use { stream ->
            HelperWords(stream).said() shouldBe last

            stream.available() shouldBe 0
        }
    }

    test("words that break off count as far as they came") {
        val broken = object : InputStream() {
            private val words = "none".iterator()

            override fun read(): Int = words.next().code
        }

        broken.use { stream -> HelperWords(stream).said() shouldBe "" }
    }

    test("nobody waits for words without an end") {
        val end = CompletableDeferred<Unit>()
        val endless = object : InputStream() {
            override fun read(): Int = runBlocking {
                end.await()
                -1
            }
        }

        endless.use { stream -> HelperWords(stream = stream, patience = 1).said() shouldBe "" }

        end.complete(Unit) shouldBe true
    }
})
