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

@file:OptIn(DavilsInternal::class)

package com.davils.kiro.ui.transfer.clipboard

import com.davils.kiro.ui.transfer.content.TransferKind
import com.davils.kore.core.annotation.DavilsInternal
import com.davils.kore.core.collection.immutableSet

/**
 * What the clipboard made of a content it took.
 *
 * Immutable.
 *
 * @param omitted the forms of the content the platform cannot take.
 * @property isConcealed whether the history of the clipboard was asked to leave the content out. It is `false` when
 * nobody asked for it and where the platform knows no such mark, as in a browser.
 * @since 1.0.0
 */
public class ClipboardReceipt(omitted: Set<TransferKind>, public val isConcealed: Boolean) {
    /**
     * The forms of the content that are not on the clipboard, because the platform cannot take them.
     *
     * @since 1.0.0
     */
    public val omitted: Set<TransferKind> = omitted.immutableSet()

    override fun equals(other: Any?): Boolean =
        other is ClipboardReceipt && omitted == other.omitted && isConcealed == other.isConcealed

    override fun hashCode(): Int = listOf(omitted, isConcealed).hashCode()

    override fun toString(): String = "ClipboardReceipt(omitted=$omitted, isConcealed=$isConcealed)"
}
