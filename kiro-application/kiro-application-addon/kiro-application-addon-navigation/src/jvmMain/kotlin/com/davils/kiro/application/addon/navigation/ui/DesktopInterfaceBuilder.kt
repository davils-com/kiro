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

package com.davils.kiro.application.addon.navigation.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.DpSize
import com.davils.katalog.files.FilePath
import com.davils.kiro.application.addon.navigation.host.WindowMenuBar
import com.davils.kiro.application.addon.navigation.host.WindowRecovery
import com.davils.kiro.application.addon.navigation.host.internal.MOST_REBUILDS
import com.davils.kiro.application.addon.navigation.link.LinkResult
import com.davils.kiro.application.addon.navigation.link.LinkTarget
import com.davils.kiro.application.addon.navigation.menu.MenuKey
import com.davils.kiro.application.addon.navigation.ui.internal.FrameSettings
import com.davils.kiro.application.addon.navigation.ui.internal.MenuActions
import com.davils.kiro.application.addon.navigation.widget.IconResolver
import com.davils.kiro.application.addon.navigation.widget.MenuBarStyle
import com.davils.kiro.application.addon.navigation.widget.menuBarStyle
import com.davils.kiro.application.addon.navigation.window.WindowHandle
import com.davils.kiro.ui.components.menubar.DesktopPlatform
import com.davils.kiro.ui.components.menubar.MenubarOptions
import com.davils.kiro.ui.components.menubar.MenubarVariant
import com.davils.kiro.ui.window.ChromeWindowState
import com.davils.kiro.ui.window.ChromeWindowStyle
import com.davils.kiro.ui.window.WindowOptions
import com.davils.kiro.ui.window.rememberChromeWindowState
import com.davils.kiro.ui.window.screen.ScreenApi
import com.davils.kiro.ui.window.titlebar.WindowTitle
import com.davils.kiro.ui.window.titlebar.WindowTitleBarScope
import com.davils.kore.core.annotation.DavilsDsl
import com.davils.kore.core.dsl.ValidatingBuilder

/**
 * Describes the windows and the application menu of an application on the desktop. Every value has a default, which is
 * that of the composables `Windows` and `ApplicationMenu`.
 *
 * Quit in the application menu closes every window through the leave guards of its entries and then shuts the
 * application down; the application keeps running when a guard refuses. Once the shutdown ended, the request of the
 * operating system is confirmed, which ends the process, so code after `run()` is not reached then. Work that must
 * always happen belongs into a task of the shutdown. What a callback throws is reported to the failure handler of the
 * application and never reaches the operating system.
 *
 * Not thread-safe: a builder is used only while its block runs.
 *
 * @since 1.0.0
 */
@DavilsDsl
public class DesktopInterfaceBuilder internal constructor() : ValidatingBuilder<DesktopInterfaceConfiguration>() {
    private var style: (@Composable () -> ChromeWindowStyle)? = null
    private var options: @Composable (WindowHandle) -> WindowOptions = { _ -> WindowOptions() }
    private var state: @Composable (WindowHandle) -> ChromeWindowState = { _ -> rememberChromeWindowState() }
    private var titleBar: WindowTitleBarScope.(DesktopSession, WindowHandle, String) -> Unit = { _, _, text ->
        center { WindowTitle(text) }
    }
    private var menuBar: WindowMenuBar? = null
    private var rebuilds: Int = MOST_REBUILDS
    private var onFailure: (WindowHandle, Throwable) -> WindowRecovery = { _, _ -> WindowRecovery.Fail }
    private var about: (suspend DesktopSession.() -> Unit)? = null
    private var settings: (suspend DesktopSession.() -> Unit)? = null
    private var openFiles: (suspend DesktopSession.(List<FilePath>) -> Unit)? = null
    private var linkTarget: LinkTarget = LinkTarget.Focused
    private var onLink: suspend DesktopSession.(LinkResult) -> Unit = { _ -> }

    override val subject: String get() = "desktop"

    /**
     * The name of the application, as macOS shows it in its menu and in the dock; the name of the identity of the
     * application by default.
     *
     * @since 1.0.0
     */
    public var name: String? = null
        set(value) {
            checkOpen()
            field = value
        }

    /**
     * The operating system whose windows the windows resemble; the one the application runs on by default.
     *
     * @since 1.0.0
     */
    public var platform: DesktopPlatform = DesktopPlatform.current()
        set(value) {
            checkOpen()
            field = value
        }

    /**
     * The screens a window that was restored from a snapshot is kept on.
     *
     * @since 1.0.0
     */
    public var screens: ScreenApi = ScreenApi.System
        set(value) {
            checkOpen()
            field = value
        }

    /**
     * The size of a restored window that must lie on a screen for it to open where it was; the minimum size of the
     * style by default.
     *
     * @since 1.0.0
     */
    public var minimumVisible: DpSize? = null
        set(value) {
            checkOpen()
            field = value
        }

    /**
     * Sets the style of the frame of every window.
     *
     * @param style returns the style; it reads the theme of the application.
     * @since 1.0.0
     */
    public fun style(style: @Composable () -> ChromeWindowStyle) {
        checkOpen()
        this.style = style
    }

    /**
     * Sets the icon, the visibility and the keyboard handlers of a window.
     *
     * @param options returns the options of a window.
     * @since 1.0.0
     */
    public fun options(options: @Composable (window: WindowHandle) -> WindowOptions) {
        checkOpen()
        this.options = options
    }

    /**
     * Sets the position, the size, the placement and the focus a window first shows with, unless it was restored from a
     * snapshot.
     *
     * @param state returns the remembered state of a window.
     * @since 1.0.0
     */
    public fun state(state: @Composable (window: WindowHandle) -> ChromeWindowState) {
        checkOpen()
        this.state = state
    }

    /**
     * Fills the slots of the title bar of a window; its title in the center by default.
     *
     * @param titleBar fills the slots, with the session, the window and its title.
     * @since 1.0.0
     */
    public fun titleBar(
        titleBar: WindowTitleBarScope.(session: DesktopSession, window: WindowHandle, title: String) -> Unit,
    ) {
        checkOpen()
        this.titleBar = titleBar
    }

    /**
     * Shows the menu of [key] as the menu bar of the application, as [WindowMenuBar] describes it: in the menu bar of
     * the system on macOS and in the title bar of the chosen windows elsewhere.
     *
     * @param key the key of the menu whose groups are the menus of the bar.
     * @param options how the bar behaves where it is drawn.
     * @param icons turns the icon keys of the entries into graphics.
     * @param style returns the look of the bar where it is drawn; it reads the theme of the application.
     * @param isShown whether the bar is drawn in the title bar of a window; not asked on macOS.
     * @since 1.0.0
     */
    public fun menuBar(
        key: MenuKey,
        options: MenubarOptions = WindowMenuBar.Options,
        icons: IconResolver = IconResolver.Lucide,
        style: @Composable () -> MenuBarStyle = { menuBarStyle(MenubarVariant.Plain) },
        isShown: (window: WindowHandle) -> Boolean = { _ -> true },
    ) {
        checkOpen()
        menuBar = WindowMenuBar(key = key, isShown = isShown, options = options, icons = icons, style = style)
    }

    /**
     * Sets what happens when the content of a window failed, such as a page another addon brought along; by default the
     * window ends as [WindowRecovery.Fail] describes.
     *
     * An application that knows which part failed takes it away and answers with [WindowRecovery.Rebuild], so that it
     * goes on with the pages it had. The failure is then reported nowhere else, and its message may hold what the user
     * typed.
     *
     * @param rebuilds how often a window is built anew within ten seconds; one that fails once more ends as with
     *   [WindowRecovery.Fail]. An application whose windows show many parts of others allows more of them.
     * @param onFailure called on the thread of the interface; what it throws counts as [WindowRecovery.Fail].
     * @throws IllegalArgumentException if [rebuilds] is negative.
     * @since 1.0.0
     */
    public fun failure(
        rebuilds: Int = MOST_REBUILDS,
        onFailure: (window: WindowHandle, failure: Throwable) -> WindowRecovery,
    ) {
        checkOpen()
        require(rebuilds >= 0) { "A window cannot be built anew $rebuilds times" }
        this.rebuilds = rebuilds
        this.onFailure = onFailure
    }

    /**
     * Sets what About in the application menu does; the system shows its own panel without it.
     *
     * @param action called when the user chooses About.
     * @since 1.0.0
     */
    public fun about(action: suspend DesktopSession.() -> Unit) {
        checkOpen()
        about = action
    }

    /**
     * Adds Settings to the application menu.
     *
     * @param action called when the user chooses Settings.
     * @since 1.0.0
     */
    public fun settings(action: suspend DesktopSession.() -> Unit) {
        checkOpen()
        settings = action
    }

    /**
     * Takes the files the system opens with the application.
     *
     * @param action called with the files.
     * @since 1.0.0
     */
    public fun openFiles(action: suspend DesktopSession.(files: List<FilePath>) -> Unit) {
        checkOpen()
        openFiles = action
    }

    /**
     * Sets where a link shows that the system opens with the application.
     *
     * @param target the window it shows in; the focused one by default.
     * @param onOpened called with how opening it ended.
     * @since 1.0.0
     */
    public fun links(
        target: LinkTarget = LinkTarget.Focused,
        onOpened: suspend DesktopSession.(result: LinkResult) -> Unit = { _ -> },
    ) {
        checkOpen()
        linkTarget = target
        onLink = onOpened
    }

    override fun assemble(): DesktopInterfaceConfiguration = DesktopInterfaceConfiguration(
        name = name,
        platform = platform,
        frame = FrameSettings(
            screens = screens,
            minimumVisible = minimumVisible,
            style = style,
            options = options,
            state = state,
            titleBar = titleBar,
            menuBar = menuBar,
            rebuilds = rebuilds,
            onFailure = onFailure,
        ),
        actions = MenuActions(
            about = about,
            settings = settings,
            openFiles = openFiles,
            linkTarget = linkTarget,
            onLink = onLink,
        ),
    )
}
