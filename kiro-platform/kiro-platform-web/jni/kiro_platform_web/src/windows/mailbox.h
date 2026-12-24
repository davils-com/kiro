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

#include "wire.h"

#include <chrono>
#include <condition_variable>
#include <deque>
#include <functional>
#include <mutex>
#include <optional>

namespace kiro::web {

class Mailbox {
public:
    [[nodiscard]] bool push(Bytes message);
    [[nodiscard]] std::optional<Bytes> take();
    [[nodiscard]] std::optional<Bytes> poll();
    [[nodiscard]] std::optional<Bytes> find(const std::function<bool(const Bytes&)>& test,
                                            std::chrono::milliseconds patience);
    void close();
    [[nodiscard]] bool isClosed() const;

private:
    [[nodiscard]] bool hasRoom(std::size_t count) const;
    [[nodiscard]] std::optional<Bytes> first();
    [[nodiscard]] Bytes remove(const std::deque<Bytes>::iterator& place);

    mutable std::mutex lock;
    std::condition_variable changed;
    std::deque<Bytes> messages;
    std::size_t size = 0;
    bool isSought = false;
    bool isShut = false;
};

}
