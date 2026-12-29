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
package com.davils.kiro.application.core.data

import com.davils.kiro.application.core.fixture.Animal
import com.davils.kiro.application.core.fixture.AnimalMapper
import com.davils.kiro.application.core.fixture.AnimalRecord
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

class MapperTest : FunSpec({
    test("maps lists in their order, there and back") {
        val mapper = AnimalMapper()
        val animals = listOf(Animal("cat"), Animal("dog"))
        val records = mapper.toDtoList(animals)
        records shouldBe listOf(AnimalRecord("CAT"), AnimalRecord("DOG"))
        mapper.toDomainList(records) shouldBe animals
    }
})
