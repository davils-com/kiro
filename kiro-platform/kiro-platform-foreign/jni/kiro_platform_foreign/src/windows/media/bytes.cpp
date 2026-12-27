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

#include "bytes.h"

#include <algorithm>
#include <utility>

namespace kiro::media {

namespace {

constexpr std::size_t PIECE = std::size_t{1} << 24U;

}

ByteStream::ByteStream(Reading reading, std::int64_t size) : reading(std::move(reading)), size(size) {}

HRESULT ByteStream::QueryInterface(REFIID id, void** object) {
    if (object == nullptr) {
        return E_POINTER;
    }
    if (id != __uuidof(IUnknown) && id != __uuidof(ISequentialStream) && id != __uuidof(IStream)) {
        *object = nullptr;
        return E_NOINTERFACE;
    }
    *object = static_cast<IStream*>(this);
    AddRef();
    return S_OK;
}

HRESULT ByteStream::Read(void* into, ULONG wanted, ULONG* done) {
    if (into == nullptr) {
        return STG_E_INVALIDPOINTER;
    }
    std::scoped_lock const guard(lock);
    std::span const target(static_cast<BYTE*>(into), wanted);
    std::size_t filled = 0;
    std::int64_t count = 1;
    while (count > 0 && filled < target.size()) {
        count = reading(position, target.subspan(filled, std::min(target.size() - filled, PIECE)));
        auto const added = count > 0 ? static_cast<std::size_t>(count) : 0;
        filled += added;
        position += static_cast<std::int64_t>(added);
    }
    if (done != nullptr) {
        *done = static_cast<ULONG>(filled);
    }
    if (count < 0) {
        return E_FAIL;
    }
    return filled < target.size() ? S_FALSE : S_OK;
}

HRESULT ByteStream::Write(const void* /*from*/, ULONG /*wanted*/, ULONG* /*done*/) {
    return STG_E_ACCESSDENIED;
}

std::int64_t ByteStream::startOf(DWORD origin) const {
    switch (origin) {
    case STREAM_SEEK_SET:
        return 0;
    case STREAM_SEEK_CUR:
        return position;
    case STREAM_SEEK_END:
        return size;
    default:
        return -1;
    }
}

HRESULT ByteStream::Seek(LARGE_INTEGER move, DWORD origin, ULARGE_INTEGER* place) {
    std::scoped_lock const guard(lock);
    std::int64_t const start = startOf(origin);
    if (start < 0 || move.QuadPart < -start || move.QuadPart > INT64_MAX - start) {
        return STG_E_INVALIDFUNCTION;
    }
    position = start + move.QuadPart;
    if (place != nullptr) {
        place->QuadPart = static_cast<ULONGLONG>(position);
    }
    return S_OK;
}

HRESULT ByteStream::SetSize(ULARGE_INTEGER /*wanted*/) {
    return STG_E_ACCESSDENIED;
}

HRESULT ByteStream::CopyTo(IStream* /*target*/, ULARGE_INTEGER /*wanted*/, ULARGE_INTEGER* /*read*/,
                           ULARGE_INTEGER* /*written*/) {
    return E_NOTIMPL;
}

HRESULT ByteStream::Commit(DWORD /*flags*/) {
    return S_OK;
}

HRESULT ByteStream::Revert() {
    return S_OK;
}

HRESULT ByteStream::LockRegion(ULARGE_INTEGER /*at*/, ULARGE_INTEGER /*count*/, DWORD /*kind*/) {
    return STG_E_INVALIDFUNCTION;
}

HRESULT ByteStream::UnlockRegion(ULARGE_INTEGER /*at*/, ULARGE_INTEGER /*count*/, DWORD /*kind*/) {
    return STG_E_INVALIDFUNCTION;
}

HRESULT ByteStream::Stat(STATSTG* description, DWORD /*flags*/) {
    if (description == nullptr) {
        return STG_E_INVALIDPOINTER;
    }
    *description = {};
    description->type = STGTY_STREAM;
    description->cbSize.QuadPart = static_cast<ULONGLONG>(size);
    return S_OK;
}

HRESULT ByteStream::Clone(IStream** copy) {
    if (copy != nullptr) {
        *copy = nullptr;
    }
    return E_NOTIMPL;
}

}
