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

package com.davils.kiro.gallery.page

import com.davils.kiro.gallery.texts.GalleryTexts
import com.davils.kiro.translation.core.message.Message
import com.davils.kiro.ui.icons.IconGraphic
import com.davils.kiro.ui.icons.lucide.AppWindow
import com.davils.kiro.ui.icons.lucide.Bell
import com.davils.kiro.ui.icons.lucide.Bot
import com.davils.kiro.ui.icons.lucide.Compass
import com.davils.kiro.ui.icons.lucide.Disc3
import com.davils.kiro.ui.icons.lucide.Image
import com.davils.kiro.ui.icons.lucide.LayoutDashboard
import com.davils.kiro.ui.icons.lucide.Lucide
import com.davils.kiro.ui.icons.lucide.MessagesSquare
import com.davils.kiro.ui.icons.lucide.PanelsTopLeft
import com.davils.kiro.ui.icons.lucide.Sparkles
import com.davils.kiro.ui.icons.lucide.SquareCode
import com.davils.kiro.ui.icons.lucide.Table
import com.davils.kiro.ui.icons.lucide.TextCursorInput
import com.davils.kiro.ui.icons.lucide.WandSparkles
import com.davils.kiro.ui.icons.lucide.Wrench

internal enum class GalleryCategory(val label: String, val title: Message, val icon: IconGraphic) {
    Layout(label = "Layout", title = GalleryTexts.category.layout, icon = Lucide.LayoutDashboard),
    Forms(label = "Forms", title = GalleryTexts.category.forms, icon = Lucide.TextCursorInput),
    Navigation(label = "Navigation", title = GalleryTexts.category.navigation, icon = Lucide.Compass),
    Overlays(label = "Overlays", title = GalleryTexts.category.overlays, icon = Lucide.PanelsTopLeft),
    Feedback(label = "Feedback", title = GalleryTexts.category.feedback, icon = Lucide.Bell),
    Data(label = "Data display", title = GalleryTexts.category.data, icon = Lucide.Table),
    Conversation(label = "Conversation", title = GalleryTexts.category.conversation, icon = Lucide.MessagesSquare),
    Ai(label = "AI", title = GalleryTexts.category.ai, icon = Lucide.Bot),
    Code(label = "Code", title = GalleryTexts.category.code, icon = Lucide.SquareCode),
    Media(label = "Media", title = GalleryTexts.category.media, icon = Lucide.Image),
    Audio(label = "Audio", title = GalleryTexts.category.audio, icon = Lucide.Disc3),
    Motion(label = "Motion", title = GalleryTexts.category.motion, icon = Lucide.Sparkles),
    Effects(label = "Effects", title = GalleryTexts.category.effects, icon = Lucide.WandSparkles),
    Window(label = "Window", title = GalleryTexts.category.window, icon = Lucide.AppWindow),
    Utilities(label = "Utilities", title = GalleryTexts.category.utilities, icon = Lucide.Wrench),
    ;

    val slug: String get() = slugOf(label)
}
