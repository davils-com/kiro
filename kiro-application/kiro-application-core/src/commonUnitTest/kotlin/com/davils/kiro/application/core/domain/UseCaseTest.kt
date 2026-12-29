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
package com.davils.kiro.application.core.domain

import com.davils.kiro.application.core.fixture.AddStray
import com.davils.kiro.application.core.fixture.AnimalMock
import com.davils.kiro.application.core.fixture.AnimalRepository
import com.davils.kiro.application.core.fixture.WatchAnimals
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

class UseCaseTest : FunSpec({
    test("a use case without an input is called without one, from the source to the model") {
        val animals = AnimalRepository(AnimalMock("CAT"))
        val watched = WatchAnimals(animals)()
        watched.current().map { animal -> animal.name } shouldBe listOf("cat")
        AddStray(animals)() shouldBe true
        watched.current().map { animal -> animal.name } shouldBe listOf("cat", AddStray.NAME)
    }
})
