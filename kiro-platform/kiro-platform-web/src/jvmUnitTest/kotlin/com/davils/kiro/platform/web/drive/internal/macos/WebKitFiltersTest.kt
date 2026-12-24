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

package com.davils.kiro.platform.web.drive.internal.macos

import com.davils.kiro.platform.foreign.macos.Completions
import com.davils.kiro.platform.foreign.macos.ObjectiveC
import com.davils.kiro.platform.web.fixture.isEngineTest
import com.davils.kiro.platform.web.fixture.isMac
import com.davils.kiro.platform.web.fixture.patience
import com.davils.kiro.platform.web.policy.webPolicy
import com.davils.kore.core.annotation.DavilsInternal
import io.kotest.assertions.nondeterministic.eventually
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContainAll
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.withTimeout

private suspend fun kept(): List<String> {
    val names = CompletableDeferred<List<String>>()
    MainThread.insist {
        val done = Completions.of { found, _ ->
            val _ = names.complete(WebKit.elementsOf(found).mapNotNull(ObjectiveC::text))
        }
        ObjectiveC.tell(WebKitFilters.store(), "getAvailableContentRuleListIdentifiers:", done)
    }
    return withTimeout(patience) { names.await() }
}

class WebKitFiltersTest : FunSpec({
    test("the rules of a policy do not stay on the disk").config(enabled = isMac && isEngineTest) {
        val before = kept()
        val filter = WebKitFilters.of(webPolicy { pages { allow("https://example.com") } })

        eventually(patience) { before shouldContainAll kept() }
        WebKitFilters.release(filter)
    }
})
