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
    id("kiro.ui-serialization-library")
}

kreate {
    project {
        description = "Test support for applications of Kiro: an application that leaves the process alone, a test host with the navigation, recording page and " +
            "window routers, scripted guards, a fake window platform, a snapshot store in memory and a fake window " +
            "handle that renders a shell without a router, a keychain in memory and a scripted question for a passphrase."
    }
}

dependencies {
    commonMainApi(project(":kiro-application:kiro-application-core"))
    commonMainApi(project(":kiro-application:kiro-application-addon:kiro-application-addon-navigation"))
    commonMainApi(project(":kiro-application:kiro-application-addon:kiro-application-addon-secret"))
    commonMainApi(libs.kaddon.testing)
    jvmMainApi(libs.konfig.testing)
}

val configurableAddons: List<String> = listOf("autostart", "instance", "job", "logging", "system", "translation")

configurations.matching { configuration -> configuration.name == "jvmUnitTestImplementation" }.configureEach {
    configurableAddons.forEach { name ->
        val addon = project(":kiro-application:kiro-application-addon:kiro-application-addon-$name")
        dependencies.add(project.dependencies.create(addon))
    }
}
