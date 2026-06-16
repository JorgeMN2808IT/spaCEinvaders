# Distributed under the OSI-approved BSD 3-Clause License.  See accompanying
# file LICENSE.rst or https://cmake.org/licensing for details.

cmake_minimum_required(VERSION ${CMAKE_VERSION}) # this file comes with cmake

# If CMAKE_DISABLE_SOURCE_CHANGES is set to true and the source directory is an
# existing directory in our source tree, calling file(MAKE_DIRECTORY) on it
# would cause a fatal error, even though it would be a no-op.
if(NOT EXISTS "C:/Users/Usurio/Documents/pico-sdk-2/tools/pioasm")
  file(MAKE_DIRECTORY "C:/Users/Usurio/Documents/pico-sdk-2/tools/pioasm")
endif()
file(MAKE_DIRECTORY
  "C:/Users/Usurio/Documents/Proyecto_Java-C_control_integrado/pico-control/build/pioasm"
  "C:/Users/Usurio/Documents/Proyecto_Java-C_control_integrado/pico-control/build/pioasm-install"
  "C:/Users/Usurio/Documents/Proyecto_Java-C_control_integrado/pico-control/build/pico-sdk/src/rp2_common/pico_cyw43_driver/pioasm/tmp"
  "C:/Users/Usurio/Documents/Proyecto_Java-C_control_integrado/pico-control/build/pico-sdk/src/rp2_common/pico_cyw43_driver/pioasm/src/pioasmBuild-stamp"
  "C:/Users/Usurio/Documents/Proyecto_Java-C_control_integrado/pico-control/build/pico-sdk/src/rp2_common/pico_cyw43_driver/pioasm/src"
  "C:/Users/Usurio/Documents/Proyecto_Java-C_control_integrado/pico-control/build/pico-sdk/src/rp2_common/pico_cyw43_driver/pioasm/src/pioasmBuild-stamp"
)

set(configSubDirs )
foreach(subDir IN LISTS configSubDirs)
    file(MAKE_DIRECTORY "C:/Users/Usurio/Documents/Proyecto_Java-C_control_integrado/pico-control/build/pico-sdk/src/rp2_common/pico_cyw43_driver/pioasm/src/pioasmBuild-stamp/${subDir}")
endforeach()
if(cfgdir)
  file(MAKE_DIRECTORY "C:/Users/Usurio/Documents/Proyecto_Java-C_control_integrado/pico-control/build/pico-sdk/src/rp2_common/pico_cyw43_driver/pioasm/src/pioasmBuild-stamp${cfgdir}") # cfgdir has leading slash
endif()
