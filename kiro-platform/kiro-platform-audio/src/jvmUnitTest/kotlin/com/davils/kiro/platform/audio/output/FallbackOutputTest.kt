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

package com.davils.kiro.platform.audio.output

import com.davils.kiro.platform.audio.fixture.FakeOutput
import com.davils.kiro.platform.audio.fixture.Waves
import com.davils.kiro.platform.audio.output.internal.FallbackOutput
import com.davils.kiro.platform.audio.output.internal.JavaSoundOutput
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldHaveSize
import io.kotest.matchers.shouldBe
import kotlin.time.TestTimeSource

class FallbackOutputTest : FunSpec({
    test("the first output is used while it works") {
        val first = FakeOutput(TestTimeSource())
        val second = FakeOutput(TestTimeSource())
        val output = FallbackOutput(first = first, second = second)
        output.open(format = Waves.format).close()
        first.lines shouldHaveSize 1
        second.lines shouldHaveSize 0
    }

    test("the second output steps in for a first that gives no line and no device") {
        val first = FakeOutput(TestTimeSource())
        val second = FakeOutput(TestTimeSource())
        first.isMissing = true
        val output = FallbackOutput(first = first, second = second)
        output.open(format = Waves.format).close()
        second.lines shouldHaveSize 1
        output.devices() shouldBe second.devices()
    }

    test("a chosen device that is not here is not replaced by the usual one") {
        val first = FakeOutput(TestTimeSource())
        first.isMissing = true
        val output = FallbackOutput(first = first, second = JavaSoundOutput())
        val chosen = AudioDevice(id = "a device that nobody has", name = "Headset")
        val _ = shouldThrow<IllegalStateException> { output.open(format = Waves.format, device = chosen).close() }
    }
})
