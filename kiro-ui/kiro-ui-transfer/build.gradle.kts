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
        description = "The transfer of content between an application and its surroundings: one model for texts, links, " +
            "images, files and objects of the application, the clipboard, drag and drop, and the file dialog."
    }
}

dependencies {
    commonMainApi(libs.kore.core)
    commonMainApi(libs.bundles.compose)
    jvmMainImplementation(libs.katalog.files)
    jvmMainImplementation(project(":kiro-platform:kiro-platform-foreign"))

    constraints {
        commonMainApi(libs.kotlinx.atomicfu)
        commonMainApi(libs.kotlinx.serialization.core)
        jvmMainApi(libs.jbr.api)
    }
}
