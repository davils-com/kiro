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
    id("kiro.jvm-library")
}

kreate {
    project {
        description = "The translation compiler of Kiro: reads translations from YAML, checks them and writes them as " +
            "typed Kotlin."
    }
}

dependencies {
    implementation(project(":kiro-translation:kiro-translation-core"))
    implementation(project(":kiro-translation:kiro-translation-data"))
    implementation(libs.kaml.core)
    implementation(libs.katalog.files)
    implementation(libs.kotlinx.serialization.json)
}

sourceSets.matching { set -> set.name == "unitTest" }.configureEach {
    resources.srcDir(rootProject.layout.projectDirectory.dir("kiro-translation/kiro-translation-data/src/messageformat/resources"))
}
