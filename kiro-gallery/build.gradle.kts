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
    id("kiro.gallery")
    id("kiro.translation-compiler")
}

kreate {
    project {
        description = "The gallery of Kiro: every component in the light and the dark theme, on the desktop and in the browser."

        tests {
            timeoutMinutes = 60
        }
    }
}

kiroApplication {
    translations {
        packageName = "com.davils.kiro.gallery.texts"
        languagesName = "GalleryLanguages"
        languages("de")
        dialect("bar") {
            fallback = "de"
            displayName = "Boarisch"
        }
        listOf("fr", "ar").forEach { tag ->
            language(tag) {
                draft = true
            }
        }
        bundle("gallery")
    }
}

dependencies {
    commonMainImplementation(project(":kiro-ui:kiro-ui-components"))
    commonMainImplementation(project(":kiro-ui:kiro-ui-audio"))
    commonMainImplementation(project(":kiro-ui:kiro-ui-ai"))
    commonMainImplementation(project(":kiro-ui:kiro-ui-code"))
    commonMainImplementation(project(":kiro-ui:kiro-ui-data"))
    commonMainImplementation(project(":kiro-ui:kiro-ui-media"))
    commonMainImplementation(project(":kiro-ui:kiro-ui-effects"))
    commonMainImplementation(project(":kiro-ui:kiro-ui-map"))
    commonMainImplementation(project(":kiro-ui:kiro-ui-markdown"))
    commonMainImplementation(project(":kiro-ui:kiro-ui-math"))
    commonMainImplementation(project(":kiro-ui:kiro-ui-diagram"))
    commonMainImplementation(project(":kiro-ui:kiro-ui-web"))
    commonMainImplementation(project(":kiro-ui:kiro-ui-terminal"))
    commonMainImplementation(project(":kiro-ui:kiro-ui-motion"))
    commonMainImplementation(project(":kiro-application:kiro-application-addon:kiro-application-addon-navigation"))
    commonMainImplementation(project(":kiro-application:kiro-application-core"))
    commonMainImplementation(project(":kiro-application:kiro-application-addon:kiro-application-addon-logging"))
    commonMainImplementation(project(":kiro-application:kiro-application-addon:kiro-application-addon-filesystem"))
    commonMainImplementation(project(":kiro-application:kiro-application-addon:kiro-application-addon-job"))
    commonMainImplementation(project(":kiro-application:kiro-application-addon:kiro-application-addon-config"))
    commonMainImplementation(project(":kiro-application:kiro-application-addon:kiro-application-addon-process"))
    commonMainImplementation(project(":kiro-application:kiro-application-addon:kiro-application-addon-secret"))
    commonMainImplementation(project(":kiro-application:kiro-application-addon:kiro-application-addon-shortcut"))
    commonMainImplementation(project(":kiro-application:kiro-application-addon:kiro-application-addon-translation"))
    commonMainImplementation(libs.compose.resources)
    jvmMainImplementation(project(":kiro-ui:kiro-ui-window"))
    jvmMainImplementation(project(":kiro-application:kiro-application-addon:kiro-application-addon-desktop"))
    jvmMainImplementation(libs.bundles.gallery.desktop)
}
