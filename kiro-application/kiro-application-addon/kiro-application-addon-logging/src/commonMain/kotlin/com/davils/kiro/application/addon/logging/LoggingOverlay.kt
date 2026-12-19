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

package com.davils.kiro.application.addon.logging

import com.davils.kaddon.core.extension.Cardinality
import com.davils.kaddon.core.extension.ExtensionPoint
import com.davils.kaddon.core.extension.extensionPoint
import com.davils.kheck.core.Reconfiguration
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import com.davils.kheck.core.LoggingBuilder as KheckBuilder

/**
 * The extension point through which an addon lays settings over those of the addon [Logging], such as the settings of a
 * file. It takes one [LoggingOverlay]; a second one is refused. When its addon is unloaded, the settings of the code
 * apply again.
 *
 * @since 1.0.0
 */
public val LoggingOverlays: ExtensionPoint<LoggingOverlay> =
    extensionPoint(name = "kiro.logging.overlays") { cardinality = Cardinality.Single }

/**
 * Settings that an addon lays over those of the addon [Logging] while the application runs.
 *
 * Thread-safe.
 *
 * @since 1.0.0
 */
public class LoggingOverlay {
    private val target: MutableStateFlow<(suspend (KheckBuilder.() -> Unit) -> Reconfiguration)?> =
        MutableStateFlow(null)

    /**
     * Configures the logging anew, first with the block `kheck` of the addon and then with [block], and waits for the
     * addon to start. A section, a sink or a logger that both declare is refused, and a refused configuration keeps the
     * running one.
     *
     * @param block the settings, as kheck describes them.
     * @return what became of it.
     * @since 1.0.0
     */
    public suspend fun apply(block: KheckBuilder.() -> Unit): Reconfiguration {
        val attached = target.filterNotNull().first()
        return attached(block)
    }

    internal fun attach(apply: suspend (KheckBuilder.() -> Unit) -> Reconfiguration) {
        target.value = apply
    }

    /**
     * Shows whether the logging runs.
     *
     * @return the overlay as text.
     * @since 1.0.0
     */
    override fun toString(): String = "LoggingOverlay(isAttached=${target.value != null})"
}
