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
    id("kiro.ui-library")
}

kreate {
    project {
        description = "The motion engine of Kiro: generative, animated art in layered scenes, every value of it themeable, " +
            "with shader layers, power and quality policies, inputs, export and the typewriter."
    }
}

dependencies {
    commonMainApi(project(":kiro-ui:kiro-ui-core"))
}

configurations.matching { configuration -> configuration.name == "jvmUnitTestImplementation" }.configureEach {
    dependencies.add(project.dependencies.create(libs.katalog.files.get()))
}
