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

package com.davils.kiro.ui.core.motion

import androidx.compose.animation.core.SnapSpec
import androidx.compose.animation.core.SpringSpec
import androidx.compose.animation.core.TweenSpec
import com.davils.kiro.ui.core.Theme
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf
import kotlin.time.Duration.Companion.seconds

private val light: Theme = Theme.light()
private val still: Theme = light.copy(motion = light.motion.copy(isReduced = true))

class MotionSpecsTest : FunSpec({
    test("a tween takes its time and the standard curve of the theme") {
        val spec = light.tweenOf<Float>(duration = 2.seconds).shouldBeInstanceOf<TweenSpec<Float>>()
        spec.durationMillis shouldBe millisOf(2.seconds)
        spec.easing shouldBe light.motion.easings.standard
    }

    test("a spring follows its token") {
        val token = light.motion.springs.spatial
        val spec = light.springOf<Float>(token).shouldBeInstanceOf<SpringSpec<Float>>()
        spec.dampingRatio shouldBe token.dampingRatio
        spec.stiffness shouldBe token.stiffness
    }

    test("the transitions of a size and of a color take their durations from the theme") {
        val size = light.sizeTransition<Float>().shouldBeInstanceOf<TweenSpec<Float>>()
        val fade = light.fadeTransition<Float>().shouldBeInstanceOf<TweenSpec<Float>>()
        size.durationMillis shouldBe millisOf(light.motion.durations.medium)
        fade.durationMillis shouldBe millisOf(light.motion.durations.short)
    }

    test("everything jumps to its end when motion is reduced") {
        still.tweenOf<Float>(duration = 2.seconds).shouldBeInstanceOf<SnapSpec<Float>>()
        still.springOf<Float>(still.motion.springs.spatial).shouldBeInstanceOf<SnapSpec<Float>>()
    }
})
