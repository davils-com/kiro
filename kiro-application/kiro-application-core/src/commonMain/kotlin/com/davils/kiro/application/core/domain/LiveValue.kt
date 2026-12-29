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
package com.davils.kiro.application.core.domain

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow

/**
 * A value that is there at once and may change later.
 *
 * It belongs to a value that is put together from others, where a [StateFlow] would need a scope to work in: [current]
 * reads it now, and [changes] follows it only while somebody listens.
 *
 * Thread-safe, as far as both of its parts are.
 *
 * @param T the type of the value.
 * @since 1.0.0
 */
public interface LiveValue<out T> {
    /**
     * The value now and after every change of it, beginning with the one that is there when it is collected.
     *
     * @since 1.0.0
     */
    public val changes: Flow<T>

    /**
     * Reads the value as it is now.
     *
     * @return the value.
     * @since 1.0.0
     */
    public fun current(): T
}
