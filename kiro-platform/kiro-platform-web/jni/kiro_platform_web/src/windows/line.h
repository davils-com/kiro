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

#include "mailbox.h"

#include <cstdint>
#include <string_view>

namespace kiro::web {

class Line {
public:
    Line(Mailbox& inbox, Mailbox& outbox);

    void tell(Writer& event);
    void end();
    void fail(Failure failure, std::string_view detail);
    void ask(std::uint32_t id, Stage stage, std::uint8_t flags, std::string_view address);
    [[nodiscard]] bool isAllowed(Stage stage, std::uint8_t flags, std::string_view address);
    [[nodiscard]] std::uint32_t next();

private:
    Mailbox& inbox;
    Mailbox& outbox;
    std::uint32_t last = 0;
};

}
