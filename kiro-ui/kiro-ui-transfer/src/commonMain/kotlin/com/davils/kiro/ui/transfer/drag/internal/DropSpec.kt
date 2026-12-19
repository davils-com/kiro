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

package com.davils.kiro.ui.transfer.drag.internal

import com.davils.kiro.ui.transfer.TransferRefusal
import com.davils.kiro.ui.transfer.drag.Drop
import com.davils.kiro.ui.transfer.drag.DropFilter
import com.davils.kiro.ui.transfer.drag.DropTargetState
import com.davils.kiro.ui.transfer.drag.TransferAction

internal data class DropSpec(
    val filter: DropFilter,
    val state: DropTargetState,
    val actions: List<TransferAction>,
    val isEnabled: Boolean,
    val onRefuse: (TransferRefusal) -> Unit,
    val onDrop: (Drop) -> Boolean,
)
