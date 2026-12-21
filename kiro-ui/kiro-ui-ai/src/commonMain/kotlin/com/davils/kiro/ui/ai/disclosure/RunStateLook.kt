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

package com.davils.kiro.ui.ai.disclosure

import androidx.compose.ui.graphics.Color
import com.davils.kiro.ui.ai.RunState
import com.davils.kiro.ui.ai.texts.AiTexts
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.icons.IconGraphic
import com.davils.kiro.ui.icons.lucide.CircleCheck
import com.davils.kiro.ui.icons.lucide.CircleX
import com.davils.kiro.ui.icons.lucide.Clock
import com.davils.kiro.ui.icons.lucide.Hourglass
import com.davils.kiro.ui.icons.lucide.LoaderCircle
import com.davils.kiro.ui.icons.lucide.Lucide
import kotlin.time.Duration

private const val SPIN_PERIODS: Int = 3

internal class RunStateLook(val label: String, val icon: IconGraphic, val color: Color, val spin: Duration?) {
    companion object {
        fun of(theme: Theme, state: RunState): RunStateLook {
            val texts = AiTexts.runState
            val formats = theme.formats
            val status = theme.colors.status
            return when (state) {
                RunState.Pending -> {
                    RunStateLook(
                        label = texts.pending.text(formats),
                        icon = Lucide.Clock,
                        color = theme.colors.content.subtle,
                        spin = null,
                    )
                }

                RunState.Running -> {
                    RunStateLook(
                        label = texts.running.text(formats),
                        icon = Lucide.LoaderCircle,
                        color = theme.colors.content.default,
                        spin = (theme.motion.durations.long * SPIN_PERIODS).takeUnless { theme.motion.isReduced },
                    )
                }

                RunState.AwaitingApproval -> {
                    RunStateLook(
                        label = texts.awaitingApproval.text(formats),
                        icon = Lucide.Hourglass,
                        color = status.warning.content,
                        spin = null,
                    )
                }

                RunState.Completed -> {
                    RunStateLook(
                        label = texts.completed.text(formats),
                        icon = Lucide.CircleCheck,
                        color = status.success.content,
                        spin = null,
                    )
                }

                RunState.Failed -> {
                    RunStateLook(
                        label = texts.failed.text(formats),
                        icon = Lucide.CircleX,
                        color = status.critical.content,
                        spin = null,
                    )
                }
            }
        }
    }
}
