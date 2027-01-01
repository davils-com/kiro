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

package com.davils.kiro.application.addon.desktop.splash

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.painter.Painter
import com.davils.kaddon.core.StartFailure
import com.davils.kaddon.core.addon.Addon
import com.davils.kaddon.core.addon.AddonId
import com.davils.kiro.application.addon.desktop.internal.ControlledSplash
import com.davils.kiro.application.addon.desktop.internal.SplashBehavior
import com.davils.kiro.application.addon.desktop.internal.SplashLook
import com.davils.kiro.application.addon.desktop.internal.SplashTimes
import com.davils.kiro.application.addon.desktop.internal.Step
import com.davils.kiro.application.addon.desktop.texts.DesktopTexts
import com.davils.kiro.application.addon.navigation.ui.StartLook
import com.davils.kiro.application.core.controller.Controller
import com.davils.kiro.translation.core.message.Message
import com.davils.kiro.ui.window.splash.SplashScaling
import com.davils.kiro.ui.window.splash.SplashWindowStyle
import com.davils.kiro.ui.window.splash.centered.CenteredSplash
import com.davils.kiro.ui.window.splash.splashWindowStyle
import com.davils.kore.core.annotation.DavilsDsl
import com.davils.kore.core.dsl.ValidatingBuilder
import kotlin.experimental.ExperimentalTypeInference
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds

/**
 * Describes the splash screen of the addon Desktop: what it says, the steps it names and how it looks.
 *
 * Its progress counts every addon of the application; only the addons with a [step] are named.
 *
 * Not thread-safe: a builder is used only while its block runs.
 *
 * @since 1.0.0
 */
@DavilsDsl
public class SplashBuilder internal constructor() : ValidatingBuilder<SplashConfiguration>() {
    private val steps: MutableList<Step> = mutableListOf()
    private var translatedSubtitle: Message? = null
    private var failure: (StartFailure) -> Message = { _ -> DesktopTexts.splash.failed }
    private var icon: @Composable () -> Painter? = { null }
    private var style: @Composable () -> SplashWindowStyle = { splashWindowStyle() }
    private var content: @Composable (SplashStart) -> Unit = { start ->
        CenteredSplash(splash = start.splash, onClose = start.onClose)
    }

    override val subject: String get() = "splash"

    /**
     * The name of the application, also the title of the window; the name of the identity of the application by
     * default.
     *
     * @since 1.0.0
     */
    public var name: String? = null
        set(value) {
            checkOpen()
            field = value
        }

    /**
     * The version the splash screen shows; the version of the identity of the application by default.
     *
     * @since 1.0.0
     */
    public var version: String? = null
        set(value) {
            checkOpen()
            field = value
        }

    /**
     * A line that describes the application, or `null` for none.
     *
     * @since 1.0.0
     */
    public var subtitle: String? = null
        set(value) {
            checkOpen()
            field = value
        }

    /**
     * The edition of the application, such as `Community`, or `null` for none.
     *
     * @since 1.0.0
     */
    public var edition: String? = null
        set(value) {
            checkOpen()
            field = value
        }

    /**
     * The name of the vendor, or `null` for none.
     *
     * @since 1.0.0
     */
    public var vendor: String? = null
        set(value) {
            checkOpen()
            field = value
        }

    /**
     * The copyright notice, or `null` for none.
     *
     * @since 1.0.0
     */
    public var copyright: String? = null
        set(value) {
            checkOpen()
            field = value
        }

    /**
     * How long the splash screen shows at least, so that it does not flash by when the application starts fast; one
     * second by default.
     *
     * @since 1.0.0
     */
    public var minimumDuration: Duration = 1.seconds
        set(value) {
            checkOpen()
            field = value
        }

    /**
     * How long the splash screen goes on undisturbed once the addons run, before the windows are built behind it; they
     * are built at once by default.
     *
     * Building the first window holds the interface up for a moment. A content that moves sets the time until it is at
     * rest, so that nobody sees it stop.
     *
     * @since 1.0.0
     */
    public var settleDuration: Duration = Duration.ZERO
        set(value) {
            checkOpen()
            field = value
        }

    /**
     * Whether the splash screen stays above the windows of every application while it is open, also while it has no
     * focus; `false` by default. A window manager may ignore it.
     *
     * @since 1.0.0
     */
    public var isAlwaysOnTop: Boolean = false
        set(value) {
            checkOpen()
            field = value
        }

    /**
     * Whether the splash screen grows with the size of the texts and the scale of the interface; it follows both by
     * default. With [SplashScaling.Fixed] it always has the size of its style.
     *
     * @since 1.0.0
     */
    public var scaling: SplashScaling = SplashScaling.Live
        set(value) {
            checkOpen()
            field = value
        }

    /**
     * How the splash screen takes the appearance of the application, which is read while the application starts; it
     * opens at once and follows it by default. With [StartLook.Settled] it opens once the appearance is known and keeps
     * its theme until it closes.
     *
     * @since 1.0.0
     */
    public var look: StartLook = StartLook.Live
        set(value) {
            checkOpen()
            field = value
        }

    /**
     * Describes the application in a line that follows its language; it replaces the plain [subtitle].
     *
     * @param text the translated line.
     * @since 1.0.0
     */
    public fun subtitle(text: Message) {
        checkOpen()
        translatedSubtitle = text
    }

    /**
     * Names the start of [addon] as a step, in the order of the calls. An application that does not install the addon
     * is refused.
     *
     * @param addon the addon.
     * @param label the text of the step.
     * @since 1.0.0
     */
    public fun step(addon: Addon<*, *, *>, label: String) {
        step(addon = addon.id, label = label)
    }

    /**
     * Names the start of [addon] as a step, in the order of the calls. An application that does not install the addon
     * is refused.
     *
     * @param addon the addon.
     * @param label the translated text of the step, which follows the language of the application.
     * @since 1.0.0
     */
    public fun step(addon: Addon<*, *, *>, label: Message) {
        step(addon = addon.id, label = label)
    }

    /**
     * Names the start of the addon with the id [addon] as a step, for an addon whose value is not at hand.
     *
     * @param addon the id of the addon.
     * @param label the text of the step.
     * @since 1.0.0
     */
    public fun step(addon: AddonId, label: String) {
        step(addon = addon, label = Message.of(label))
    }

    /**
     * Names the start of the addon with the id [addon] as a step, for an addon whose value is not at hand.
     *
     * @param addon the id of the addon.
     * @param label the translated text of the step, which follows the language of the application.
     * @since 1.0.0
     */
    public fun step(addon: AddonId, label: Message) {
        checkOpen()
        steps += Step(addon = addon, label = label)
    }

    /**
     * Sets what the splash screen says when the application does not start. By default it says so without a reason,
     * because the reason names parts of the application its user does not know.
     *
     * @param text returns the text.
     * @since 1.0.0
     */
    public fun failure(text: (failure: StartFailure) -> String) {
        checkOpen()
        failure = { cause -> Message.of(text(cause)) }
    }

    /**
     * Sets what the splash screen says when the application does not start. By default it says so without a reason,
     * because the reason names parts of the application its user does not know.
     *
     * @param text returns the translated text, which follows the language of the application.
     * @since 1.0.0
     */
    @JvmName("translatedFailure")
    @OptIn(ExperimentalTypeInference::class)
    @OverloadResolutionByLambdaReturnType
    public fun failure(text: (failure: StartFailure) -> Message) {
        checkOpen()
        failure = text
    }

    /**
     * Sets the icon of the window; the icon of the application by default.
     *
     * @param icon returns the icon, or `null` for that of the application.
     * @since 1.0.0
     */
    public fun icon(icon: @Composable () -> Painter?) {
        checkOpen()
        this.icon = icon
    }

    /**
     * Sets the style of the window, its size among it.
     *
     * @param style returns the style; it reads the theme of the application.
     * @since 1.0.0
     */
    public fun style(style: @Composable () -> SplashWindowStyle) {
        checkOpen()
        this.style = style
    }

    /**
     * Sets what the window shows, such as one of the splash screens of `kiro-ui-window`; a [CenteredSplash] by default.
     *
     * @param content shows the start.
     * @since 1.0.0
     */
    public fun content(content: @Composable (start: SplashStart) -> Unit) {
        checkOpen()
        this.content = content
    }

    /**
     * Sets what the window shows from a controller, replacing content set before.
     *
     * @param C the class of the controller.
     * @param controller creates the controller, once when the splash screen opens; it follows the start through its
     *   context and lives as long as the splash screen.
     * @param content shows the controller.
     * @since 1.0.0
     */
    public fun <C : Controller> content(
        controller: (context: SplashContext) -> C,
        content: @Composable (controller: C) -> Unit,
    ) {
        checkOpen()
        this.content = { start -> ControlledSplash(start = start, factory = controller, content = content) }
    }

    override fun assemble(): SplashConfiguration = SplashConfiguration(
        name = name,
        version = version,
        subtitle = translatedSubtitle ?: subtitle?.let(Message::of),
        edition = edition,
        vendor = vendor,
        copyright = copyright,
        times = SplashTimes(minimum = minimumDuration, settle = settleDuration),
        steps = steps.toList(),
        failure = failure,
        look = SplashLook(
            icon = icon,
            style = style,
            behavior = SplashBehavior(isAlwaysOnTop = isAlwaysOnTop, scaling = scaling, look = look),
            content = content,
        ),
    )
}
