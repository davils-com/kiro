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

package com.davils.kiro.application.testing.configuration

import com.davils.kiro.application.addon.autostart.AutostartBuilder
import com.davils.kiro.application.addon.autostart.config.autostart
import com.davils.kiro.application.addon.config.declarationsOf
import com.davils.kiro.application.addon.instance.InstanceBuilder
import com.davils.kiro.application.addon.instance.config.instance
import com.davils.kiro.application.addon.job.JobsBuilder
import com.davils.kiro.application.addon.job.config.jobs
import com.davils.kiro.application.addon.logging.LoggingBuilder
import com.davils.kiro.application.addon.logging.config.logging
import com.davils.kiro.application.addon.navigation.NavigationBuilder
import com.davils.kiro.application.addon.shortcut.ShortcutsBuilder
import com.davils.kiro.application.addon.shortcut.config.shortcuts
import com.davils.kiro.application.addon.system.SystemBuilder
import com.davils.kiro.application.addon.system.config.system
import com.davils.kiro.application.addon.translation.TranslationBuilder
import com.davils.kiro.application.addon.translation.config.language
import io.kotest.core.spec.style.FunSpec
import kotlin.reflect.KClass

private const val ADDONS: String = "com.davils.kiro.application.addon"

private val ANCHORS: List<KClass<*>> = listOf(
    AutostartBuilder::class,
    InstanceBuilder::class,
    JobsBuilder::class,
    LoggingBuilder::class,
    NavigationBuilder::class,
    ShortcutsBuilder::class,
    SystemBuilder::class,
    TranslationBuilder::class,
)

class KiroConfigurationsTest : FunSpec({
    test("every text an earlier version of Kiro wrote is still read") {
        val declarations = declarationsOf {
            autostart()
            instance()
            jobs()
            language()
            logging()
            shortcuts()
            system()
        }
        val declared = declarations.map { declaration -> declaration.definition }
        val found = ANCHORS.flatMap { anchor -> definitionsBelow(root = ADDONS, anchor = anchor) }
        val definitions = (declared + found).distinctBy { definition -> definition.id }
        ConfigurationContract(definitions).verify()
    }
})
