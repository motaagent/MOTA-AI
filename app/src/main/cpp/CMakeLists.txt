cmake_minimum_required(VERSION 3.22)
project(motaspeak C CXX)

include(FetchContent)
set(BUILD_SHARED_LIBS OFF)
set(BUILD_TESTING OFF)
set(CMAKE_POSITION_INDEPENDENT_CODE ON)
set(USE_ASYNC OFF CACHE BOOL "" FORCE)
set(USE_MBROLA OFF CACHE BOOL "" FORCE)
set(USE_LIBPCAUDIO OFF CACHE BOOL "" FORCE)

# eSpeak NG 1.52.0, GPL-3.0. Its phoneme data is in assets/swara/espeak-ng-data.
FetchContent_Declare(espeak
    GIT_REPOSITORY https://github.com/espeak-ng/espeak-ng.git
    GIT_TAG 4870adfa25b1a32b4361592f1be8a40337c58d6c)
FetchContent_GetProperties(espeak)
if(NOT espeak_POPULATED)
    FetchContent_Populate(espeak)
    # EXCLUDE_FROM_ALL: the data tools cannot run while building for a phone.
    add_subdirectory(${espeak_SOURCE_DIR} ${espeak_BINARY_DIR} EXCLUDE_FROM_ALL)
endif()

add_library(motaspeak SHARED motaspeak.c)
target_include_directories(motaspeak PRIVATE ${espeak_SOURCE_DIR}/src/include)
target_link_libraries(motaspeak PRIVATE espeak-ng)
