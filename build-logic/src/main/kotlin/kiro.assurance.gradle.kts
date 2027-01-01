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

import com.davils.kreate.assurance.ReportFormat
import com.davils.kreate.assurance.Severity
import java.time.Duration

plugins {
    id("kiro.base")
}

val isRoot: Boolean = path == ":"

kreate {
    assurance {
        enabled = true
        runOnCheck = true
        reportOnly = false
        failOn = Severity.UNKNOWN
        minSeverity = Severity.UNKNOWN
        forbidIgnoreOf = setOf(Severity.CRITICAL)
        internalGroups = setOf("com.davils")
        maxAdvisoryAge = Duration.ofDays(1)
        reuseVerdictFor = Duration.ofHours(1)

        ignore("JAVA_AGENT") {
            reason = "The manifest declares the official kotlinx-coroutines debug agent, which Kiro never attaches."
            module = "org.jetbrains.kotlinx:kotlinx-coroutines-core-jvm"
            expires = "2027-05-20"
        }

        ignore("JAVA_AGENT") {
            reason = "The manifest declares the official kotlinx-coroutines debug agent, which Kiro never attaches."
            module = "org.jetbrains.kotlinx:kotlinx-coroutines-core"
            expires = "2027-05-20"
        }

        ignore("RISK_SCORE") {
            reason = "Compose Desktop loads Skiko, opens links in the browser and names the Android XML namespace in " +
                "its vector parser; Kiro draws with it and opens no link of its own."
            module = "org.jetbrains.compose.ui:ui-desktop"
            expires = "2027-05-20"
        }

        ignore("LOW_SCORECARD") {
            reason = "JetBrains' nullability annotations, which kotlinx-coroutines brings along, carry no runtime code."
            module = "org.jetbrains:annotations"
            expires = "2027-05-16"
        }

        baseline {
            maxSeverity = Severity.LOW
            failOnStale = true
        }

        advisories {
            enabled = true
        }

        inspection {
            enabled = true
            failOnRisk = true
        }

        trust {
            enabled = true
            includeBuildscript = true
        }

        confusion {
            enabled = true
            includeBuildscript = true
        }

        dependencyPolicy {
            enabled = true
            forbidDynamicVersions = true
            forbidChangingVersions = true
            requireLocking = true
            requireVerification = true
            allowedRepositoryHosts = setOf(
                "repo.maven.apache.org",
                "plugins.gradle.org",
                "repo.davils.com",
                "dl.google.com",
                "github.com",
                "api.nuget.org",
            )
            checkOutdated = true
            maxMajorBehind = 0
        }

        workspace {
            enabled = true
            alignVersions = true
        }

        aggregate {
            enabled = isRoot
            members = setOf(
                ":",
                ":kiro-platform:kiro-platform-foreign",
                ":kiro-platform:kiro-platform-web",
                ":kiro-platform:kiro-platform-terminal",
                ":kiro-platform:kiro-platform-audio",
                ":kiro-platform:kiro-platform-video",
                ":kiro-ui:kiro-ui-core",
                ":kiro-ui:kiro-ui-icons",
                ":kiro-ui:kiro-ui-components",
                ":kiro-ui:kiro-ui-audio",
                ":kiro-ui:kiro-ui-ai",
                ":kiro-ui:kiro-ui-code",
                ":kiro-ui:kiro-ui-data",
                ":kiro-ui:kiro-ui-media",
                ":kiro-ui:kiro-ui-effects",
                ":kiro-ui:kiro-ui-map",
                ":kiro-ui:kiro-ui-markdown",
                ":kiro-ui:kiro-ui-math",
                ":kiro-ui:kiro-ui-diagram",
                ":kiro-ui:kiro-ui-web",
                ":kiro-ui:kiro-ui-terminal",
                ":kiro-ui:kiro-ui-motion",
                ":kiro-ui:kiro-ui-transfer",
                ":kiro-ui:kiro-ui-window",
                ":kiro-translation:kiro-translation-core",
                ":kiro-translation:kiro-translation-data",
                ":kiro-translation:kiro-translation-compiler",
                ":kiro-application:kiro-application-core",
                ":kiro-application:kiro-application-gradle",
                ":kiro-application:kiro-application-testing",
                ":kiro-application:kiro-application-addon:kiro-application-addon-autostart",
                ":kiro-application:kiro-application-addon:kiro-application-addon-config",
                ":kiro-application:kiro-application-addon:kiro-application-addon-desktop",
                ":kiro-application:kiro-application-addon:kiro-application-addon-filesystem",
                ":kiro-application:kiro-application-addon:kiro-application-addon-instance",
                ":kiro-application:kiro-application-addon:kiro-application-addon-job",
                ":kiro-application:kiro-application-addon:kiro-application-addon-logging",
                ":kiro-application:kiro-application-addon:kiro-application-addon-navigation",
                ":kiro-application:kiro-application-addon:kiro-application-addon-process",
                ":kiro-application:kiro-application-addon:kiro-application-addon-secret",
                ":kiro-application:kiro-application-addon:kiro-application-addon-shortcut",
                ":kiro-application:kiro-application-addon:kiro-application-addon-slf4j",
                ":kiro-application:kiro-application-addon:kiro-application-addon-system",
                ":kiro-application:kiro-application-addon:kiro-application-addon-translation",
                ":kiro-gallery",
            )
        }

        reports {
            formats = ReportFormat.entries.toSet()
            ingestQuality = true
        }
    }
}
