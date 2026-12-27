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

package com.davils.kiro.ui.data

import androidx.compose.ui.focus.FocusRequester
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

private const val ROW: String = "row"

class FocusRequestersTest : FunSpec({
    test("keep only the rows that are shown") {
        val requesters = FocusRequesters()
        val requester = FocusRequester()

        requesters.enter(id = ROW, requester = requester)
        requesters.count shouldBe 1

        requesters.leave(id = ROW, requester = requester)
        requesters.count shouldBe 0
    }

    test("keep a row that is shown at another place before it leaves the first one") {
        val requesters = FocusRequesters()
        val first = FocusRequester()

        requesters.enter(id = ROW, requester = first)
        requesters.enter(id = ROW, requester = FocusRequester())
        requesters.leave(id = ROW, requester = first)

        requesters.count shouldBe 1
    }
})
