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

package com.davils.kiro.ui.web.surface.internal

import com.davils.kore.core.annotation.DavilsPlatformBinding
import org.jetbrains.skiko.SkiaLayer
import java.awt.Component
import java.awt.Container
import java.awt.Point
import java.awt.Window
import javax.swing.RootPaneContainer
import javax.swing.SwingUtilities

@DavilsPlatformBinding
internal class AwtPageWindow(private val window: Window?) : PageWindow {
    private val layer: SkiaLayer? get() = window?.let(::layerIn)

    private val origin: Point
        get() {
            val pane = (window as? RootPaneContainer)?.rootPane
            val start = Point(0, 0)
            return layer?.let { drawn -> SwingUtilities.convertPoint(drawn, start, pane ?: window) } ?: start
        }

    override val handle: Long? get() = layer?.run { windowHandle.takeIf { number -> number != 0L } }

    override val scale: Double get() = window?.graphicsConfiguration?.defaultTransform?.scaleX ?: 1.0

    override val left: Double get() = origin.x.toDouble()

    override val top: Double get() = origin.y.toDouble()

    private fun layerIn(component: Component): SkiaLayer? {
        val children = (component as? Container)?.components.orEmpty()
        return component as? SkiaLayer ?: children.firstNotNullOfOrNull(::layerIn)
    }
}
