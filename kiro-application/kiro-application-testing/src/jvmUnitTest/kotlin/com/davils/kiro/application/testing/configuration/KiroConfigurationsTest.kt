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

import com.davils.kiro.application.addon.autostart.config.autostart
import com.davils.kiro.application.addon.config.declarationsOf
import com.davils.kiro.application.addon.instance.config.instance
import com.davils.kiro.application.addon.job.config.jobs
import com.davils.kiro.application.addon.logging.config.logging
import com.davils.kiro.application.addon.navigation.config.appearance
import com.davils.kiro.application.addon.navigation.workspace.workspaceConfiguration
import com.davils.kiro.application.addon.shortcut.config.shortcuts
import com.davils.kiro.application.addon.system.config.system
import com.davils.kiro.application.addon.translation.config.language
import io.kotest.core.spec.style.FunSpec

class KiroConfigurationsTest : FunSpec({
    test("every text an earlier version of Kiro wrote is still read") {
        val declarations = declarationsOf {
            appearance()
            autostart()
            instance()
            jobs()
            language()
            logging()
            shortcuts()
            system()
        }
        val known = declarations.map { declaration -> declaration.definition }
        val definitions = known + workspaceConfiguration
        ConfigurationContract(definitions).verify()
    }
})
