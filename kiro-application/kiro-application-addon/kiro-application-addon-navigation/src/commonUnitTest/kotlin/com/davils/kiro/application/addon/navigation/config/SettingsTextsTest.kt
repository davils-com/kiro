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

package com.davils.kiro.application.addon.navigation.config

import com.davils.kaml.serialization.YamlFormat
import com.davils.kaml.serialization.yamlFormat
import com.davils.kiro.application.addon.navigation.workspace.WorkspaceRecord
import com.davils.kiro.application.addon.navigation.workspace.internal.record.AreaRecord
import com.davils.kiro.application.addon.navigation.workspace.internal.record.EdgeRecord
import com.davils.kiro.application.addon.navigation.workspace.internal.record.PanelRecord
import com.davils.kiro.application.addon.navigation.workspace.internal.record.PlaceRecord
import com.davils.kiro.application.addon.navigation.workspace.internal.record.SplitRecord
import com.davils.kiro.application.addon.navigation.workspace.internal.record.ViewRecord
import com.davils.kiro.application.addon.navigation.workspace.internal.record.WindowRecord
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe
import kotlinx.serialization.KSerializer

private const val LARGE: Float = 1.5f

private const val VIEW: String = "#1"

private const val LINK: String = "/servers/3"

private val formats: List<YamlFormat> = listOf(yamlFormat {}, yamlFormat { isDefaultEncoded = false })

private fun <T : Any> shouldSurvive(serializer: KSerializer<T>, values: List<T>) {
    values.forEach { value ->
        formats.forEach { format ->
            val text = format.encodeToString(serializer, value)
            format.decodeFromString(serializer, text) shouldBe value
        }
    }
    values.distinct() shouldBe values
}

private val group: AreaRecord = AreaRecord(views = listOf(VIEW), active = VIEW)

private val split: AreaRecord = AreaRecord(split = SplitRecord.Vertical, shares = listOf(1, 1))

private val place: PlaceRecord = PlaceRecord(x = 1, y = 2, width = 1, height = 2)

private val workspace: WorkspaceRecord = WorkspaceRecord(
    views = listOf(ViewRecord(id = VIEW, name = "Report", links = listOf(LINK)), ViewRecord(id = "log")),
    homes = mapOf("log" to EdgeRecord.Bottom),
    edges = mapOf(EdgeRecord.End to 2),
    panels = listOf(PanelRecord(view = "log", edge = EdgeRecord.Bottom)),
    main = listOf(split, group, group),
    windows = listOf(WindowRecord(place = place, areas = listOf(group)), WindowRecord(areas = listOf(group))),
)

private val appearances: List<AppearanceSettings> = listOf(
    AppearanceSettings(),
    AppearanceSettings(mode = AppearanceSettings.Mode.Dark),
    AppearanceSettings(textScale = LARGE),
    AppearanceSettings(interfaceScale = LARGE),
    AppearanceSettings(contrast = AppearanceSettings.Contrast.High),
    AppearanceSettings(motion = AppearanceSettings.Motion.Reduced),
    AppearanceSettings(lightTheme = "day"),
    AppearanceSettings(darkTheme = "night"),
    AppearanceSettings(areOwnThemesAllowed = false),
)

private val themes: List<ThemeSettings> = listOf(
    ThemeSettings(),
    ThemeSettings(name = "Night"),
    ThemeSettings(mode = ThemeSettings.Mode.Light),
    ThemeSettings(colors = mapOf("accent" to "#b4befe")),
    ThemeSettings(roles = mapOf("fill.hover" to "#313244")),
    ThemeSettings(terminal = mapOf("cursor" to "#f5e0dc")),
)

class SettingsTextsTest : FunSpec({
    context("what the navigation keeps") {
        test("is the same after it was a text, with and without its defaults") {
            shouldSurvive(AppearanceSettings.serializer(), appearances)
            shouldSurvive(ThemeSettings.serializer(), themes)
            shouldSurvive(WorkspaceRecord.serializer(), listOf(WorkspaceRecord.EMPTY, workspace))
        }

        test("is another one as soon as one value differs") {
            appearances.drop(1).forEach { settings -> settings shouldNotBe AppearanceSettings() }
            themes.drop(1).forEach { settings -> settings shouldNotBe ThemeSettings() }
        }
    }
})
