import os
import re

with open(r'D:\Google\OpenArcadium-main\arcadium_native\CMakeLists.txt', 'r', encoding='utf-8') as f:
    content = f.read()

content = re.sub(r'set\(CMAKE_MSVC_RUNTIME_LIBRARY "MultiThreaded\$\<\$\<CONFIG:Debug\>:Debug\>"\)', '', content)
content = content.replace('project(ArcadiumGuard)', 'project(ArcadiumGuard)\n\nset(CMAKE_MSVC_RUNTIME_LIBRARY "MultiThreaded$<$<CONFIG:Debug>:Debug>")\n')

with open(r'D:\Google\OpenArcadium-main\arcadium_native\CMakeLists.txt', 'w', encoding='utf-8') as f:
    f.write(content)
