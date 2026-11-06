cmake_minimum_required(VERSION 3.16)

# O nome do projeto define o nome do binario final: aquamonitor_iot.elf
# Ele e referenciado em wokwi.toml, mantenha os dois iguais.
include($ENV{IDF_PATH}/tools/cmake/project.cmake)
project(aquamonitor_iot)
