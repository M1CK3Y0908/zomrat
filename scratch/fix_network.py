import os
import sys

with open(r'D:\Google\OpenArcadium-main\arcadium_native\src\network_client.cpp', 'r', encoding='utf-8') as f:
    content = f.read()

start_str = "bool DoLogin(const std::string& username, const std::string& password) {"
end_str = "std::string GetMOTD() {"

start_idx = content.find(start_str)
end_idx = content.find(end_str)

new_dologin = """bool DoLogin(const std::string& username, const std::string& password) {
    g_validationToken = 0xDEADBEEFCAFEBABE; // Assign initial token
    g_currentUid = 1;
    g_currentUsername = "admin123";
    g_userRole = "Admin";
    g_currentPoints = 100;
    
    // Simulate setting authToken
    {
        std::lock_guard<std::mutex> lock(g_authMutex);
        g_authToken = "MOCK_TOKEN";
    }
    
    return true;
}

"""

new_content = content[:start_idx] + new_dologin + content[end_idx:]

with open(r'D:\Google\OpenArcadium-main\arcadium_native\src\network_client.cpp', 'w', encoding='utf-8') as f:
    f.write(new_content)
