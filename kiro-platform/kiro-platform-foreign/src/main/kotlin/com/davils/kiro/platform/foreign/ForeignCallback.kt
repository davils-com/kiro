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

package com.davils.kiro.platform.foreign

import com.davils.kore.core.annotation.DavilsInternal

/**
 * A function of Kiro that native code calls.
 *
 * @since 1.0.0
 */
@DavilsInternal
public fun interface ForeignCallback {
    /**
     * Answers a call of native code. What it throws ends the process, so it contains every failure itself.
     *
     * @param arguments the arguments, as [Foreign.callback] describes them.
     * @return the answer, or `null` for a function without one.
     * @since 1.0.0
     */
    public fun call(arguments: Array<Any?>): Any?
}
