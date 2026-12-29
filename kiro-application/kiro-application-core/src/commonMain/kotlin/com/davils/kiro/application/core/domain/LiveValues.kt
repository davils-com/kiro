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

import com.davils.kiro.application.core.domain.internal.MappedValue
import com.davils.kiro.application.core.domain.internal.ReadValue
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow

/**
 * Makes a [LiveValue] from the two ways to get at it.
 *
 * @param T the type of the value.
 * @param changes the value now and after every change of it.
 * @param current reads the value as it is now.
 * @return the value.
 * @since 1.0.0
 */
public fun <T> liveValueOf(changes: Flow<T>, current: () -> T): LiveValue<T> =
    ReadValue(changes = changes, read = current)

/**
 * Shows this state as a [LiveValue], which can only be read.
 *
 * @param T the type of the value.
 * @return the value.
 * @since 1.0.0
 */
public fun <T> StateFlow<T>.asLiveValue(): LiveValue<T> = liveValueOf(changes = this) { value }

/**
 * Makes a [LiveValue] of what [transform] returns for this one. A change that leaves the result as it was is not
 * passed on.
 *
 * @param T the type of this value.
 * @param R the type of the result.
 * @param transform returns the result for a value; it must be pure, because it runs for every read and every change.
 * @return the result.
 * @since 1.0.0
 */
public fun <T, R> LiveValue<T>.map(transform: (value: T) -> R): LiveValue<R> =
    MappedValue(source = this, transform = transform)
