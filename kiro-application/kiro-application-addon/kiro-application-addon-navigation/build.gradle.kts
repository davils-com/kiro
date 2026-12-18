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
    id("kiro.ui-library")
}

kreate {
    project {
        description = "The navigation of Kiro on screen: the pages of the destinations, the outlet that shows the " +
            "stack of a window, the shells and their menus, the windows of the desktop and the web window in sync " +
            "with the history of the browser, all on the headless router of kiro-application-core."
    }
}

dependencies {
    commonMainApi(project(":kiro-application:kiro-application-core"))
    commonMainApi(project(":kiro-ui:kiro-ui-components"))
    commonMainImplementation(libs.compose.ui.backhandler)
    jvmMainApi(project(":kiro-ui:kiro-ui-window"))
}

configurations.matching { configuration -> configuration.name == "jvmUnitTestImplementation" }.configureEach {
    dependencies.add(project.dependencies.create(project(":kiro-application:kiro-application-testing")))
}
