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

package com.davils.kiro.platform.audio.convert

import com.davils.kiro.platform.audio.AudioFormat
import com.davils.kiro.platform.audio.analyze.outline
import com.davils.kiro.platform.audio.fixture.CountingSource
import com.davils.kiro.platform.audio.fixture.Waves
import com.davils.kiro.platform.audio.source.MediaSource
import io.kotest.core.spec.style.FunSpec
import io.kotest.datatest.withContexts
import io.kotest.matchers.comparables.shouldBeGreaterThan
import io.kotest.matchers.comparables.shouldBeLessThan
import io.kotest.matchers.shouldBe
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.yield
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.measureTimedValue

private const val SECONDS: Int = 60
private val pause: Duration = 50.milliseconds

private val works: List<Pair<String, suspend (MediaSource) -> Unit>> = listOf(
    "a conversion" to { source ->
        val conversion = AudioConversion(sampleRate = 48_000)
        val _ = AudioConverter().convert(source = source, target = MemorySink(), conversion = conversion)
    },
    "an outline" to { source -> Waves.open(source).use { decoder -> val _ = decoder.outline(1_000) } },
)

private suspend fun fileOf(): ByteArray {
    val format = AudioFormat(sampleRate = 44_100, channels = 2)
    val samples = Waves.sine(frames = SECONDS * format.sampleRate, format = format)
    return Waves.bytesOf(samples = samples, format = format).toByteArray()
}

private suspend fun turnsDuring(job: Job): Int {
    var turns = 0
    while (job.isActive) {
        yield()
        turns++
    }
    return turns
}

class SharedThreadTest : FunSpec({
    context("on a thread that is shared with a user interface") {
        withContexts(nameFn = { [name, _] -> name }, works) { [_, work] ->
            test("other work goes on") {
                runTest {
                    val source = Waves.sourceOf(fileOf())
                    val [turns, time] = measureTimedValue { turnsDuring(launch { work(source) }) }
                    pause * turns shouldBeGreaterThan time
                }
            }

            test("it can be given up") {
                runTest {
                    val file = fileOf()
                    val source = CountingSource(file)
                    val job = launch { work(source) }
                    while (source.bytesRead == 0L) yield()
                    job.cancel()
                    job.join()
                    job.isCancelled shouldBe true
                    source.bytesRead shouldBeLessThan file.size.toLong()
                }
            }
        }
    }
})
