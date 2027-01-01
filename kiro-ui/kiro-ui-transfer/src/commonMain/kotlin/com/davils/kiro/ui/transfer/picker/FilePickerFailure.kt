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

package com.davils.kiro.ui.transfer.picker

/**
 * Why a [FilePicker] did not hand files over or save one.
 *
 * @since 1.0.0
 */
public enum class FilePickerFailure {
    /**
     * A dialog of the picker is already open.
     *
     * @since 1.0.0
     */
    Busy,

    /**
     * The browser refused the dialog, because the person did not click or press a key just before.
     *
     * @since 1.0.0
     */
    Denied,

    /**
     * The person picked more files than [com.davils.kiro.ui.transfer.Limits.MAX_FILES].
     *
     * @since 1.0.0
     */
    TooLarge,

    /**
     * There is no dialog, such as without a display, or it failed.
     *
     * @since 1.0.0
     */
    Unavailable,

    /**
     * The file could not be written where the person wanted it, such as on a full disk or in a directory of another
     * person.
     *
     * @since 1.0.0
     */
    NotWritten,
}
