cmake_minimum_required(VERSION 3.10.2)
project(term)

set(SRC_DIR ${CMAKE_SOURCE_DIR}/src/main/cpp)
set(TERM term)
set(EXEC exec)

find_library(LOG log)

file(GLOB_RECURSE TERM_CORE_FILES
        ${SRC_DIR}/term/*.*)
add_library(${TERM} SHARED ${TERM_CORE_FILES})
target_link_libraries(${TERM} ${LOG})

file(GLOB_RECURSE EXEC_CORE_FILES
        ${SRC_DIR}/exec/*.*)
add_library(${EXEC} SHARED ${EXEC_CORE_FILES})
target_link_libraries(${EXEC} ${LOG})