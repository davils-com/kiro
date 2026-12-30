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

package com.davils.kiro.application.addon.navigation.workspace.area

import androidx.compose.runtime.Immutable
import com.davils.kiro.ui.components.button.ButtonVariant
import com.davils.kiro.ui.components.empty.EmptyStyle
import com.davils.kiro.ui.components.spinner.SpinnerStyle
import kotlin.time.Duration

/**
 * The look and the texts of a [ViewPlaceholder].
 *
 * @property empty the style of the icon, the texts and the button.
 * @property loading the style of the spinner while the pages of a view are loaded.
 * @property loadingDelay how long the view stays empty before the spinner appears, so that a fast one does not flicker.
 * @property loadingLabel the spoken label of the spinner.
 * @property reloadVariant the variant of the button that loads the view again.
 * @property reloadLabel the text of the button that loads the view again.
 * @property missing what a view says whose destination nobody declares at the moment.
 * @property refused what a view says whose pages were not allowed to open.
 * @property failed what a view says whose content failed.
 * @since 1.0.0
 */
@Immutable
public class ViewPlaceholderStyle(
    public val empty: EmptyStyle,
    public val loading: SpinnerStyle,
    public val loadingDelay: Duration,
    public val loadingLabel: String,
    public val reloadVariant: ButtonVariant,
    public val reloadLabel: String,
    public val missing: ViewNotice,
    public val refused: ViewNotice,
    public val failed: ViewNotice,
) {
    /**
     * Returns a copy of this [ViewPlaceholderStyle] with the given values replaced and every other value kept.
     *
     * @param empty the new value of [empty].
     * @param loading the new value of [loading].
     * @param loadingDelay the new value of [loadingDelay].
     * @param loadingLabel the new value of [loadingLabel].
     * @param reloadVariant the new value of [reloadVariant].
     * @param reloadLabel the new value of [reloadLabel].
     * @param missing the new value of [missing].
     * @param refused the new value of [refused].
     * @param failed the new value of [failed].
     * @return the copy.
     * @since 1.0.0
     */
    public fun copy(
        empty: EmptyStyle = this.empty,
        loading: SpinnerStyle = this.loading,
        loadingDelay: Duration = this.loadingDelay,
        loadingLabel: String = this.loadingLabel,
        reloadVariant: ButtonVariant = this.reloadVariant,
        reloadLabel: String = this.reloadLabel,
        missing: ViewNotice = this.missing,
        refused: ViewNotice = this.refused,
        failed: ViewNotice = this.failed,
    ): ViewPlaceholderStyle = ViewPlaceholderStyle(
        empty = empty,
        loading = loading,
        loadingDelay = loadingDelay,
        loadingLabel = loadingLabel,
        reloadVariant = reloadVariant,
        reloadLabel = reloadLabel,
        missing = missing,
        refused = refused,
        failed = failed,
    )

    override fun equals(other: Any?): Boolean = other is ViewPlaceholderStyle && values() == other.values()

    override fun hashCode(): Int = values().hashCode()

    override fun toString(): String = "ViewPlaceholderStyle(" +
        "empty=$empty, " +
        "loading=$loading, " +
        "loadingDelay=$loadingDelay, " +
        "loadingLabel=$loadingLabel, " +
        "reloadVariant=$reloadVariant, " +
        "reloadLabel=$reloadLabel, " +
        "missing=$missing, " +
        "refused=$refused, " +
        "failed=$failed)"

    private fun values(): List<Any?> = listOf(
        empty,
        loading,
        loadingDelay,
        loadingLabel,
        reloadVariant,
        reloadLabel,
        missing,
        refused,
        failed,
    )
}
