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

#include "shown.h"

#include <deque>
#include <memory>
#include <mutex>
#include <string>
#include <utility>

namespace kiro::toast {

class Recent {
public:
    void keep(const std::wstring& tag, std::shared_ptr<Shown> toast);
    void drop(const std::wstring& tag);

private:
    using Entry = std::pair<std::wstring, std::shared_ptr<Shown>>;

    std::mutex lock;
    std::deque<Entry> entries;
};

}
