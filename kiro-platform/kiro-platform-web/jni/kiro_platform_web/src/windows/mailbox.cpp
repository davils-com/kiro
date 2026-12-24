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

#include "mailbox.h"

#include <algorithm>
#include <utility>

namespace kiro::web {

namespace {

constexpr std::size_t MOST_MESSAGES = 8'192;
constexpr std::size_t MOST_BYTES = 2 * LARGEST_MESSAGE;

}

bool Mailbox::hasRoom(std::size_t count) const {
    return messages.size() < MOST_MESSAGES && size + count <= MOST_BYTES;
}

bool Mailbox::push(Bytes message) {
    {
        std::unique_lock guard(lock);
        changed.wait(guard, [&] { return isShut || isSought || hasRoom(message.size()); });
        if (isShut) {
            return false;
        }
        size += message.size();
        messages.push_back(std::move(message));
    }
    changed.notify_all();
    return true;
}

Bytes Mailbox::remove(const std::deque<Bytes>::iterator& place) {
    Bytes message = std::move(*place);
    messages.erase(place);
    size -= message.size();
    changed.notify_all();
    return message;
}

std::optional<Bytes> Mailbox::first() {
    if (messages.empty()) {
        return std::nullopt;
    }
    return remove(messages.begin());
}

std::optional<Bytes> Mailbox::take() {
    std::unique_lock guard(lock);
    changed.wait(guard, [this] { return isShut || !messages.empty(); });
    return first();
}

std::optional<Bytes> Mailbox::poll() {
    std::scoped_lock const guard(lock);
    if (isShut) {
        return std::nullopt;
    }
    return first();
}

std::optional<Bytes> Mailbox::find(const std::function<bool(const Bytes&)>& test, std::chrono::milliseconds patience) {
    std::unique_lock guard(lock);
    auto place = messages.end();
    isSought = true;
    changed.notify_all();
    changed.wait_for(guard, patience, [&] {
        place = std::ranges::find_if(messages, test);
        return isShut || place != messages.end();
    });
    isSought = false;
    if (isShut || place == messages.end()) {
        return std::nullopt;
    }
    return remove(place);
}

void Mailbox::close() {
    {
        std::scoped_lock const guard(lock);
        isShut = true;
    }
    changed.notify_all();
}

bool Mailbox::isClosed() const {
    std::scoped_lock const guard(lock);
    return isShut;
}

}
