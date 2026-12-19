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
        description = "The file system addon of Kiro on Kaddon, which runs the virtual file system of Katalog over the " +
            "storage directories of the operating system or the private file system of the browser and closes it " +
            "after everything else in the shutdown of an application."
    }
}

dependencies {
    commonMainApi(project(":kiro-application:kiro-application-core"))
    commonMainApi(libs.katalog.core)
    jvmMainApi(libs.katalog.local)
    wasmJsMainImplementation(libs.katalog.web)
}

val testConfigurations: Set<String> = setOf("commonUnitTestImplementation", "wasmJsTestImplementation")

configurations.matching { configuration -> configuration.name in testConfigurations }.configureEach {
    dependencies.add(project.dependencies.create(libs.kaddon.testing.get()))
    dependencies.add(project.dependencies.create(libs.knot.testing.get()))
}
