cmake_minimum_required(VERSION 3.13)

set(PICO_BOARD pico2_w)

include($ENV{PICO_SDK_PATH}/external/pico_sdk_import.cmake)

project(pico_control C CXX ASM)

set(CMAKE_C_STANDARD 11)
set(CMAKE_CXX_STANDARD 17)

pico_sdk_init()

add_executable(pico_control
    src/main.c
)

target_include_directories(pico_control PRIVATE
    src
)

target_link_libraries(pico_control
    pico_stdlib
    hardware_uart
)

pico_enable_stdio_usb(pico_control 1)
pico_enable_stdio_uart(pico_control 0)

pico_add_extra_outputs(pico_control)