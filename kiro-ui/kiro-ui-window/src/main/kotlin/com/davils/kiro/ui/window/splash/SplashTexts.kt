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

package com.davils.kiro.ui.window.splash

import com.davils.kiro.translation.core.format.Formats
import com.davils.kiro.ui.window.texts.WindowTexts

private class SplashTexts(private val formats: Formats) {
    fun version(version: String): String = WindowTexts.splash.version(version).text(formats)

    fun status(status: SplashStepStatus): String = when (status) {
        SplashStepStatus.Pending -> WindowTexts.status.pending.text(formats)
        SplashStepStatus.Running -> WindowTexts.status.running.text(formats)
        SplashStepStatus.Done -> WindowTexts.status.done.text(formats)
        SplashStepStatus.Failed -> WindowTexts.status.failed.text(formats)
        SplashStepStatus.Skipped -> WindowTexts.status.skipped.text(formats)
    }

    override fun equals(other: Any?): Boolean = other is SplashTexts && formats == other.formats

    override fun hashCode(): Int = formats.hashCode()
}

internal fun splashLabelsOf(formats: Formats): SplashLabels {
    val texts = SplashTexts(formats)
    return SplashLabels(
        starting = WindowTexts.splash.starting.text(formats),
        close = WindowTexts.splash.close.text(formats),
        retry = WindowTexts.splash.retry.text(formats),
        version = texts::version,
        status = texts::status,
    )
}
