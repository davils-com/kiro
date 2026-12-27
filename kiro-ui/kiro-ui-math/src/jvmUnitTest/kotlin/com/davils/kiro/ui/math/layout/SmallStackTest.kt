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

package com.davils.kiro.ui.math.layout

import com.davils.kiro.ui.math.Limits
import com.davils.kiro.ui.math.fixture.boxOf
import com.davils.kiro.ui.math.fixture.spoken
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.nulls.shouldBeNull

private const val STACK: Long = 512L * 1_024L

private fun failureOnSmallStack(work: () -> Unit): Throwable? {
    var failure: Throwable? = null
    val thread = Thread(null, work, "small stack", STACK)
    thread.setUncaughtExceptionHandler { _, thrown -> failure = thrown }
    thread.start()
    thread.join()
    return failure
}

private fun filled(part: String): String = part.repeat(Limits.TEXT / part.length)

private val samples: List<String> = listOf(
    filled("""\textstyle"""),
    filled("""\textstyle a\displaystyle b"""),
    filled("""\scriptstyle{\scriptscriptstyle a}"""),
    filled("""\textstyle\frac{\displaystyle a}{\textstyle b}"""),
    filled("a'''_b"),
    "{".repeat(Limits.DEPTH) + """\textstyle a""".repeat(Limits.DEPTH) + "}".repeat(Limits.DEPTH),
)

class SmallStackTest : FunSpec({
    samples.forEach { sample ->
        test("a long formula of ${sample.take(Limits.DEPTH)} is read, laid out and said on a small stack") {
            failureOnSmallStack {
                val _ = boxOf(sample)
                val _ = spoken(sample)
            }.shouldBeNull()
        }
    }
})
