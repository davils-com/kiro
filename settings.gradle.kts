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

@file:Suppress("UnstableApiUsage")

pluginManagement {
    includeBuild("build-logic")

    repositories {
        val davilsReleases = maven("https://repo.davils.com/releases") {
            name = "DavilsReleases"
            mavenContent {
                releasesOnly()
            }
        }

        val davilsSnapshots = maven("https://repo.davils.com/snapshots") {
            name = "DavilsSnapshots"
            mavenContent {
                snapshotsOnly()
            }
        }

        exclusiveContent {
            forRepositories(davilsReleases, davilsSnapshots)

            filter {
                includeGroupAndSubgroups("com.davils")
            }
        }

        exclusiveContent {
            forRepository {
                gradlePluginPortal()
            }

            filter {
                includeModule("org.jetbrains.kotlinx", "kotlinx-benchmark-plugin")
                includeModule("io.kotest", "kotest-framework-plugin-gradle")
            }
        }

        mavenCentral()
    }
}

plugins {
    id("com.davils.kreate.settings") version "5.12.2"
}

pluginManagement.repositories {
    kreateSettings.localRepository(this)
}

dependencyResolutionManagement {
    repositoriesMode = RepositoriesMode.FAIL_ON_PROJECT_REPOS

    repositories {
        val davilsReleases = maven("https://repo.davils.com/releases") {
            name = "DavilsReleases"
            mavenContent {
                releasesOnly()
            }
        }

        val davilsSnapshots = maven("https://repo.davils.com/snapshots") {
            name = "DavilsSnapshots"
            mavenContent {
                snapshotsOnly()
            }
        }

        val kreateLocal = kreateSettings.localRepository(this)

        exclusiveContent {
            forRepositories(*listOfNotNull(davilsReleases, davilsSnapshots, kreateLocal).toTypedArray())

            filter {
                includeGroupAndSubgroups("com.davils")
            }
        }

        exclusiveContent {
            forRepository {
                ivy("https://nodejs.org/dist") {
                    name = "Node.js"
                    patternLayout {
                        artifact("v[revision]/[artifact](-v[revision]-[classifier]).[ext]")
                    }
                    metadataSources {
                        artifact()
                    }
                }
            }

            filter {
                includeModule("org.nodejs", "node")
            }
        }

        exclusiveContent {
            forRepository {
                ivy("https://github.com/yarnpkg/yarn/releases/download") {
                    name = "Yarn"
                    patternLayout {
                        artifact("v[revision]/[artifact](-v[revision]).[ext]")
                    }
                    metadataSources {
                        artifact()
                    }
                }
            }

            filter {
                includeModule("com.yarnpkg", "yarn")
            }
        }

        exclusiveContent {
            forRepository {
                ivy("https://github.com/WebAssembly/binaryen/releases/download") {
                    name = "Binaryen"
                    patternLayout {
                        artifact("version_[revision]/[artifact]-version_[revision]-[classifier].[ext]")
                    }
                    metadataSources {
                        artifact()
                    }
                }
            }

            filter {
                includeModule("com.github.webassembly", "binaryen")
            }
        }

        exclusiveContent {
            forRepository {
                google()
            }

            filter {
                includeGroupAndSubgroups("androidx")
            }
        }

        exclusiveContent {
            forRepository {
                ivy("https://github.com/lucide-icons/lucide/releases/download") {
                    name = "Lucide"
                    patternLayout {
                        artifact("[revision]/[artifact]-[revision].[ext]")
                    }
                    metadataSources {
                        artifact()
                    }
                }
            }

            filter {
                includeModule("lucide-icons", "lucide-icons")
            }
        }

        exclusiveContent {
            forRepository {
                ivy("https://github.com/unicode-org/cldr-json/releases/download") {
                    name = "CLDR"
                    patternLayout {
                        artifact("[revision]/cldr-[revision]-json-full.[ext]")
                    }
                    metadataSources {
                        artifact()
                    }
                }
            }

            filter {
                includeModule("unicode-org", "cldr-json")
            }
        }

        exclusiveContent {
            forRepository {
                ivy("https://api.nuget.org/v3-flatcontainer") {
                    name = "NuGet"
                    patternLayout {
                        artifact("[artifact]/[revision]/[artifact].[revision].[ext]")
                    }
                    metadataSources {
                        artifact()
                    }
                }
            }

            filter {
                includeModule("microsoft", "microsoft.web.webview2")
            }
        }

        mavenCentral()
    }
}

rootProject.name = "kiro"

include(":kiro-platform:kiro-platform-foreign")
include(":kiro-platform:kiro-platform-web")
include(":kiro-platform:kiro-platform-terminal")
include(":kiro-platform:kiro-platform-audio")
include(":kiro-platform:kiro-platform-video")
include(":kiro-ui:kiro-ui-core")
include(":kiro-ui:kiro-ui-icons")
include(":kiro-ui:kiro-ui-components")
include(":kiro-ui:kiro-ui-audio")
include(":kiro-ui:kiro-ui-motion")
include(":kiro-ui:kiro-ui-ai")
include(":kiro-ui:kiro-ui-code")
include(":kiro-ui:kiro-ui-data")
include(":kiro-ui:kiro-ui-media")
include(":kiro-ui:kiro-ui-effects")
include(":kiro-ui:kiro-ui-map")
include(":kiro-ui:kiro-ui-markdown")
include(":kiro-ui:kiro-ui-math")
include(":kiro-ui:kiro-ui-diagram")
include(":kiro-ui:kiro-ui-web")
include(":kiro-ui:kiro-ui-terminal")
include(":kiro-ui:kiro-ui-transfer")
include(":kiro-ui:kiro-ui-window")
include(":kiro-translation:kiro-translation-core")
include(":kiro-translation:kiro-translation-data")
include(":kiro-translation:kiro-translation-compiler")
include(":kiro-application:kiro-application-core")
include(":kiro-application:kiro-application-gradle")
include(":kiro-application:kiro-application-testing")
include(":kiro-application:kiro-application-addon:kiro-application-addon-autostart")
include(":kiro-application:kiro-application-addon:kiro-application-addon-config")
include(":kiro-application:kiro-application-addon:kiro-application-addon-desktop")
include(":kiro-application:kiro-application-addon:kiro-application-addon-filesystem")
include(":kiro-application:kiro-application-addon:kiro-application-addon-instance")
include(":kiro-application:kiro-application-addon:kiro-application-addon-job")
include(":kiro-application:kiro-application-addon:kiro-application-addon-logging")
include(":kiro-application:kiro-application-addon:kiro-application-addon-navigation")
include(":kiro-application:kiro-application-addon:kiro-application-addon-process")
include(":kiro-application:kiro-application-addon:kiro-application-addon-secret")
include(":kiro-application:kiro-application-addon:kiro-application-addon-shortcut")
include(":kiro-application:kiro-application-addon:kiro-application-addon-slf4j")
include(":kiro-application:kiro-application-addon:kiro-application-addon-system")
include(":kiro-application:kiro-application-addon:kiro-application-addon-translation")
include(":kiro-gallery")
