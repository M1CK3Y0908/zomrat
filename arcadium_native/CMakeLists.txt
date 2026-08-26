cmake_minimum_required(VERSION 3.15)
project(ArcadiumGuard)

set(CMAKE_MSVC_RUNTIME_LIBRARY "MultiThreaded$<$<CONFIG:Debug>:Debug>")


# Standard C++17
set(CMAKE_CXX_STANDARD 17)
set(CMAKE_CXX_STANDARD_REQUIRED ON)

if (MSVC)
    add_compile_options(/utf-8)
endif()


# Find JNI
find_package(JNI REQUIRED)

# Add JSON library (header-only nlohmann/json)
# Assuming we will download it into src/json.hpp
include_directories(include)
include_directories(${JNI_INCLUDE_DIRS})

# The DLL source files
add_library(arcadium_guard SHARED
    src/main.cpp
    src/network_client.cpp
    src/watchdog.cpp
    src/hwid.cpp
    src/login_gui.cpp
    src/imgui/imgui.cpp
    src/imgui/imgui_draw.cpp
    src/imgui/imgui_tables.cpp
    src/imgui/imgui_widgets.cpp
    src/imgui/imgui_impl_win32.cpp
    src/imgui/imgui_impl_dx11.cpp
)

# Link Windows libraries needed for network and process scanning
target_link_libraries(arcadium_guard 
    winhttp.lib 
    ws2_32.lib 
    crypt32.lib 
    kernel32.lib 
    user32.lib
    d3d11.lib
    d3dcompiler.lib
)

# Rename output to arcadium_guard.dll
set_target_properties(arcadium_guard PROPERTIES PREFIX "")


