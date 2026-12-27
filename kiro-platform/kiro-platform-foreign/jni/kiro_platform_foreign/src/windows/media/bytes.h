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

#include "base/com.h"

#include <cstdint>
#include <functional>
#include <mutex>
#include <span>

namespace kiro::media {

using Reading = std::function<std::int64_t(std::int64_t at, std::span<BYTE> into)>;

class ByteStream final : public Counted<IStream> {
public:
    ByteStream(Reading reading, std::int64_t size);
    ByteStream(const ByteStream&) = delete;
    ByteStream(ByteStream&&) = delete;
    ByteStream& operator=(const ByteStream&) = delete;
    ByteStream& operator=(ByteStream&&) = delete;

    HRESULT STDMETHODCALLTYPE QueryInterface(REFIID id, void** object) override;
    HRESULT STDMETHODCALLTYPE Read(void* into, ULONG wanted, ULONG* done) override;
    HRESULT STDMETHODCALLTYPE Write(const void* from, ULONG wanted, ULONG* done) override;
    HRESULT STDMETHODCALLTYPE Seek(LARGE_INTEGER move, DWORD origin, ULARGE_INTEGER* place) override;
    HRESULT STDMETHODCALLTYPE SetSize(ULARGE_INTEGER wanted) override;
    HRESULT STDMETHODCALLTYPE CopyTo(IStream* target, ULARGE_INTEGER wanted, ULARGE_INTEGER* read,
                                     ULARGE_INTEGER* written) override;
    HRESULT STDMETHODCALLTYPE Commit(DWORD flags) override;
    HRESULT STDMETHODCALLTYPE Revert() override;
    HRESULT STDMETHODCALLTYPE LockRegion(ULARGE_INTEGER at, ULARGE_INTEGER count, DWORD kind) override;
    HRESULT STDMETHODCALLTYPE UnlockRegion(ULARGE_INTEGER at, ULARGE_INTEGER count, DWORD kind) override;
    HRESULT STDMETHODCALLTYPE Stat(STATSTG* description, DWORD flags) override;
    HRESULT STDMETHODCALLTYPE Clone(IStream** copy) override;

private:
    ~ByteStream() override = default;

    [[nodiscard]] std::int64_t startOf(DWORD origin) const;

    Reading reading;
    std::int64_t size;
    std::mutex lock;
    std::int64_t position = 0;
};

}
