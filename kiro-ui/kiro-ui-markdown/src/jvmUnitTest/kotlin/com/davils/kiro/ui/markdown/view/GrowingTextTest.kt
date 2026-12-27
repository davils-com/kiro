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

package com.davils.kiro.ui.markdown.view

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.markdown.document.MarkdownDocument
import com.davils.kiro.ui.markdown.extension.markdownExtension
import com.davils.kiro.ui.markdown.fixture.Themed
import com.davils.kiro.ui.markdown.parser.MarkdownParser
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldStartWith
import java.util.concurrent.Semaphore
import java.util.concurrent.atomic.AtomicReference

private const val LONG: Int = 60_000
private const val ALL: Int = 100
private const val PATIENCE: Long = 20_000

class GrowingTextTest : FunSpec({
    test("a long text that grows while it is read is shown once the first reading ends") {
        val permits = Semaphore(0)
        val asked = Semaphore(0)
        val ui = AtomicReference<Thread?>()
        val waiting = markdownExtension("waiting") {
            transform { document: MarkdownDocument ->
                if (Thread.currentThread() !== ui.get()) {
                    asked.release()
                    permits.acquire()
                }
                document
            }
        }
        val parser = MarkdownParser(listOf(waiting))
        val start = "a ".repeat(LONG / 2)
        var text by mutableStateOf(start)
        val state = AtomicReference<MarkdownState?>()
        runComposeUiTest {
            setContent {
                ui.set(Thread.currentThread())
                val shown = rememberMarkdownState(text = text, parser = parser)
                state.set(shown)
                Themed { Box(Modifier.size(100.dp)) { LazyMarkdown(shown) } }
            }
            waitForIdle()
            asked.acquire()
            text += "more"
            waitForIdle()
            permits.release()
            try {
                waitUntil(timeoutMillis = PATIENCE) { state.get()?.document != MarkdownDocument.Empty }
                state.get()?.text.orEmpty() shouldStartWith start
                text += " words"
                waitUntil(timeoutMillis = PATIENCE) { state.get()?.text == text }
            } finally {
                permits.release(ALL)
            }
        }
        state.get()?.text shouldBe text
    }
})
