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

package com.davils.kiro.ui.components.dropzone.fixture

import java.awt.Component
import java.awt.Point
import java.awt.datatransfer.StringSelection
import java.awt.datatransfer.Transferable
import java.awt.dnd.DnDConstants
import java.awt.dnd.DropTarget
import java.awt.dnd.DropTargetContext
import java.awt.dnd.DropTargetDropEvent

private const val COPY: Int = DnDConstants.ACTION_COPY

private fun contextOf(): DropTargetContext = DropTarget(object : Component() {}, null).dropTargetContext

internal class TextDrop : DropTargetDropEvent(contextOf(), Point(0, 0), COPY, COPY) {
    override fun getTransferable(): Transferable = StringSelection("text")

    private companion object {
        const val serialVersionUID: Long = 1L
    }
}
