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

import com.davils.kiro.gradle.glyph.GenerateGlyphs

plugins {
    id("kiro.ui-library")
}

val generateGlyphs = tasks.register<GenerateGlyphs>("generateGlyphs") {
    description = "Generates the outlines and the measures of the glyphs of formulas from the pinned math font."
    val source = layout.projectDirectory.dir("src/commonMain/font")
    font = source.file("STIXTwoMath-Regular.otf")
    characters = source.file("characters.txt")
    packageName = "com.davils.kiro.ui.math.glyphs"
    release = "STIX Two Math 2.13 b171"
    outputDirectory = layout.buildDirectory.dir("generated/glyphs/kotlin")
}

kotlin {
    sourceSets.named("commonMain") {
        kotlin.srcDir(generateGlyphs)
    }
}
