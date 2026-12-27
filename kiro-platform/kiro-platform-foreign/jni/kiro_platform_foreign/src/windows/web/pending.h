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
#include <optional>
#include <unordered_map>
#include <utility>

namespace kiro::web {

template <class Value> class Pending {
public:
    [[nodiscard]] bool keep(std::uint32_t id, Value value) {
        if (values.size() >= MOST) {
            return false;
        }
        values.emplace(id, std::move(value));
        return true;
    }

    [[nodiscard]] std::optional<Value> take(std::uint32_t id) {
        auto const node = values.extract(id);
        if (node.empty()) {
            return std::nullopt;
        }
        return std::move(node.mapped());
    }

    void clear() {
        values.clear();
    }

private:
    static constexpr std::size_t MOST = 4'096;

    std::unordered_map<std::uint32_t, Value> values;
};

}
