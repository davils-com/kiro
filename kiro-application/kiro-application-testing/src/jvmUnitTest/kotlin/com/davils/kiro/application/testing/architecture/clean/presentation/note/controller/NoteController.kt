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

package com.davils.kiro.application.testing.architecture.clean.presentation.note.controller

import com.davils.kiro.application.core.controller.StatefulController
import com.davils.kiro.application.core.domain.invoke
import com.davils.kiro.application.testing.architecture.clean.domain.usecase.WatchNote

internal class NoteController(private val watchNote: WatchNote) :
    StatefulController<NoteState>(initial = NoteState(watchNote().current())) {
    val hint: String = "init { }"

    override suspend fun onStart() {
        observe(watchNote().changes) { state, note -> state.copy(note = note) }
    }
}
