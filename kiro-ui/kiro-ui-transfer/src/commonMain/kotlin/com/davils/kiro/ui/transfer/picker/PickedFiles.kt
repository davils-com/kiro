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

package com.davils.kiro.ui.transfer.picker

import com.davils.kiro.ui.transfer.Limits
import com.davils.kiro.ui.transfer.content.TransferFile
import com.davils.kore.core.outcome.Outcome

internal fun <T> pickedFiles(
    picked: List<T>,
    file: (T) -> TransferFile,
): Outcome<List<TransferFile>, FilePickerFailure> {
    if (picked.size > Limits.MAX_FILES) return Outcome.Failure(FilePickerFailure.TooLarge)
    return Outcome.Success(picked.map(file))
}
