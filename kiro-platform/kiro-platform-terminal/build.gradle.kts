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
        description = "A terminal for Kiro without a user interface: it reads the sequences of xterm, the VT520 and " +
            "newer terminals, keeps the screen and the history, and writes keys, the mouse and pasted text. On the " +
            "JVM it starts programs in a pseudo terminal or the pseudo console of Windows and finds the shells of a " +
            "computer."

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
    commonMainImplementation(libs.kompress.deflate)
    jvmMainApi(libs.katalog.core)
    jvmMainImplementation(libs.katalog.local)

    constraints {
        commonMainApi(libs.kotlinx.atomicfu)
    }
}
