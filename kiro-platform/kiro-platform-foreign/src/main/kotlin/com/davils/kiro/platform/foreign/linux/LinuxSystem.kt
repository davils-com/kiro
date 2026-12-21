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

package com.davils.kiro.platform.foreign.linux

import com.davils.kore.core.annotation.DavilsInternal

/**
 * The functions of Linux the addons of Kiro need beyond D-Bus. Every function answers `null` instead of throwing when
 * Linux refuses it or native access is not allowed.
 *
 * @since 1.0.0
 */
@DavilsInternal
public interface LinuxSystem {
    /**
     * Follows jumps of the wall clock, such as when it is set by hand or by NTP in a step, through `timerfd_create`
     * with `TFD_TIMER_CANCEL_ON_SET` on a thread of its own.
     *
     * @param listener is told every jump; what it throws is contained.
     * @return what ends it and closes its descriptors, or `null` if Linux refused it.
     * @since 1.0.0
     */
    public fun followClock(listener: () -> Unit): AutoCloseable?
}
