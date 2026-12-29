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

package com.davils.kiro.application.testing.architecture.clean.data.repository

import com.davils.kiro.application.core.data.Repository
import com.davils.kiro.application.testing.architecture.clean.data.mapper.NoteMapper
import com.davils.kiro.application.testing.architecture.clean.data.source.NoteSource
import com.davils.kiro.application.testing.architecture.clean.domain.model.Note

internal class NoteRepository(source: NoteSource, private val mapper: NoteMapper = NoteMapper()) :
    Repository<NoteSource>(source) {
    fun current(): Note = mapper.toDomain(source.current())
}
