import os

with open(r'D:\Google\OpenArcadium-main\arcadium_native\src\main.cpp', 'r', encoding='utf-8') as f:
    content = f.read()

content = content.replace("""    std::thread guiThread([localVer]() {
        ShowNativeLoginDialog(localVer);
    });
    guiThread.join();""", "    ShowNativeLoginDialog(localVer);")

with open(r'D:\Google\OpenArcadium-main\arcadium_native\src\main.cpp', 'w', encoding='utf-8') as f:
    f.write(content)
