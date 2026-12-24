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

#include "wire.h"

#include <algorithm>
#include <bit>
#include <utility>

namespace kiro::web {

namespace {

constexpr unsigned BITS = 8U;
constexpr unsigned LOWEST = 0xFFU;
constexpr unsigned FOLLOWING_MASK = 0xC0U;
constexpr unsigned FOLLOWING = 0x80U;

bool isFollowing(char letter) {
    return (static_cast<unsigned char>(letter) & FOLLOWING_MASK) == FOLLOWING;
}

std::string_view cut(std::string_view value) {
    if (value.size() <= LARGEST_WORDS) {
        return value;
    }
    std::size_t end = LARGEST_WORDS;
    while (end > 0 && isFollowing(value.at(end))) {
        end -= 1;
    }
    return value.substr(0, end);
}

}

Reader::Reader(std::span<const std::byte> bytes) : rest(bytes) {}

std::span<const std::byte> Reader::take(std::size_t count) {
    if (isBroken || rest.size() < count) {
        isBroken = true;
        return {};
    }
    auto const taken = rest.first(count);
    rest = rest.subspan(count);
    return taken;
}

std::uint64_t Reader::whole(std::size_t count) {
    std::uint64_t value = 0;
    unsigned shift = 0;
    for (std::byte const part : take(count)) {
        value |= std::to_integer<std::uint64_t>(part) << shift;
        shift += BITS;
    }
    return value;
}

std::uint8_t Reader::byte() {
    return static_cast<std::uint8_t>(whole(sizeof(std::uint8_t)));
}

bool Reader::flag() {
    return byte() != 0;
}

std::uint32_t Reader::number() {
    return static_cast<std::uint32_t>(whole(sizeof(std::uint32_t)));
}

std::int64_t Reader::wide() {
    return std::bit_cast<std::int64_t>(whole(sizeof(std::int64_t)));
}

double Reader::decimal() {
    return std::bit_cast<double>(whole(sizeof(double)));
}

std::span<const std::byte> Reader::bytes() {
    return take(number());
}

std::string_view Reader::text() {
    auto const written = bytes();
    return {reinterpret_cast<const char*>(written.data()), written.size()};
}

bool Reader::isDone() const {
    return !isBroken && rest.empty();
}

Writer::Writer(Event event) {
    byte(static_cast<std::uint8_t>(event));
}

void Writer::whole(std::uint64_t value, std::size_t count) {
    for (std::size_t index = 0; index < count; index += 1) {
        written.push_back(static_cast<std::byte>(value & LOWEST));
        value >>= BITS;
    }
}

Writer& Writer::byte(std::uint8_t value) {
    whole(value, sizeof(value));
    return *this;
}

Writer& Writer::flag(bool value) {
    return byte(value ? 1 : 0);
}

Writer& Writer::number(std::uint32_t value) {
    whole(value, sizeof(value));
    return *this;
}

Writer& Writer::decimal(double value) {
    whole(std::bit_cast<std::uint64_t>(value), sizeof(value));
    return *this;
}

Writer& Writer::text(std::string_view value) {
    number(static_cast<std::uint32_t>(value.size()));
    auto const letters = std::as_bytes(std::span(value));
    written.insert(written.end(), letters.begin(), letters.end());
    return *this;
}

Writer& Writer::words(std::string_view value) {
    return text(cut(value));
}

Bytes Writer::take() {
    return std::exchange(written, {});
}

}
