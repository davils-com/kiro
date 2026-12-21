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

package com.davils.kiro.application.addon.instance

import com.davils.kore.core.annotation.DavilsDsl
import com.davils.kore.core.dsl.ValidatingBuilder

/**
 * Declares the arguments of an application in `arguments { … }` of [InstanceBuilder].
 *
 * Not thread-safe; it is used by one thread while the application is described.
 *
 * @since 1.0.0
 */
@DavilsDsl
public class ArgumentsBuilder internal constructor() : ValidatingBuilder<InstanceArguments>() {
    private val flags: MutableList<String> = mutableListOf()
    private val options: MutableList<String> = mutableListOf()

    override val subject: String get() = "arguments"

    /**
     * Declares a flag that stands alone, such as `--minimized`.
     *
     * @param name the name with its two dashes.
     * @throws IllegalStateException if the builder was already built.
     * @since 1.0.0
     */
    public fun flag(name: String) {
        checkOpen()
        flags += name
    }

    /**
     * Declares an option that takes a value, such as `--profile`, given as `--profile=work` or `--profile work`.
     *
     * @param name the name with its two dashes.
     * @throws IllegalStateException if the builder was already built.
     * @since 1.0.0
     */
    public fun option(name: String) {
        checkOpen()
        options += name
    }

    override fun assemble(): InstanceArguments =
        InstanceArguments(declaredFlags = flags.toList(), declaredOptions = options.toList())
}
