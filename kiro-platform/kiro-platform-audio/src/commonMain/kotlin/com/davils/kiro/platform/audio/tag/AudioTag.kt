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

package com.davils.kiro.platform.audio.tag

/**
 * What a text of a sound file says.
 *
 * @since 1.0.0
 */
public enum class AudioTag {
    /**
     * The title.
     *
     * @since 1.0.0
     */
    Title,

    /**
     * Who plays or speaks.
     *
     * @since 1.0.0
     */
    Artist,

    /**
     * The album.
     *
     * @since 1.0.0
     */
    Album,

    /**
     * Who the album is by.
     *
     * @since 1.0.0
     */
    AlbumArtist,

    /**
     * Who wrote it.
     *
     * @since 1.0.0
     */
    Composer,

    /**
     * The genre.
     *
     * @since 1.0.0
     */
    Genre,

    /**
     * The year or the date it came out.
     *
     * @since 1.0.0
     */
    Date,

    /**
     * Its number on the album, such as `3` or `3/12`.
     *
     * @since 1.0.0
     */
    Track,

    /**
     * The number of its disc, such as `1` or `1/2`.
     *
     * @since 1.0.0
     */
    Disc,

    /**
     * A comment.
     *
     * @since 1.0.0
     */
    Comment,
}
