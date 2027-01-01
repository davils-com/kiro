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

package com.davils.kiro.platform.terminal.machine.internal

internal enum class ReplyForm(val text: String) {
    PrimaryDevice("[?64;1;4;6;9;15;21;22;28;29c"),
    PrimaryDeviceWithoutPictures("[?64;1;6;9;15;21;22;28;29c"),
    SecondaryDevice("[>1;10;0c"),
    TertiaryDevice("P!|4B696465\u001B\\"),
    Parameters("[#;1;1;128;128;1;0x"),
    Ready("[0n"),
    CursorPlace("[#;#R"),
    CursorPlaceExtended("[?#;#;1R"),
    NoPrinter("[?13n"),
    KeysUnlocked("[?20n"),
    KeyboardLanguage("[?27;1;0;0n"),
    NoLocator("[?53n"),
    LookDark("[?997;1n"),
    LookLight("[?997;2n"),
    Mode("[#;#\$y"),
    PrivateMode("[?#;#\$y"),
    KeyboardFlags("[?#u"),
    OtherKeys("[>4;#m"),
    TextArea("[8;#;#t"),
    TextAreaPixels("[4;#;#t"),
    CellPixels("[6;#;#t"),
    SizeTold("[48;#;#;#;#t"),
    WindowOpen("[1t"),
    Margins("P1\$r#;#r\u001B\\"),
    SideMargins("P1\$r#;#s\u001B\\"),
    CursorShape("P1\$r# q\u001B\\"),
    Lines("P1\$r#t\u001B\\"),
    Protection("P1\$r#\"q\u001B\\"),
    Conformance("P1\$r64;1\"p\u001B\\"),
    UnknownSetting("P0\$r\u001B\\"),
    UnknownCapability("P0+r\u001B\\"),
    Version("P>|Kide 1\u001B\\"),
    PictureItem("[?#;#;#S"),
    PictureItemUnknown("[?#;#S"),
    PictureSize("[?2;0;#;#S"),
    CursorsKnown("[>1;2;3;29;30;40;100;101 q"),
    FocusIn("[I"),
    FocusOut("[O"),
}
