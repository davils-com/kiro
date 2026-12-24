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

package com.davils.kiro.platform.audio.source

import com.davils.kore.core.annotation.DavilsInternal
import kotlinx.io.bytestring.ByteString

/**
 * The files an operating system may read, known by their first bytes.
 *
 * Everything else stays away from the system. A list of addresses, for example, is a film to some of them, and they
 * would load what it names.
 *
 * @property caps what GStreamer calls such a file, so that it reads it as nothing else.
 * @param marks how such a file starts, with a question mark for any byte.
 * @since 1.0.0
 */
@DavilsInternal
public enum class MediaKind(public val caps: String, private vararg val marks: String) {
    /**
     * QuickTime.
     *
     * @since 1.0.0
     */
    QuickTime("video/quicktime", "????ftypqt  ", "????moov", "????mdat", "????wide", "????free", "????skip"),

    /**
     * MPEG-4 and 3GPP.
     *
     * @since 1.0.0
     */
    Mp4("video/quicktime", "????ftyp"),

    /**
     * Matroska and WebM.
     *
     * @since 1.0.0
     */
    Matroska("video/x-matroska", "\u001AE\u00DF\u00A3"),

    /**
     * Ogg.
     *
     * @since 1.0.0
     */
    Ogg("application/ogg", "OggS"),

    /**
     * Audio Video Interleave.
     *
     * @since 1.0.0
     */
    Avi("video/x-msvideo", "RIFF????AVI "),

    /**
     * The Advanced Systems Format, as in WMV and WMA files.
     *
     * @since 1.0.0
     */
    WindowsMedia("video/x-ms-asf", "0&\u00B2u\u008Ef\u00CF\u0011"),

    /**
     * Flash Video.
     *
     * @since 1.0.0
     */
    Flash("video/x-flv", "FLV\u0001"),

    /**
     * A program stream of MPEG, as on a DVD.
     *
     * @since 1.0.0
     */
    ProgramStream("video/mpeg,mpegversion=2,systemstream=true", "\u0000\u0000\u0001\u00BA"),

    /**
     * A transport stream of MPEG, as from a camera or a broadcast.
     *
     * @since 1.0.0
     */
    TransportStream("video/mpegts,systemstream=true,packetsize=188", "G"),

    /**
     * WAVE with a coding Kiro does not read.
     *
     * @since 1.0.0
     */
    Wave("audio/x-wav", "RIFF????WAVE", "RF64????WAVE", "BW64????WAVE"),

    /**
     * AIFF-C with a coding Kiro does not read.
     *
     * @since 1.0.0
     */
    Aiff("audio/x-aiff", "FORM????AIFF", "FORM????AIFC"),

    /**
     * FLAC with samples Kiro does not read.
     *
     * @since 1.0.0
     */
    Flac("audio/x-flac", "fLaC"),

    /**
     * AAC without a container.
     *
     * @since 1.0.0
     */
    Adts("audio/mpeg,mpegversion=4,stream-format=adts", "\u00FF\u00F0", "\u00FF\u00F1", "\u00FF\u00F8", "\u00FF\u00F9"),

    /**
     * Dolby Digital without a container.
     *
     * @since 1.0.0
     */
    Ac3("audio/x-ac3", "\u000Bw"),

    /**
     * The Core Audio Format.
     *
     * @since 1.0.0
     */
    CoreAudio("audio/x-caf", "caff"),

    /**
     * Sounds of Sun and NeXT.
     *
     * @since 1.0.0
     */
    Sun("audio/x-au", ".snd"),

    /**
     * The speech of a phone.
     *
     * @since 1.0.0
     */
    Amr("audio/x-amr-nb-sh", "#!AMR\n"),

    /**
     * The speech of a phone with more of the voice.
     *
     * @since 1.0.0
     */
    WideAmr("audio/x-amr-wb-sh", "#!AMR-WB\n"),
    ;

    private fun isIn(head: ByteString): Boolean = marks.any { mark ->
        mark.indices.all { index -> mark[index] == ANY || mark[index].code == head[index].toInt() and BYTE }
    }

    /**
     * Knows a file by its first bytes.
     *
     * @since 1.0.0
     */
    public companion object {
        /**
         * How many bytes it takes to know a file.
         *
         * @since 1.0.0
         */
        public const val HEAD: Int = 12
        private const val ANY: Char = '?'
        private const val BYTE: Int = 0xFF

        /**
         * Returns the kind of file that starts like this.
         *
         * @param head the first bytes of the file, at least [HEAD] of them.
         * @return the kind, or `null` for a file that no operating system gets.
         * @since 1.0.0
         */
        public fun of(head: ByteString): MediaKind? {
            if (head.size < HEAD) return null
            return entries.firstOrNull { kind -> kind.isIn(head) }
        }
    }
}
