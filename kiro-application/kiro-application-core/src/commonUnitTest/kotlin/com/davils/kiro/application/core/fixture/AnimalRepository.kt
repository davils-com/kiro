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
package com.davils.kiro.application.core.fixture

import com.davils.kiro.application.core.data.Repository
import com.davils.kiro.application.core.data.toDomainList
import com.davils.kiro.application.core.domain.LiveValue
import com.davils.kiro.application.core.domain.asLiveValue
import com.davils.kiro.application.core.domain.map

internal class AnimalRepository(source: AnimalSource, private val mapper: AnimalMapper = AnimalMapper()) :
    Repository<AnimalSource>(source) {
    private val records: LiveValue<List<AnimalRecord>> = source.records.asLiveValue()

    val all: LiveValue<List<Animal>> = records.map { found -> mapper.toDomainList(found) }

    suspend fun add(animal: Animal): Boolean = source.write(mapper.toDto(animal))
}
