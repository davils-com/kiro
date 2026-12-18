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

package com.davils.kiro.application.addon.navigation.stack

import kotlin.reflect.KClass

/**
 * The key of a result an entry hands back to the one that opened it with [PageRouter.navigateForResult]. Made by
 * [resultKey] as a top-level value; compared by identity, so two keys with the same name are different keys.
 *
 * @param T the type of the result.
 * @property name the name, shown by `toString`.
 * @property valueClass the class every value is checked against.
 * @since 1.0.0
 */
public class ResultKey<T : Any> @PublishedApi internal constructor(
    public val name: String,
    public val valueClass: KClass<T>,
) {
    /**
     * Shows the name.
     *
     * @return the key as text.
     * @since 1.0.0
     */
    override fun toString(): String = "ResultKey($name)"
}
