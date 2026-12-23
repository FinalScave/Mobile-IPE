cmake_minimum_required(VERSION 3.10)

project(ANotify)

set(SRC_DIR src/main/cpp)
include_directories(${SRC_DIR})
file(GLOB_RECURSE SOURCE_FILES ${SRC_DIR}/*.*)

# Android
if (ANDROID)
    find_library(LOG_LIB log)
    set(LINK_LIB ${LOG_LIB})
endif ()
message(${SOURCE_FILES})
add_library(${CMAKE_PROJECT_NAME} SHARED ${SOURCE_FILES})

target_link_libraries(${CMAKE_PROJECT_NAME} ${LINK_LIB})