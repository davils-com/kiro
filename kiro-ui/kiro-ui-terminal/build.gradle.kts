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
    id("kiro.translations")
}

kreate {
    project {
        description = "The terminal view of Kiro: an immutable screen of cells with cursors, marks and pictures, " +
            "drawn crisp in the colors of the theme, which hands keys, pointer and text over to the application."
    }
}

kiroApplication {
    translations {
        packageName = "com.davils.kiro.ui.terminal.texts"
        bundle("terminal")
    }
}

dependencies {
    commonMainApi(project(":kiro-ui:kiro-ui-components"))
    commonMainImplementation(libs.compose.resources)
}
