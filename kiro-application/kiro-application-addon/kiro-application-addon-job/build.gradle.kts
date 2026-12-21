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
    id("kiro.serialization-library")
}

kreate {
    project {
        description = "The jobs addon of Kiro on Kaddon, which runs the recurring, delayed and one-time jobs of an " +
            "application with kron: cron expressions, intervals, overlap and misfire policies and bounded timeouts, " +
            "persistent jobs in one instance of the application at a time behind a lock of the file system, and " +
            "settings through which an administrator enables, disables and reschedules them."
    }
}

dependencies {
    commonMainApi(project(":kiro-application:kiro-application-core"))
    commonMainApi(project(":kiro-application:kiro-application-addon:kiro-application-addon-config"))
    commonMainApi(project(":kiro-application:kiro-application-addon:kiro-application-addon-filesystem"))
    commonMainApi(libs.kron.core)
    commonMainImplementation(project(":kiro-application:kiro-application-addon:kiro-application-addon-system"))
    commonMainImplementation(libs.kron.kaml)
    commonMainImplementation(libs.kore.serialization)
}

val testConfigurations: Set<String> = setOf("commonUnitTestImplementation", "wasmJsTestImplementation")

configurations.matching { configuration -> configuration.name in testConfigurations }.configureEach {
    dependencies.add(project.dependencies.create(libs.kaddon.testing.get()))
    dependencies.add(project.dependencies.create(libs.knot.testing.get()))
    dependencies.add(project.dependencies.create(libs.kron.testing.get()))
    dependencies.add(project.dependencies.create(libs.kore.testing.get()))
}
