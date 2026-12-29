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

package com.davils.kiro.application.testing.architecture.clean.domain.usecase

import com.davils.kiro.application.core.domain.LiveValue
import com.davils.kiro.application.core.domain.WatchUseCase
import com.davils.kiro.application.core.domain.liveValueOf
import com.davils.kiro.application.testing.architecture.clean.data.repository.NoteRepository
import com.davils.kiro.application.testing.architecture.clean.domain.model.Note
import kotlinx.coroutines.flow.flowOf

internal class WatchNote(private val notes: NoteRepository) : WatchUseCase<Unit, Note> {
    override fun invoke(input: Unit): LiveValue<Note> = liveValueOf(changes = flowOf(notes.current()), notes::current)
}
