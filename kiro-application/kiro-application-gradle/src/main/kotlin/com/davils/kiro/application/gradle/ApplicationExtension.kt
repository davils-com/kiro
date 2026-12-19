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

package com.davils.kiro.application.gradle

import com.davils.kiro.application.gradle.translation.TranslationSpec
import org.gradle.api.Action
import org.gradle.api.provider.Property
import org.gradle.api.tasks.Nested

/**
 * The block `kiroApplication { }` of a build.
 *
 * It is configured while the build is configured and is not safe to share between threads.
 *
 * @since 1.0.0
 */
public abstract class ApplicationExtension {
    private val listeners: MutableList<Action<TranslationSpec>> = mutableListOf()

    private var isTranslated: Boolean = false

    /**
     * The version of the libraries of Kiro the plugin adds and runs; its own version by default.
     *
     * @since 1.0.0
     */
    public abstract val version: Property<String>

    /**
     * The translations of the module.
     *
     * @since 1.0.0
     */
    @get:Nested
    public abstract val translations: TranslationSpec

    /**
     * Turns translations in YAML into typed Kotlin.
     *
     * @param configure the languages and the bundles.
     * @since 1.0.0
     */
    public fun translations(configure: Action<TranslationSpec>) {
        configure.execute(translations)
        if (isTranslated) return
        isTranslated = true
        listeners.forEach { listener -> listener.execute(translations) }
    }

    internal fun onTranslations(listener: Action<TranslationSpec>) {
        listeners += listener
    }
}
