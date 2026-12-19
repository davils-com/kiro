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
    id("kiro.desktop-library")
    id("kiro.translations")
}

kreate {
    project {
        description = "The desktop addon of Kiro on Kaddon: the splash screen that shows the start of an " +
            "application, with the addons that start as its steps, and the tray of the operating system with its " +
            "menu and its notifications."
    }
}

kiroApplication {
    translations {
        packageName = "com.davils.kiro.application.addon.desktop.texts"
        bundle("desktop")
    }
}

dependencies {
    api(project(":kiro-application:kiro-application-addon:kiro-application-addon-navigation"))
    api(project(":kiro-ui:kiro-ui-window"))
    implementation(libs.kore.kheck)
    implementation(libs.knot.failure)
}

configurations.matching { configuration -> configuration.name == "unitTestImplementation" }.configureEach {
    dependencies.add(project.dependencies.create(project(":kiro-application:kiro-application-testing")))
}
