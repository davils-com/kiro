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

package com.davils.kiro.platform.foreign.windows

import com.davils.kore.core.annotation.DavilsInternal
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContainExactly

private const val TAG: String = "tag"

private const val REFUSED: Int = -1

class ToastCallsTest : FunSpec({
    test("a listener hears what becomes of a toast, and one that throws throws nothing at Windows") {
        listOf(false, true).forEach { isBroken ->
            val listener = HeardToasts(isBroken)
            val calls = ToastCalls(listener)
            calls.activated(tag = TAG, arguments = "1")
            calls.dismissed(tag = TAG, reason = 2)
            calls.failed(tag = TAG, code = REFUSED)
            listener.heard shouldContainExactly listOf("activated tag 1", "dismissed tag 2", "failed tag -1")
        }
    }
})
