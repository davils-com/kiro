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

plugins {
    id("kiro.ui-serialization-library")
    id("kiro.translations")
}

kreate {
    project {
        description = "The navigation addon of Kiro on Kaddon: typed routes and destinations with their content, " +
            "the stack of pages and the guards of every window, menus, links and snapshots, and on screen the " +
            "outlet that shows the stack of a window, the shells and their menus, the inputs of the navigation and " +
            "the hosts of the desktop and the browser."
    }
}

kiroApplication {
    translations {
        packageName = "com.davils.kiro.application.addon.navigation.texts"
        bundle("navigation")
    }
}

dependencies {
    commonMainApi(libs.kore.core)
    commonMainApi(libs.kaddon.core)
    commonMainImplementation(libs.kore.kheck)
    commonMainImplementation(libs.knot.failure)
    commonMainApi(libs.kotlinx.coroutines.core)
    commonMainApi(project(":kiro-ui:kiro-ui-components"))
    commonMainApi(project(":kiro-application:kiro-application-core"))
    commonMainApi(project(":kiro-application:kiro-application-addon:kiro-application-addon-config"))
    commonMainApi(project(":kiro-application:kiro-application-addon:kiro-application-addon-shortcut"))
    commonMainImplementation(project(":kiro-application:kiro-application-addon:kiro-application-addon-instance"))
    commonMainImplementation(libs.compose.navigationevent)
    jvmMainApi(project(":kiro-ui:kiro-ui-window"))
}

val testConfigurations: Set<String> = setOf("commonUnitTestImplementation", "wasmJsTestImplementation")

configurations.matching { configuration -> configuration.name in testConfigurations }.configureEach {
    dependencies.add(project.dependencies.create(libs.kaddon.testing.get()))
}

configurations.matching { configuration -> configuration.name == "jvmUnitTestImplementation" }.configureEach {
    dependencies.add(project.dependencies.create(project(":kiro-application:kiro-application-testing")))
}
