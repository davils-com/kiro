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

package com.davils.kiro.platform.audio.output

import com.davils.kiro.platform.audio.AudioFormat

/**
 * The way of a sound to the ear. The operating system gives the ordinary one, a test a silent one.
 *
 * @since 1.0.0
 */
public interface AudioOutput {
    /**
     * Returns the devices that are connected now.
     *
     * @return the devices, or none when the platform does not tell.
     * @since 1.0.0
     */
    public suspend fun devices(): List<AudioDevice>

    /**
     * Opens a line to a device. It plays from the start.
     *
     * What it throws is reported as a missing device.
     *
     * @param format the shape of the sound. The line may choose another, which [AudioLine.format] tells.
     * @param device the device, or `null` for the default of the operating system, which the line then follows.
     * @return the line, which the caller closes.
     * @since 1.0.0
     */
    public suspend fun open(format: AudioFormat, device: AudioDevice? = null): AudioLine
}
