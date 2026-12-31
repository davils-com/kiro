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

package com.davils.kiro.ui.components.menubar

import androidx.compose.runtime.Immutable

/**
 * How a [Menubar] behaves.
 *
 * The keys of [isOpenedByAlt], [isOpenedByF10] and of the letters reach the menubar through [menubarKeys].
 *
 * @property collapse when one button stands for the menus.
 * @property collapsedLabel what the button says to assistive technology, or `null` for the text of the translations.
 * @property hasLetters whether each menu gets a letter of its label that opens it together with Alt, or alone while the
 * menubar has the focus. The letters are underlined while they work. Each menu gets the first letter of its label that
 * no menu before it has, and none if there is no such letter.
 * @property reservedLetters the letters no menu gets, such as those of shortcuts with Alt.
 * @property isOpenedByAlt whether the Alt key, pressed and released on its own, moves the focus into the menubar and
 * back.
 * @property isOpenedByF10 whether the F10 key moves the focus into the menubar and back.
 * @property isClosedByMarks whether a menu closes when a checkbox or a radio item of it is chosen, as the menus of
 * operating systems do.
 * @since 1.0.0
 */
@Immutable
public class MenubarOptions(
    public val collapse: MenubarCollapse = MenubarCollapse.Never,
    public val collapsedLabel: String? = null,
    public val hasLetters: Boolean = true,
    public val reservedLetters: Set<Char> = emptySet(),
    public val isOpenedByAlt: Boolean = true,
    public val isOpenedByF10: Boolean = true,
    public val isClosedByMarks: Boolean = false,
) {
    /**
     * Returns a copy of this [MenubarOptions] with the given values replaced and every other value kept.
     *
     * @param collapse the new value of [collapse].
     * @param collapsedLabel the new value of [collapsedLabel].
     * @param hasLetters the new value of [hasLetters].
     * @param reservedLetters the new value of [reservedLetters].
     * @param isOpenedByAlt the new value of [isOpenedByAlt].
     * @param isOpenedByF10 the new value of [isOpenedByF10].
     * @param isClosedByMarks the new value of [isClosedByMarks].
     * @return the copy.
     * @since 1.0.0
     */
    public fun copy(
        collapse: MenubarCollapse = this.collapse,
        collapsedLabel: String? = this.collapsedLabel,
        hasLetters: Boolean = this.hasLetters,
        reservedLetters: Set<Char> = this.reservedLetters,
        isOpenedByAlt: Boolean = this.isOpenedByAlt,
        isOpenedByF10: Boolean = this.isOpenedByF10,
        isClosedByMarks: Boolean = this.isClosedByMarks,
    ): MenubarOptions = MenubarOptions(
        collapse = collapse,
        collapsedLabel = collapsedLabel,
        hasLetters = hasLetters,
        reservedLetters = reservedLetters,
        isOpenedByAlt = isOpenedByAlt,
        isOpenedByF10 = isOpenedByF10,
        isClosedByMarks = isClosedByMarks,
    )

    override fun equals(other: Any?): Boolean = other is MenubarOptions && values() == other.values()

    override fun hashCode(): Int = values().hashCode()

    override fun toString(): String = "MenubarOptions(" +
        "collapse=$collapse, " +
        "collapsedLabel=${collapsedLabel.orEmpty()}, " +
        "hasLetters=$hasLetters, " +
        "reservedLetters=$reservedLetters, " +
        "isOpenedByAlt=$isOpenedByAlt, " +
        "isOpenedByF10=$isOpenedByF10, " +
        "isClosedByMarks=$isClosedByMarks)"

    private fun values(): List<Any?> = listOf(
        collapse,
        collapsedLabel,
        hasLetters,
        reservedLetters,
        isOpenedByAlt,
        isOpenedByF10,
        isClosedByMarks,
    )
}
