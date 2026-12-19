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

@file:Suppress("UnstableApiUsage")

import com.davils.kiro.gradle.language.GenerateLanguageData
import com.davils.kiro.gradle.language.UpdateLanguageData

plugins {
    id("kiro.jvm-library")
    id("kiro.language-standards")
}

val cldr = configurations.dependencyScope("cldr")

val cldrArchive = configurations.resolvable("cldrArchive") {
    extendsFrom(cldr.get())
}

val generateLanguageData = tasks.register<GenerateLanguageData>("generateLanguageData") {
    archive.from(cldrArchive)
    outputDirectory = layout.buildDirectory.dir("generated/cldr/resources")
}

sourceSets.main {
    resources.srcDir(generateLanguageData)
}

tasks.register<UpdateLanguageData>("updateLanguageData") {
    address = "https://www.iana.org/assignments/language-subtag-registry/language-subtag-registry"
    registry = layout.projectDirectory.file(
        "src/main/resources/com/davils/kiro/translation/data/iana/language-subtag-registry",
    )
}
