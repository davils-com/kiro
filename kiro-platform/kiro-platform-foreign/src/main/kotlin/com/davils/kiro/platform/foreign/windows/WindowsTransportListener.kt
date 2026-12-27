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

package com.davils.kiro.platform.foreign.windows

import com.davils.kore.core.annotation.DavilsInternal
import kotlin.time.Duration

/**
 * Hears what a person does with the media controls of Windows, on a thread of the system. An exception it throws is
 * contained.
 *
 * @since 1.0.0
 */
@DavilsInternal
public interface WindowsTransportListener {
    /**
     * A button was pressed.
     *
     * @param button the button, a number of `SystemMediaTransportControlsButton`.
     * @since 1.0.0
     */
    public fun pressed(button: Int)

    /**
     * Another position was asked for.
     *
     * @param position the position, which may lie outside of what is played.
     * @since 1.0.0
     */
    public fun placed(position: Duration)
}
