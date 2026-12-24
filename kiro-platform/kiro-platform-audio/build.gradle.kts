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
        description = "The sound of Kiro without a user interface: decoders for WAV, AIFF, FLAC, MP3 and Ogg Vorbis " +
            "in Kotlin and for more through the codecs of the operating system, conversion to WAV, playback with a " +
            "queue, effects, analysis for visualizers and tags."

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
    commonMainApi(libs.katalog.core)
    commonMainApi(libs.kotlinx.coroutines.core)
    jvmMainApi(libs.katalog.files)
    jvmMainImplementation(project(":kiro-platform:kiro-platform-foreign"))

    constraints {
        commonMainApi(libs.kotlinx.atomicfu)
    }
}
