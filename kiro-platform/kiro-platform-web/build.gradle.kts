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
    id("kiro.webview2")
}

kreate {
    project {
        description = "Web pages for Kiro without a user interface: the web engine of the operating system behind one " +
            "interface, with a policy that denies by default, messages between a page and the application and pages " +
            "of the application itself."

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
    commonMainApi(libs.kore.core)
    commonMainApi(libs.kotlinx.coroutines.core)
    commonMainApi(libs.kotlinx.io.bytestring)
    jvmMainImplementation(project(":kiro-platform:kiro-platform-foreign"))
    webview2(libs.webview2) {
        artifact {
            name = "microsoft.web.webview2"
            type = "nupkg"
            extension = "nupkg"
        }
    }

    constraints {
        commonMainApi(libs.kotlinx.atomicfu)
    }
}
