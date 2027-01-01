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

package com.davils.kiro.platform.terminal.input

/**
 * A key that writes no text by itself, or one whose place on the keyboard matters.
 *
 * @since 1.0.0
 */
public enum class TerminalKey {
    /**
     * The enter key.
     *
     * @since 1.0.0
     */
    Enter,

    /**
     * The tab key.
     *
     * @since 1.0.0
     */
    Tab,

    /**
     * The key that removes what is before the cursor.
     *
     * @since 1.0.0
     */
    Backspace,

    /**
     * The escape key.
     *
     * @since 1.0.0
     */
    Escape,

    /**
     * The arrow up.
     *
     * @since 1.0.0
     */
    Up,

    /**
     * The arrow down.
     *
     * @since 1.0.0
     */
    Down,

    /**
     * The arrow to the left.
     *
     * @since 1.0.0
     */
    Left,

    /**
     * The arrow to the right.
     *
     * @since 1.0.0
     */
    Right,

    /**
     * The key to the start.
     *
     * @since 1.0.0
     */
    Home,

    /**
     * The key to the end.
     *
     * @since 1.0.0
     */
    End,

    /**
     * The key to the page above.
     *
     * @since 1.0.0
     */
    PageUp,

    /**
     * The key to the page below.
     *
     * @since 1.0.0
     */
    PageDown,

    /**
     * The insert key.
     *
     * @since 1.0.0
     */
    Insert,

    /**
     * The key that removes what is behind the cursor.
     *
     * @since 1.0.0
     */
    Delete,

    /**
     * The function key 1.
     *
     * @since 1.0.0
     */
    F1,

    /**
     * The function key 2.
     *
     * @since 1.0.0
     */
    F2,

    /**
     * The function key 3.
     *
     * @since 1.0.0
     */
    F3,

    /**
     * The function key 4.
     *
     * @since 1.0.0
     */
    F4,

    /**
     * The function key 5.
     *
     * @since 1.0.0
     */
    F5,

    /**
     * The function key 6.
     *
     * @since 1.0.0
     */
    F6,

    /**
     * The function key 7.
     *
     * @since 1.0.0
     */
    F7,

    /**
     * The function key 8.
     *
     * @since 1.0.0
     */
    F8,

    /**
     * The function key 9.
     *
     * @since 1.0.0
     */
    F9,

    /**
     * The function key 10.
     *
     * @since 1.0.0
     */
    F10,

    /**
     * The function key 11.
     *
     * @since 1.0.0
     */
    F11,

    /**
     * The function key 12.
     *
     * @since 1.0.0
     */
    F12,

    /**
     * The function key 13.
     *
     * @since 1.0.0
     */
    F13,

    /**
     * The function key 14.
     *
     * @since 1.0.0
     */
    F14,

    /**
     * The function key 15.
     *
     * @since 1.0.0
     */
    F15,

    /**
     * The function key 16.
     *
     * @since 1.0.0
     */
    F16,

    /**
     * The function key 17.
     *
     * @since 1.0.0
     */
    F17,

    /**
     * The function key 18.
     *
     * @since 1.0.0
     */
    F18,

    /**
     * The function key 19.
     *
     * @since 1.0.0
     */
    F19,

    /**
     * The function key 20.
     *
     * @since 1.0.0
     */
    F20,

    /**
     * The function key 21.
     *
     * @since 1.0.0
     */
    F21,

    /**
     * The function key 22.
     *
     * @since 1.0.0
     */
    F22,

    /**
     * The function key 23.
     *
     * @since 1.0.0
     */
    F23,

    /**
     * The function key 24.
     *
     * @since 1.0.0
     */
    F24,

    /**
     * The 0 of the keypad.
     *
     * @since 1.0.0
     */
    Keypad0,

    /**
     * The 1 of the keypad.
     *
     * @since 1.0.0
     */
    Keypad1,

    /**
     * The 2 of the keypad.
     *
     * @since 1.0.0
     */
    Keypad2,

    /**
     * The 3 of the keypad.
     *
     * @since 1.0.0
     */
    Keypad3,

    /**
     * The 4 of the keypad.
     *
     * @since 1.0.0
     */
    Keypad4,

    /**
     * The 5 of the keypad.
     *
     * @since 1.0.0
     */
    Keypad5,

    /**
     * The 6 of the keypad.
     *
     * @since 1.0.0
     */
    Keypad6,

    /**
     * The 7 of the keypad.
     *
     * @since 1.0.0
     */
    Keypad7,

    /**
     * The 8 of the keypad.
     *
     * @since 1.0.0
     */
    Keypad8,

    /**
     * The 9 of the keypad.
     *
     * @since 1.0.0
     */
    Keypad9,

    /**
     * The decimal point of the keypad.
     *
     * @since 1.0.0
     */
    KeypadDecimal,

    /**
     * The division sign of the keypad.
     *
     * @since 1.0.0
     */
    KeypadDivide,

    /**
     * The multiplication sign of the keypad.
     *
     * @since 1.0.0
     */
    KeypadMultiply,

    /**
     * The minus sign of the keypad.
     *
     * @since 1.0.0
     */
    KeypadSubtract,

    /**
     * The plus sign of the keypad.
     *
     * @since 1.0.0
     */
    KeypadAdd,

    /**
     * The enter key of the keypad.
     *
     * @since 1.0.0
     */
    KeypadEnter,

    /**
     * The equals sign of the keypad.
     *
     * @since 1.0.0
     */
    KeypadEqual,

    /**
     * The key that locks capital letters.
     *
     * @since 1.0.0
     */
    CapsLock,

    /**
     * The key that locks scrolling.
     *
     * @since 1.0.0
     */
    ScrollLock,

    /**
     * The key that locks the digits of the keypad.
     *
     * @since 1.0.0
     */
    NumLock,

    /**
     * The key that takes a picture of the screen.
     *
     * @since 1.0.0
     */
    PrintScreen,

    /**
     * The pause key.
     *
     * @since 1.0.0
     */
    Pause,

    /**
     * The key that opens the menu of the place.
     *
     * @since 1.0.0
     */
    Menu,

    /**
     * The left shift key.
     *
     * @since 1.0.0
     */
    ShiftLeft,

    /**
     * The left control key.
     *
     * @since 1.0.0
     */
    ControlLeft,

    /**
     * The left alt key.
     *
     * @since 1.0.0
     */
    AltLeft,

    /**
     * The left key of the system.
     *
     * @since 1.0.0
     */
    SuperLeft,

    /**
     * The right shift key.
     *
     * @since 1.0.0
     */
    ShiftRight,

    /**
     * The right control key.
     *
     * @since 1.0.0
     */
    ControlRight,

    /**
     * The right alt key.
     *
     * @since 1.0.0
     */
    AltRight,

    /**
     * The right key of the system.
     *
     * @since 1.0.0
     */
    SuperRight,
}
