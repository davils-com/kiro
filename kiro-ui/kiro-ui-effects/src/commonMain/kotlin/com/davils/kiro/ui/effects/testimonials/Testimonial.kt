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

package com.davils.kiro.ui.effects.testimonials

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.painter.Painter

/**
 * A testimonial of [AnimatedTestimonials]: what a person said, who they are and their picture.
 *
 * @property quote what the person said.
 * @property name the name of the person.
 * @property role the role of the person, such as a title and a company.
 * @property picture the picture of the person, or `null` for the initials of the name.
 * @since 1.0.0
 */
@Immutable
public class Testimonial(
    public val quote: String,
    public val name: String,
    public val role: String,
    public val picture: Painter? = null,
) {
    /**
     * Returns a copy of this [Testimonial] with the given values replaced and every other value kept.
     *
     * @since 1.0.0
     */
    public fun copy(
        quote: String = this.quote,
        name: String = this.name,
        role: String = this.role,
        picture: Painter? = this.picture,
    ): Testimonial = Testimonial(quote = quote, name = name, role = role, picture = picture)

    override fun equals(other: Any?): Boolean = other is Testimonial && values() == other.values()

    override fun hashCode(): Int = values().hashCode()

    override fun toString(): String = "Testimonial(quote=$quote, name=$name, role=$role, picture=${picture ?: "null"})"

    private fun values(): List<Any?> = listOf(quote, name, role, picture)
}
