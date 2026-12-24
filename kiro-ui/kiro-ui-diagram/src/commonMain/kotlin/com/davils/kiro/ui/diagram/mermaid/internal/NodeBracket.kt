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

package com.davils.kiro.ui.diagram.mermaid.internal

import com.davils.kiro.ui.diagram.model.internal.NodeShape

internal enum class NodeBracket(val open: String, val close: String, val shape: NodeShape) {
    DoubleCircle(open = "(((", close = ")))", shape = NodeShape.DoubleCircle),
    Stadium(open = "([", close = "])", shape = NodeShape.Stadium),
    Circle(open = "((", close = "))", shape = NodeShape.Circle),
    Subroutine(open = "[[", close = "]]", shape = NodeShape.Subroutine),
    Cylinder(open = "[(", close = ")]", shape = NodeShape.Cylinder),
    Parallelogram(open = "[/", close = "/]", shape = NodeShape.Parallelogram),
    Trapezoid(open = "[/", close = "\\]", shape = NodeShape.Trapezoid),
    ParallelogramBack(open = "[\\", close = "\\]", shape = NodeShape.ParallelogramBack),
    TrapezoidUpsideDown(open = "[\\", close = "/]", shape = NodeShape.TrapezoidUpsideDown),
    Hexagon(open = "{{", close = "}}", shape = NodeShape.Hexagon),
    Rounded(open = "(", close = ")", shape = NodeShape.Rounded),
    Rectangle(open = "[", close = "]", shape = NodeShape.Rectangle),
    Diamond(open = "{", close = "}", shape = NodeShape.Diamond),
    Flag(open = ">", close = "]", shape = NodeShape.Flag),
}
