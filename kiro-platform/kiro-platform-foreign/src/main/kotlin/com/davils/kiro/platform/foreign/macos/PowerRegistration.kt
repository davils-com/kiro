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
 * A registration for the power management of macOS. Closing it ends the registration and releases its port.
 *
 * @since 1.0.0
 */
@DavilsInternal
public interface PowerRegistration : AutoCloseable {
    /**
     * Allows a sleep, `IOAllowPowerChange`.
     *
     * @param notification the number of the message.
     * @return whether macOS took the answer.
     * @since 1.0.0
     */
    public fun allow(notification: Long): Boolean

    /**
     * Refuses an idle sleep, `IOCancelPowerChange`; a sleep that [PowerMessage.WillSleep] announced cannot be refused.
     *
     * @param notification the number of the message.
     * @return whether macOS took the answer.
     * @since 1.0.0
     */
    public fun cancel(notification: Long): Boolean
}
