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
        description = "The configuration addon of Kiro on Kaddon, which keeps the configurations of an application with " +
            "konfig: the defaults, the shared defaults, the text of the user, profiles, the environment and the " +
            "policy of an administrator, live while the application runs, and its crash reports."
    }
}

dependencies {
    commonMainApi(project(":kiro-application:kiro-application-core"))
    commonMainApi(project(":kiro-application:kiro-application-addon:kiro-application-addon-filesystem"))
    commonMainApi(libs.konfig.store)

    constraints {
        commonMainApi(libs.kaml.core)
        commonMainApi(libs.katalog.local)
        commonMainApi(libs.katalog.web)
    }
}

val testConfigurations: Set<String> = setOf("commonUnitTestImplementation", "wasmJsTestImplementation")

configurations.matching { configuration -> configuration.name in testConfigurations }.configureEach {
    dependencies.add(project.dependencies.create(libs.kaddon.testing.get()))
    dependencies.add(project.dependencies.create(libs.knot.testing.get()))
}
