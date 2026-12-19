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

package com.davils.kiro.ui.transfer.drag

import com.davils.kiro.ui.transfer.content.TransferKey
import com.davils.kiro.ui.transfer.content.TransferKind
import com.davils.kore.core.annotation.DavilsInternal
import com.davils.kore.core.collection.immutableSet

/**
 * What a drop target takes: every content that has one of the [kinds] or an object under one of the [keys].
 *
 * While a content is dragged, only its forms are known. Names, endings and sizes of files are known once they are
 * dropped, so a target checks those when it gets the [Drop].
 *
 * Immutable.
 *
 * @param kinds the forms the target takes.
 * @param keys the objects of the application the target takes.
 * @since 1.0.0
 */
public class DropFilter(kinds: Set<TransferKind> = emptySet(), keys: Set<TransferKey<*>> = emptySet()) {
    /**
     * The forms the target takes.
     *
     * @since 1.0.0
     */
    public val kinds: Set<TransferKind> = kinds.immutableSet()

    /**
     * The objects of the application the target takes.
     *
     * @since 1.0.0
     */
    public val keys: Set<TransferKey<*>> = keys.immutableSet()

    internal val readable: Set<TransferKind>
        get() = kinds + setOf(TransferKind.Values).filter { keys.isNotEmpty() }

    /**
     * Tells whether the target takes a content.
     *
     * @param kinds the forms of the content.
     * @param keys the keys of the objects of the application in it.
     * @return whether one of them fits.
     * @since 1.0.0
     */
    public fun accepts(kinds: Set<TransferKind>, keys: Set<TransferKey<*>>): Boolean =
        this.kinds.any { kind -> kind in kinds } || this.keys.any { key -> key in keys }

    override fun equals(other: Any?): Boolean = other is DropFilter && kinds == other.kinds && keys == other.keys

    override fun hashCode(): Int = listOf(kinds, keys).hashCode()

    override fun toString(): String = "DropFilter(kinds=$kinds, keys=$keys)"
}

/**
 * Returns the filter of a target that takes the given forms.
 *
 * @param kinds the forms.
 * @return the filter.
 * @since 1.0.0
 */
public fun accepting(vararg kinds: TransferKind): DropFilter = DropFilter(kinds = kinds.toSet())

/**
 * Returns the filter of a target that takes the given objects of the application and nothing from outside.
 *
 * @param keys the keys of the objects.
 * @return the filter.
 * @since 1.0.0
 */
public fun accepting(vararg keys: TransferKey<*>): DropFilter = DropFilter(keys = keys.toSet())
