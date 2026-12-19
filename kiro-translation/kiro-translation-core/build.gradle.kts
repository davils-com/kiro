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
        description = "The languages and messages of Kiro: language tags, the negotiation of a language, messages as " +
            "values and the formats of CLDR, without a user interface."
    }
}

dependencies {
    commonMainApi(libs.kore.core)
    commonMainApi(libs.kotlinx.datetime)

    constraints {
        commonMainApi(libs.kotlinx.atomicfu)
        commonMainApi(libs.kotlinx.serialization.core)
    }
}

configurations.matching { configuration -> configuration.name == "jvmUnitTestImplementation" }.configureEach {
    dependencies.add(project.dependencies.create(project(":kiro-translation:kiro-translation-data")))
    dependencies.add(project.dependencies.create(libs.icu4j.get()))
}
