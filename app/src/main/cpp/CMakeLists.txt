cmake_minimum_required(VERSION 3.22.1)
project(minehub_bridger_android LANGUAGES C CXX)

set(CMAKE_CXX_STANDARD 20)
set(CMAKE_CXX_STANDARD_REQUIRED ON)
set(CMAKE_CXX_EXTENSIONS OFF)
set(CMAKE_POSITION_INDEPENDENT_CODE ON)

set(BRIDGER_ROOT "${CMAKE_CURRENT_LIST_DIR}/bridger")
if(NOT EXISTS "${BRIDGER_ROOT}/src/core/include/bridger/core/structure.hpp")
    message(FATAL_ERROR "Bridger sources are missing. Run scripts/install_into_project.sh first.")
endif()
if(NOT EXISTS "${BRIDGER_ROOT}/third_party/leveldb-mcpe/include/leveldb/db.h")
    message(FATAL_ERROR "Bridger LevelDB source is missing from third_party/leveldb-mcpe.")
endif()

# These packages are built for arm64-android by the workflow's vcpkg step.
find_package(tl-expected CONFIG REQUIRED)
find_package(xxHash CONFIG REQUIRED)
find_package(spdlog CONFIG REQUIRED)
find_package(libdeflate CONFIG REQUIRED)
find_package(minizip-ng CONFIG REQUIRED)
find_package(ZLIB REQUIRED)

# LevelDB is Bridger's bundled Bedrock-compatible fork.
add_subdirectory("${BRIDGER_ROOT}/third_party" "${CMAKE_CURRENT_BINARY_DIR}/bridger-third-party")

function(bridger_android_library target source_dir include_dir)
    file(GLOB_RECURSE sources CONFIGURE_DEPENDS "${source_dir}/*.cpp")
    add_library(${target} STATIC ${sources})
    target_include_directories(${target} PUBLIC "${include_dir}")
    target_compile_features(${target} PUBLIC cxx_std_20)
endfunction()

# Core's upstream parallel.cpp requires oneTBB. World creation does not need
# parallel execution, so the Android build supplies a sequential implementation.
file(GLOB_RECURSE BRIDGER_CORE_SOURCES CONFIGURE_DEPENDS "${BRIDGER_ROOT}/src/core/*.cpp")
list(FILTER BRIDGER_CORE_SOURCES EXCLUDE REGEX "/parallel\\.cpp$")
list(APPEND BRIDGER_CORE_SOURCES "${CMAKE_CURRENT_LIST_DIR}/parallel_android.cpp")
add_library(bridger_core STATIC ${BRIDGER_CORE_SOURCES})
target_include_directories(bridger_core PUBLIC "${BRIDGER_ROOT}/src/core/include")
target_compile_features(bridger_core PUBLIC cxx_std_20)
target_compile_definitions(bridger_core PUBLIC BRIDGER_VERSION_STRING="1.3.0")
target_link_libraries(bridger_core PUBLIC tl::expected PRIVATE xxHash::xxhash spdlog::spdlog)

file(GLOB_RECURSE BRIDGER_PLATFORM_SOURCES CONFIGURE_DEPENDS "${BRIDGER_ROOT}/src/platform/*.cpp")
list(FILTER BRIDGER_PLATFORM_SOURCES EXCLUDE REGEX "/win32/")
add_library(bridger_platform STATIC ${BRIDGER_PLATFORM_SOURCES})
target_include_directories(bridger_platform PUBLIC "${BRIDGER_ROOT}/src/platform/include")
target_include_directories(bridger_platform PUBLIC "${BRIDGER_ROOT}/src/core/include")
target_compile_features(bridger_platform PUBLIC cxx_std_20)
target_link_libraries(bridger_platform PUBLIC bridger_core PRIVATE ${CMAKE_DL_LIBS})

file(GLOB_RECURSE BRIDGER_IO_SOURCES CONFIGURE_DEPENDS "${BRIDGER_ROOT}/src/io/*.cpp")
add_library(bridger_io STATIC ${BRIDGER_IO_SOURCES})
target_include_directories(bridger_io PUBLIC "${BRIDGER_ROOT}/src/io/include")
target_include_directories(bridger_io PUBLIC "${BRIDGER_ROOT}/src/core/include")
target_include_directories(bridger_io PUBLIC "${BRIDGER_ROOT}/src/platform/include")
target_compile_features(bridger_io PUBLIC cxx_std_20)
target_link_libraries(bridger_io
    PUBLIC bridger_core bridger_platform
    PRIVATE libdeflate::libdeflate_static MINIZIP::minizip-ng)

file(GLOB_RECURSE BRIDGER_FORMAT_SOURCES CONFIGURE_DEPENDS "${BRIDGER_ROOT}/src/formats/*.cpp")
list(FILTER BRIDGER_FORMAT_SOURCES EXCLUDE REGEX "/java/")
add_library(bridger_formats STATIC ${BRIDGER_FORMAT_SOURCES})
target_include_directories(bridger_formats PUBLIC "${BRIDGER_ROOT}/src/formats/include")
target_include_directories(bridger_formats PUBLIC "${BRIDGER_ROOT}/src/core/include")
target_include_directories(bridger_formats PUBLIC "${BRIDGER_ROOT}/src/platform/include")
target_include_directories(bridger_formats PUBLIC "${BRIDGER_ROOT}/src/io/include")
target_compile_features(bridger_formats PUBLIC cxx_std_20)
target_link_libraries(bridger_formats PUBLIC bridger_core bridger_platform bridger_io PRIVATE leveldb::mcpe)

file(GLOB_RECURSE BRIDGER_TRANSLATE_SOURCES CONFIGURE_DEPENDS "${BRIDGER_ROOT}/src/translate/*.cpp")
file(GLOB_RECURSE BRIDGER_GENERATED_RESOURCES CONFIGURE_DEPENDS "${CMAKE_CURRENT_LIST_DIR}/generated/*.cpp")
if(NOT BRIDGER_GENERATED_RESOURCES)
    message(FATAL_ERROR "Embedded Bridger resources are missing. Run scripts/generate_embedded_resources.py before Gradle.")
endif()
add_library(bridger_translate STATIC ${BRIDGER_TRANSLATE_SOURCES} ${BRIDGER_GENERATED_RESOURCES})
target_include_directories(bridger_translate PUBLIC "${BRIDGER_ROOT}/src/translate/include")
target_include_directories(bridger_translate PUBLIC "${BRIDGER_ROOT}/src/core/include")
target_include_directories(bridger_translate PUBLIC "${BRIDGER_ROOT}/src/platform/include")
target_include_directories(bridger_translate PUBLIC "${BRIDGER_ROOT}/src/io/include")
target_compile_features(bridger_translate PUBLIC cxx_std_20)
target_link_libraries(bridger_translate PUBLIC bridger_core bridger_platform bridger_io)

add_library(bridger_native SHARED BridgerNative.cpp)
target_compile_features(bridger_native PRIVATE cxx_std_20)
target_include_directories(bridger_native PRIVATE
    "${BRIDGER_ROOT}/src/core/include"
    "${BRIDGER_ROOT}/src/platform/include"
    "${BRIDGER_ROOT}/src/io/include"
    "${BRIDGER_ROOT}/src/formats/include"
    "${BRIDGER_ROOT}/src/translate/include")
target_link_libraries(bridger_native PRIVATE bridger_formats bridger_translate)
