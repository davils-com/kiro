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

package com.davils.kiro.ui.transfer.picker.internal

import com.davils.kiro.ui.transfer.picker.DirectoryRequest
import com.davils.kiro.ui.transfer.picker.FilePickerFailure
import com.davils.kiro.ui.transfer.picker.FileRequest
import com.davils.kiro.ui.transfer.picker.SaveRequest
import com.davils.kore.core.outcome.Outcome
import java.nio.file.Path

internal fun interface FileDialogs {
    suspend fun choose(request: FileRequest): Outcome<List<Path>, FilePickerFailure>?

    suspend fun chooseDirectory(request: DirectoryRequest): Outcome<Path?, FilePickerFailure>? = null

    suspend fun chooseTarget(request: SaveRequest): Outcome<Path?, FilePickerFailure>? = null
}
