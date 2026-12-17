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

package com.davils.kiro.application.core.plugin

import kotlin.reflect.KClass

/**
 * Creates the key under which plugins contribute values of type [T].
 *
 * @param T the type of the contributions, a class or an interface.
 * @param name the name of the key, shown in failures.
 * @return the key.
 * @since 1.0.0
 */
public inline fun <reified T : Any> contributionKey(name: String): ContributionKey<T> =
    contributionKeyOf(name = name, type = T::class)

@PublishedApi
internal fun <T : Any> contributionKeyOf(name: String, type: KClass<T>): ContributionKey<T> =
    ContributionKey(name = name, type = type)
