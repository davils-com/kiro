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
        description = "The Logging addon of Kiro, which runs the engine of kheck behind every logger of an application, " +
            "takes its settings from a text of the addon Config and closes last in the shutdown."
    }
}

dependencies {
    commonMainApi(project(":kiro-application:kiro-application-core"))
    commonMainApi(project(":kiro-application:kiro-application-addon:kiro-application-addon-config"))
    commonMainApi(libs.kheck.core)
    commonMainApi(libs.kheck.konfig)
}

val testConfigurations: Set<String> = setOf("commonUnitTestImplementation", "wasmJsTestImplementation")

configurations.matching { configuration -> configuration.name in testConfigurations }.configureEach {
    dependencies.add(project.dependencies.create(libs.kheck.testing.get()))
    dependencies.add(project.dependencies.create(libs.kaddon.testing.get()))
    dependencies.add(project.dependencies.create(libs.knot.testing.get()))
}
