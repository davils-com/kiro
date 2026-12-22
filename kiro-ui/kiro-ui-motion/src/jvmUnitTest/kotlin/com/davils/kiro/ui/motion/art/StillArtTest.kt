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

package com.davils.kiro.ui.motion.art

import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.motion.art.field.ContourArt
import com.davils.kiro.ui.motion.art.field.HalftoneArt
import com.davils.kiro.ui.motion.art.field.LowPolyArt
import com.davils.kiro.ui.motion.art.field.RidgeArt
import com.davils.kiro.ui.motion.art.field.VoronoiArt
import com.davils.kiro.ui.motion.art.field.defaultContourArtStyle
import com.davils.kiro.ui.motion.art.field.defaultHalftoneArtStyle
import com.davils.kiro.ui.motion.art.field.defaultLowPolyArtStyle
import com.davils.kiro.ui.motion.art.field.defaultRidgeArtStyle
import com.davils.kiro.ui.motion.art.field.defaultVoronoiArtStyle
import com.davils.kiro.ui.motion.art.gradient.GradientArt
import com.davils.kiro.ui.motion.art.gradient.defaultGradientArtStyle
import com.davils.kiro.ui.motion.art.particle.BokehArt
import com.davils.kiro.ui.motion.art.particle.FlowFieldArt
import com.davils.kiro.ui.motion.art.particle.MeteorsArt
import com.davils.kiro.ui.motion.art.particle.ParticlesArt
import com.davils.kiro.ui.motion.art.particle.StarfieldArt
import com.davils.kiro.ui.motion.art.particle.defaultBokehArtStyle
import com.davils.kiro.ui.motion.art.particle.defaultFlowFieldArtStyle
import com.davils.kiro.ui.motion.art.particle.defaultMeteorsArtStyle
import com.davils.kiro.ui.motion.art.particle.defaultParticlesArtStyle
import com.davils.kiro.ui.motion.art.particle.defaultStarfieldArtStyle
import com.davils.kiro.ui.motion.fixture.Render
import com.davils.kiro.ui.motion.fixture.later
import com.davils.kiro.ui.motion.fixture.print
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import kotlin.time.Duration

private val theme: Theme = Theme.light()
private val never: Duration = Duration.INFINITE
private val still: List<Art> = listOf(
    ContourArt(defaultContourArtStyle(theme).copy(period = never)),
    HalftoneArt(defaultHalftoneArtStyle(theme).copy(period = never, wanderPeriod = never)),
    LowPolyArt(defaultLowPolyArtStyle(theme).copy(driftPeriod = never, lightPeriod = never)),
    RidgeArt(defaultRidgeArtStyle(theme).copy(period = never, evolution = never)),
    VoronoiArt(defaultVoronoiArtStyle(theme).copy(period = never)),
    GradientArt(defaultGradientArtStyle(theme).copy(rotation = never, orbitPeriod = never)),
    BokehArt(defaultBokehArtStyle(theme).copy(period = never, breathePeriod = never)),
    FlowFieldArt(defaultFlowFieldArtStyle(theme).copy(evolution = never, life = never)),
    MeteorsArt(defaultMeteorsArtStyle(theme).copy(period = never)),
    ParticlesArt(defaultParticlesArtStyle(theme).copy(period = never, twinklePeriod = never)),
    StarfieldArt(defaultStarfieldArtStyle(theme).copy(period = never)),
)

class StillArtTest : FunSpec({
    still.forEach { art ->
        val name = art::class.simpleName.orEmpty()
        test("$name is static when none of its periods ends") {
            art.isStatic shouldBe true
            art.print(Render(time = later)) shouldBe art.print()
        }
    }

    test("draws no meteor and no light when none is asked for") {
        val stars = defaultMeteorsArtStyle(theme).copy(count = 0)
        val lights = defaultBokehArtStyle(theme).copy(count = 0)

        MeteorsArt(stars).print(Render(time = later)) shouldBe MeteorsArt(stars).print()
        BokehArt(lights).print(Render(time = later)) shouldBe BokehArt(lights).print()
    }
})
