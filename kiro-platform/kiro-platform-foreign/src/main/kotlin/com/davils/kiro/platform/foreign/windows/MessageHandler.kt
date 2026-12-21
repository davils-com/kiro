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

package com.davils.kiro.platform.foreign.windows

import com.davils.kore.core.annotation.DavilsInternal

/**
 * Answers the messages of a [MessageWindow], on the thread of the window.
 *
 * @since 1.0.0
 */
@DavilsInternal
public fun interface MessageHandler {
    /**
     * Answers one message. What it throws is contained and the message goes to `DefWindowProcW`.
     *
     * @param message the number of the message, such as [WindowsMessages.WTS_SESSION_CHANGE].
     * @param wParam the first parameter.
     * @param lParam the second parameter.
     * @return the answer, or `null` to leave the message to `DefWindowProcW`.
     * @since 1.0.0
     */
    public fun handle(message: Int, wParam: Long, lParam: Long): Long?
}
