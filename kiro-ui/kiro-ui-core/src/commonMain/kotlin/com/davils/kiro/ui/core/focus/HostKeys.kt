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

package com.davils.kiro.ui.core.focus

import androidx.compose.runtime.ProvidableCompositionLocal
import androidx.compose.runtime.staticCompositionLocalOf
import com.davils.kore.core.annotation.DavilsInternal
import kotlinx.coroutines.flow.Flow

/**
 * The keys of the application that come before the element with the focus.
 *
 * Compose offers a key to the whole window first. A part that is no element of Compose, such as a web page with the
 * keyboard, hides its keys from the window, so it asks here which of them it has to give up.
 *
 * @since 1.0.0
 */
@DavilsInternal
public interface HostKeys {
    /**
     * The keys that belong to the application now, and again whenever they change.
     *
     * @since 1.0.0
     */
    public val keys: Flow<Set<HostKey>>

    /**
     * Starts what belongs to a key, as if it was pressed in the window.
     *
     * @param key the key that was pressed.
     * @return whether the application took it.
     * @since 1.0.0
     */
    public fun press(key: HostKey): Boolean
}

/**
 * The keys of the application at this place, `null` where nobody describes any.
 *
 * @since 1.0.0
 */
@DavilsInternal
public val LocalHostKeys: ProvidableCompositionLocal<HostKeys?> = staticCompositionLocalOf { null }
