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
        description = "The instance addon of Kiro on Kaddon, which keeps an application to one instance per user, " +
            "host and installation: a later start hands its arguments, files and links over a local connection " +
            "that only the same user reaches to the running instance and ends, with every input bounded and checked " +
            "and settings through which an administrator steers it."
    }
}

dependencies {
    commonMainApi(project(":kiro-application:kiro-application-core"))
    commonMainApi(project(":kiro-application:kiro-application-addon:kiro-application-addon-config"))
    commonMainApi(project(":kiro-application:kiro-application-addon:kiro-application-addon-filesystem"))
    jvmMainImplementation(libs.konnect.ipc.server)
    jvmMainImplementation(libs.konnect.ipc.client)
    jvmMainImplementation(project(":kiro-platform:kiro-platform-foreign"))
    jvmMainImplementation(libs.knot.platform)
    jvmMainRuntimeOnly(libs.konnect.ipc.core.windows.x64)
    jvmMainRuntimeOnly(libs.konnect.ipc.core.windows.aarch64)
}

val testConfigurations: Set<String> = setOf("commonUnitTestImplementation", "wasmJsTestImplementation")

configurations.matching { configuration -> configuration.name in testConfigurations }.configureEach {
    dependencies.add(project.dependencies.create(libs.kaddon.testing.get()))
    dependencies.add(project.dependencies.create(libs.knot.testing.get()))
    dependencies.add(project.dependencies.create(libs.kore.testing.get()))
}
