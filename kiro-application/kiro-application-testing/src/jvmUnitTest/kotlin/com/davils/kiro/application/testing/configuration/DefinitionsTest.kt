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

package com.davils.kiro.application.testing.configuration

import com.davils.kiro.application.testing.configuration.fixture.Place
import com.davils.kiro.application.testing.configuration.fixture.changedPlace
import com.davils.kiro.application.testing.configuration.fixture.firstPlace
import com.davils.kiro.application.testing.configuration.fixture.movedPlace
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContainExactlyInAnyOrder
import io.kotest.matchers.shouldBe

private const val ROOT: String = "com.davils.kiro.application.testing"

class DefinitionsTest : FunSpec({
    test("every definition of a module is found, and only below the package") {
        definitionsBelow(root = "$ROOT.configuration", anchor = Place::class) shouldContainExactlyInAnyOrder
            listOf(firstPlace, changedPlace, movedPlace)
        definitionsBelow(root = "$ROOT.architecture", anchor = Place::class) shouldBe emptyList()
    }
})
