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
    id("kiro.jvm-serialization-library")
}

kreate {
    project {
        description = "The autostart addon of Kiro on Kaddon, which starts a desktop application at the login of " +
            "the user when the user wishes it and an administrator allows it: a login item or a launch agent on " +
            "macOS, the Run key of the registry on Windows, an XDG autostart entry or the background portal of " +
            "Flatpak on Linux, reconciled at every start and every change of the settings."
    }
}

dependencies {
    api(project(":kiro-application:kiro-application-core"))
    api(project(":kiro-application:kiro-application-addon:kiro-application-addon-config"))
    api(project(":kiro-application:kiro-application-addon:kiro-application-addon-filesystem"))
    implementation(project(":kiro-application:kiro-application-addon:kiro-application-addon-instance"))
    implementation(project(":kiro-platform:kiro-platform-foreign"))
    implementation(libs.knot.platform)
    implementation(libs.kore.kheck)
}

configurations.matching { configuration -> configuration.name == "unitTestImplementation" }.configureEach {
    dependencies.add(project.dependencies.create(libs.kaddon.testing.get()))
    dependencies.add(project.dependencies.create(libs.knot.testing.get()))
}
