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

import com.davils.kiro.application.gradle.translation.TranslationWiring
import org.gradle.api.Plugin
import org.gradle.api.Project

private const val EXTENSION: String = "kiroApplication"

/**
 * The plugin `com.davils.kiro.application`, which builds what an application on Kiro needs besides its code.
 *
 * Every part is a block of [ApplicationExtension] and does nothing until a build configures it. Today this is
 * `translations { }`, which turns translations in YAML into typed Kotlin; see
 * [com.davils.kiro.application.gradle.translation.TranslationSpec].
 *
 * @since 1.0.0
 */
public class ApplicationPlugin : Plugin<Project> {
    override fun apply(project: Project) {
        val extension = project.extensions.create(EXTENSION, ApplicationExtension::class.java)
        extension.version.convention(pluginVersion())
        extension.onTranslations { spec -> TranslationWiring(project, extension, spec).wire() }
    }

    private fun pluginVersion(): String {
        val found = ApplicationPlugin::class.java.`package`
        return listOfNotNull(found.implementationVersion, "unspecified").first()
    }
}
