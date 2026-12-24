#
# Copyright 2026 Davils
#
# Licensed under the Apache License, Version 2.0 (the "License");
# you may not use this file except in compliance with the License.
# You may obtain a copy of the License at
#
#     http://www.apache.org/licenses/LICENSE-2.0
#
# Unless required by applicable law or agreed to in writing, software
# distributed under the License is distributed on an "AS IS" BASIS,
# WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
# See the License for the specific language governing permissions and
# limitations under the License.
#


include_guard(GLOBAL)

function(kiro_harden_windows target)
    if(NOT CMAKE_CXX_COMPILER_ID STREQUAL "MSVC")
        message(FATAL_ERROR "The native library of kiro is built with MSVC only, so that control flow guard and Spectre mitigation apply.")
    endif()
    set_target_properties(${target} PROPERTIES
        CXX_STANDARD 20
        CXX_STANDARD_REQUIRED ON
        CXX_EXTENSIONS OFF
        MSVC_RUNTIME_LIBRARY "MultiThreaded"
    )
    target_compile_options(${target} PRIVATE /W4 /WX /external:W0 /permissive- /sdl /guard:cf /Qspectre /utf-8 /EHsc)
    target_compile_definitions(${target} PRIVATE
        UNICODE
        _UNICODE
        WIN32_LEAN_AND_MEAN
        NOMINMAX
        _WIN32_WINNT=0x0A00
    )
    target_link_options(${target} PRIVATE /DYNAMICBASE /HIGHENTROPYVA /NXCOMPAT /GUARD:CF)
    kiro_harden_windows_architecture(${target})
    kiro_clang_tidy_windows(${target})
endfunction()

function(kiro_harden_windows_architecture target)
    if(CMAKE_CXX_COMPILER_ARCHITECTURE_ID STREQUAL "ARM64")
        target_compile_options(${target} PRIVATE /guard:signret)
        return()
    endif()
    target_link_options(${target} PRIVATE /CETCOMPAT)
endfunction()

function(kiro_clang_tidy_windows target)
    set(kiro_llvm_architecture x64)
    if(CMAKE_HOST_SYSTEM_PROCESSOR MATCHES "^(ARM64|arm64|aarch64)$")
        set(kiro_llvm_architecture ARM64)
    endif()
    find_program(KIRO_CLANG_TIDY clang-tidy
        HINTS "$ENV{VCINSTALLDIR}Tools/Llvm/${kiro_llvm_architecture}/bin"
        REQUIRED
    )
    set(kiro_tidy_config "${PROJECT_SOURCE_DIR}/src/windows/.clang-tidy")
    set_target_properties(${target} PROPERTIES
        CXX_CLANG_TIDY "${KIRO_CLANG_TIDY};--config-file=${kiro_tidy_config};--extra-arg=/EHsc"
    )
endfunction()
