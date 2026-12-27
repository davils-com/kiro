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
        description = "The system addon of Kiro on Kaddon, which tells an application what its operating system " +
            "does: sleep and wake, the lock of the screen and the session, the network, jumps of the clock, the time " +
            "zone, the locale and a pending shutdown, with tasks that run before the sleep, inhibitors that keep the " +
            "system awake only as far as a policy allows and a detector that notices what the system did not tell."

        tests {
            suites {
                named("unitTest") {
                    jvmArgs = listOf("--enable-native-access=ALL-UNNAMED")
                }
            }
        }
    }
}

dependencies {
    commonMainApi(project(":kiro-application:kiro-application-core"))
    commonMainApi(project(":kiro-application:kiro-application-addon:kiro-application-addon-config"))
    commonMainApi(project(":kiro-translation:kiro-translation-core"))
    commonMainApi(libs.kotlinx.datetime)
    commonMainImplementation(libs.kore.serialization)
    jvmMainImplementation(project(":kiro-platform:kiro-platform-foreign"))
    jvmMainImplementation(libs.knot.platform)
}

val testConfigurations: Set<String> = setOf("commonUnitTestImplementation", "wasmJsTestImplementation")

configurations.matching { configuration -> configuration.name in testConfigurations }.configureEach {
    dependencies.add(project.dependencies.create(libs.kaddon.testing.get()))
    dependencies.add(project.dependencies.create(libs.knot.testing.get()))
    dependencies.add(project.dependencies.create(libs.kron.testing.get()))
}
