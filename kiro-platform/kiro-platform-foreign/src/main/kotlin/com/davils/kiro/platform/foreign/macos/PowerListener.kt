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

package com.davils.kiro.platform.foreign.macos

import com.davils.kore.core.annotation.DavilsInternal

/**
 * Is told the messages of the power management of macOS.
 *
 * @since 1.0.0
 */
@DavilsInternal
public fun interface PowerListener {
    /**
     * Takes one message. A message that [PowerMessage.isAnswered] must be answered through the registration within
     * thirty seconds; when the listener throws, it is allowed at once.
     *
     * @param message the message.
     * @param notification the number an answer names.
     * @since 1.0.0
     */
    public fun told(message: PowerMessage, notification: Long)
}
