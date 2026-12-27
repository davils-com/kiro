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

#include "com.h"

#include <atomic>
#include <cstdint>
#include <memory>
#include <mutex>
#include <unordered_map>
#include <utility>

namespace kiro {

[[nodiscard]] inline std::int64_t nextId() {
    static std::atomic<std::int64_t> last{0};
    return ++last;
}

template <class Item> class Shelf {
public:
    [[nodiscard]] static Shelf& all() {
        static Shelf& known = *std::make_unique<Shelf>().release();
        return known;
    }

    [[nodiscard]] std::int64_t put(std::shared_ptr<Item> item) {
        auto const id = nextId();
        std::scoped_lock const guard(lock);
        items.emplace(id, std::move(item));
        return id;
    }

    [[nodiscard]] std::shared_ptr<Item> find(std::int64_t id) {
        std::scoped_lock const guard(lock);
        auto const place = items.find(id);
        return place == items.end() ? nullptr : place->second;
    }

    [[nodiscard]] std::shared_ptr<Item> get(std::int64_t id) {
        auto item = find(id);
        if (!item) {
            throw Broken(E_HANDLE);
        }
        return item;
    }

    [[nodiscard]] std::shared_ptr<Item> take(std::int64_t id) {
        std::scoped_lock const guard(lock);
        auto const place = items.find(id);
        if (place == items.end()) {
            return nullptr;
        }
        auto item = std::move(place->second);
        items.erase(place);
        return item;
    }

private:
    std::mutex lock;
    std::unordered_map<std::int64_t, std::shared_ptr<Item>> items;
};

}
