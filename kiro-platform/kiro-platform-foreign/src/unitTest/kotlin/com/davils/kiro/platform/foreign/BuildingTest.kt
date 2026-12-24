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

@file:OptIn(DavilsInternal::class)

package com.davils.kiro.platform.foreign

import com.davils.kore.core.annotation.DavilsInternal
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import kotlin.coroutines.cancellation.CancellationException

class BuildingTest : FunSpec({
    test("what was built keeps what it stands on") {
        built { "house" } shouldBe Pair(first = Result.success("house"), second = 0)
    }

    test("what fails halfway gives back what it stood on, whatever the reason") {
        val reasons = listOf(IllegalStateException("Broken"), CancellationException("Left"), OutOfMemoryError("Full"))
        reasons.forEach { reason ->
            built { throw reason } shouldBe Pair(first = Result.failure(reason), second = 1)
        }
    }
}) {
    private companion object {
        fun built(block: () -> String): Pair<Result<String>, Int> {
            var released = 0
            val built = runCatching { builtOn({ released++ }, block) }
            return built to released
        }
    }
}
