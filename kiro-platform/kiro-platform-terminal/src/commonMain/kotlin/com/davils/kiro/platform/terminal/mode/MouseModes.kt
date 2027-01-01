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

package com.davils.kiro.platform.terminal.mode

/**
 * What a program wants from the mouse.
 *
 * @property tracking what it wants to hear of.
 * @property encoding how it wants to read it.
 * @property isScrollKeys whether the wheel presses the arrows, as in a program in full screen without a mouse.
 * @since 1.0.0
 */
public class MouseModes(
    public val tracking: MouseTracking = MouseTracking.None,
    public val encoding: MouseEncoding = MouseEncoding.Bytes,
    public val isScrollKeys: Boolean = false,
) {
    /**
     * Shows what is told.
     *
     * @return the modes as text.
     * @since 1.0.0
     */
    override fun toString(): String = "MouseModes(tracking=$tracking, encoding=$encoding)"
}
