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

import androidx.compose.ui.draganddrop.DragAndDropEvent
import androidx.compose.ui.draganddrop.DragAndDropTransferData
import androidx.compose.ui.geometry.Offset
import com.davils.kiro.ui.transfer.TransferRefusal
import com.davils.kiro.ui.transfer.content.TransferContent
import com.davils.kiro.ui.transfer.content.TransferKind
import com.davils.kiro.ui.transfer.drag.TransferAction
import com.davils.kore.core.outcome.Outcome

internal expect fun transferDataOf(session: DragSession, grip: Offset): DragAndDropTransferData

internal expect fun offerOf(event: DragAndDropEvent): Offer

internal expect fun actionOf(event: DragAndDropEvent, allowed: List<TransferAction>): TransferAction?

internal expect fun contentOf(
    event: DragAndDropEvent,
    kinds: Set<TransferKind>,
): Outcome<TransferContent?, TransferRefusal>

internal expect fun settle(action: TransferAction?)

internal expect fun watchEnd(onEnd: () -> Unit)
