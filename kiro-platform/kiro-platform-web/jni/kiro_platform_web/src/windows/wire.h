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

#pragma once

#include <cstddef>
#include <cstdint>
#include <span>
#include <string_view>
#include <vector>

namespace kiro::web {

using Bytes = std::vector<std::byte>;

inline constexpr std::size_t LARGEST_TEXT = std::size_t{4} * 1'024 * 1'024;
inline constexpr std::size_t LARGEST_MESSAGE = std::size_t{65} * 1'024 * 1'024;
inline constexpr std::size_t LARGEST_WORDS = 65'535;

enum class Command : std::uint8_t {
    Open = 1,
    Load = 2,
    Reload = 3,
    Stop = 4,
    Move = 5,
    Zoom = 6,
    Print = 7,
    Send = 8,
    Evaluate = 9,
    Find = 10,
    Focus = 19,
    Decided = 20,
    Answered = 21,
    Served = 22,
    Granted = 23,
    Attach = 25,
    Place = 26,
};

enum class Event : std::uint8_t {
    Ready = 1,
    Moved = 2,
    Loaded = 3,
    Titled = 4,
    Progressed = 5,
    Remembered = 6,
    Failed = 7,
    Called = 8,
    Offered = 9,
    Asked = 10,
    Decide = 11,
    Wished = 12,
    Wanted = 13,
    Evaluated = 14,
    Searched = 15,
    Left = 19,
    Focused = 23,
    Renamed = 24,
};

enum class Failure : std::uint8_t { NotLoaded = 0, NotTrusted = 1, Crashed = 2, Broken = 3, InUse = 4 };

enum class Stage : std::uint8_t { Window = 1, Page = 2, Resource = 3, Frame = 4 };

enum class Flag : std::uint8_t { Personal = 1, Returning = 2, Redirected = 4 };

class Reader {
public:
    explicit Reader(std::span<const std::byte> bytes);

    [[nodiscard]] std::uint8_t byte();
    [[nodiscard]] bool flag();
    [[nodiscard]] std::uint32_t number();
    [[nodiscard]] std::int64_t wide();
    [[nodiscard]] double decimal();
    [[nodiscard]] std::span<const std::byte> bytes();
    [[nodiscard]] std::string_view text();
    [[nodiscard]] bool isDone() const;

private:
    [[nodiscard]] std::span<const std::byte> take(std::size_t count);
    [[nodiscard]] std::uint64_t whole(std::size_t count);

    std::span<const std::byte> rest;
    bool isBroken = false;
};

class Writer {
public:
    explicit Writer(Event event);

    Writer& byte(std::uint8_t value);
    Writer& flag(bool value);
    Writer& number(std::uint32_t value);
    Writer& decimal(double value);
    Writer& text(std::string_view value);
    Writer& words(std::string_view value);
    [[nodiscard]] Bytes take();

private:
    void whole(std::uint64_t value, std::size_t count);

    Bytes written;
};

}
