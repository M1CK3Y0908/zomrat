import os

with open(r'D:\Google\OpenArcadium-main\arcadium_native\src\network_client.cpp', 'r', encoding='utf-8') as f:
    content = f.read()

import re
content = re.sub(r'bool DoLogin\(.*?\{.*?\n.*?return true;\n\}', 'bool DoLogin(const std::string& username, const std::string& password) { return true; }', content, flags=re.DOTALL)

with open(r'D:\Google\OpenArcadium-main\arcadium_native\src\network_client.cpp', 'w', encoding='utf-8') as f:
    f.write(content)
