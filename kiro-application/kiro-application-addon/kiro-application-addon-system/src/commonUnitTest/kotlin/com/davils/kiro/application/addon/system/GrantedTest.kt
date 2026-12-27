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

package com.davils.kiro.application.addon.system

import com.davils.kiro.application.addon.system.internal.Granted
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.shouldBe
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch

private const val LOCK: String = "lock"

class GrantedTest : FunSpec({
    test("hands on what was granted") {
        val back = mutableListOf<String>()
        Granted.awaited(giveBack = back::add) { answer -> answer(LOCK) } shouldBe LOCK
        Granted.awaited<String>(giveBack = back::add) { answer -> answer(null) } shouldBe null
        back.shouldBeEmpty()
    }

    test("gives back what is granted after nobody waits anymore") {
        val back = mutableListOf<String>()
        val answers = mutableListOf<(String?) -> Unit>()
        coroutineScope {
            val waiting = launch(start = CoroutineStart.UNDISPATCHED) {
                val _ = Granted.awaited(giveBack = { found: String -> val _ = back.add(found) }, request = answers::add)
            }
            waiting.cancelAndJoin()
        }
        answers.single().invoke(LOCK)
        back shouldBe listOf(LOCK)
    }
})
