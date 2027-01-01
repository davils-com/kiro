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

package com.davils.kiro.application.addon.desktop.internal

import androidx.compose.runtime.Composable
import androidx.compose.ui.window.ApplicationScope
import com.davils.kaddon.core.HostIdentity
import com.davils.kaddon.core.addon.AddonId
import com.davils.kaddon.core.addon.AddonState
import com.davils.kiro.application.addon.desktop.splash.SplashConfiguration
import com.davils.kiro.application.addon.desktop.splash.SplashStart
import com.davils.kiro.application.addon.navigation.ui.ApplicationStart
import com.davils.kiro.application.addon.navigation.ui.StartLook
import com.davils.kiro.application.addon.navigation.ui.StartScreen
import com.davils.kiro.translation.core.format.Formats
import com.davils.kiro.ui.core.translation.LocalFormats
import com.davils.kiro.ui.window.splash.Splash
import com.davils.kiro.ui.window.splash.SplashStep
import com.davils.kiro.ui.window.splash.SplashStepStatus
import com.davils.kiro.ui.window.splash.SplashWindow
import kotlin.time.Duration

internal class SplashScreen(
    private val splash: SplashConfiguration,
    private val identity: HostIdentity,
) : StartScreen {
    override val minimumDuration: Duration get() = splash.minimumDuration

    override val settleDuration: Duration get() = splash.settleDuration

    override val look: StartLook get() = splash.startLook

    override val addons: Set<AddonId> = splash.steps.map { step -> step.addon }.toSet()

    @Composable
    override fun ApplicationScope.Content(start: ApplicationStart) {
        val shown = splashOf(start = start, formats = LocalFormats.current)
        val look = splash.look
        val content = look.content
        SplashWindow(
            onCloseRequest = start.onClose,
            title = shown.name,
            icon = look.icon(),
            style = look.style(),
            scaling = splash.scaling,
            isAlwaysOnTop = splash.isAlwaysOnTop,
        ) { content(SplashStart(splash = shown, onClose = start.onClose)) }
    }

    fun splashOf(start: ApplicationStart, formats: Formats): Splash {
        val statuses = start.addons.mapValues { (_, state) -> statusOf(state) }
        val begun = statuses.values.count { status -> status == SplashStepStatus.Done }
        return Splash(
            name = splash.name ?: identity.name,
            version = splash.version ?: identity.version.toString(),
            steps = splash.steps.map { step -> stepOf(step = step, status = statuses[step.addon], formats = formats) },
            subtitle = splash.subtitle?.text(formats),
            edition = splash.edition,
            vendor = splash.vendor,
            copyright = splash.copyright,
            failure = start.failure?.let { cause -> splash.failure(cause).text(formats) },
            progress = begun.toFloat() / statuses.size.coerceAtLeast(1),
        )
    }

    private fun stepOf(step: Step, status: SplashStepStatus?, formats: Formats): SplashStep = SplashStep(
        id = step.addon.value,
        label = step.label.text(formats),
        status = status ?: SplashStepStatus.Skipped,
    )

    private fun statusOf(state: AddonState): SplashStepStatus = when (state) {
        AddonState.Installed -> SplashStepStatus.Pending
        AddonState.Starting -> SplashStepStatus.Running
        AddonState.Failed -> SplashStepStatus.Failed
        AddonState.Running, AddonState.Stopping, AddonState.Stopped, AddonState.Unloaded -> SplashStepStatus.Done
    }
}
