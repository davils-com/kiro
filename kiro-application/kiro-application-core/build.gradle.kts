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
    id("kiro.kotlin-library")
}

kreate {
    project {
        description = "The application framework of Kiro for the desktop and the web: kiro { } with plugins in the " +
            "manner of Ktor, their dependencies, contributions and the pipeline through which every plugin sees " +
            "every other one, the lifecycle, the coordinated shutdown, failure handling and the container of kontext."
    }
}

dependencies {
    commonMainApi(libs.kore.core)
    commonMainApi(libs.kore.kheck)
    commonMainApi(libs.knot.shutdown)
    commonMainApi(libs.knot.failure)
    commonMainApi(libs.konfetti.core)
    commonMainApi(libs.kollect.core)
    commonMainApi(libs.kontext.core)
    commonMainApi(libs.kaddon.core)
    commonMainApi(libs.kotlinx.coroutines.core)
}

val testConfigurations: Set<String> = setOf("commonUnitTestImplementation", "wasmJsTestImplementation")

configurations.matching { configuration -> configuration.name in testConfigurations }.configureEach {
    dependencies.add(project.dependencies.create(libs.kore.testing.get()))
    dependencies.add(project.dependencies.create(libs.konfetti.testing.get()))
    dependencies.add(project.dependencies.create(libs.kontext.testing.get()))
    dependencies.add(project.dependencies.create(libs.kaddon.testing.get()))
}
