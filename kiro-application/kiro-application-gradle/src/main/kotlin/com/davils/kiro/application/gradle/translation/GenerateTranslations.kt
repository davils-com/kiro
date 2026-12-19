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

package com.davils.kiro.application.gradle.translation

import org.gradle.api.file.DirectoryProperty
import org.gradle.api.file.FileSystemOperations
import org.gradle.api.tasks.CacheableTask
import org.gradle.api.tasks.OutputDirectory
import org.gradle.api.tasks.TaskAction
import javax.inject.Inject

/**
 * Checks the translations and writes them as typed Kotlin: `kiroTranslationsGenerate`.
 *
 * @since 1.0.0
 */
@CacheableTask
public abstract class GenerateTranslations : TranslationTask() {
    /**
     * The folder of the Kotlin. It is emptied first.
     *
     * @since 1.0.0
     */
    @get:OutputDirectory
    public abstract val sources: DirectoryProperty

    /**
     * The folder of the resources, such as the license of CLDR. It is emptied first.
     *
     * @since 1.0.0
     */
    @get:OutputDirectory
    public abstract val resources: DirectoryProperty

    /**
     * Empties the folders.
     *
     * @since 1.0.0
     */
    @get:Inject
    protected abstract val files: FileSystemOperations

    init {
        description = "Checks the translations and writes them as typed Kotlin."
    }

    /**
     * Generates.
     *
     * @throws org.gradle.api.GradleException if a translation has an error.
     * @since 1.0.0
     */
    @TaskAction
    public fun generate() {
        files.delete { spec -> spec.delete(sources, resources) }
        launch(mode = "Generate", sources = sources.get().asFile, resources = resources.get().asFile)
    }
}
