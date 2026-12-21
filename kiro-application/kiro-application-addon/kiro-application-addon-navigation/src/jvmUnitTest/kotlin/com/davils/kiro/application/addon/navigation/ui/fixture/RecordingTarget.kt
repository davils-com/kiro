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

package com.davils.kiro.application.addon.navigation.ui.fixture

import com.davils.katalog.files.FilePath
import com.davils.kiro.application.addon.navigation.ui.internal.ActivationTarget
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update
import java.util.concurrent.CopyOnWriteArrayList

internal class RecordingTarget(override val isShownOnHandoff: Boolean) : ActivationTarget {
    val links: MutableStateFlow<List<String>> = MutableStateFlow(emptyList())

    val files: MutableList<FilePath> = CopyOnWriteArrayList()

    var shown: Int = 0

    override fun allows(link: String): Boolean = link.startsWith("kiro:")

    override suspend fun link(link: String) {
        links.update { current -> current + link }
    }

    override fun files(files: List<FilePath>) {
        this.files += files
    }

    override fun show() {
        shown += 1
    }
}
