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

package com.davils.kiro.application.testing.architecture.clean.data.mapper

import com.davils.kiro.application.core.data.ToDomainMapper
import com.davils.kiro.application.testing.architecture.clean.data.dto.NoteRecord
import com.davils.kiro.application.testing.architecture.clean.domain.model.Note

private val LONGEST: Int = "a note of this length is still easy to read".length

internal class NoteMapper : ToDomainMapper<NoteRecord, Note> {
    override fun toDomain(dto: NoteRecord): Note = Note(dto.text.shortened())
}

private fun String.shortened(): String = take(LONGEST)
