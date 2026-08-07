#include "arcadium_guard.h"
#include <winhttp.h>
#include "../include/json.hpp"
#include <iostream>
#include <mutex>
#include <thread>
#include <map>

#pragma comment(lib, "winhttp.lib")

using json = nlohmann::json;

std::atomic<uint64_t> g_validationToken{0};
std::string g_userRole = "User";
std::string g_motd = "Loading...";

std::mutex g_syncMutex;
json g_syncedPlayers = json::object();

std::mutex g_authMutex;
std::string g_authToken = "";
int g_currentUid = -1;
int g_currentPoints = 0;
std::string g_currentUsername = "";
std::string g_currentAvatarPath = "";

std::string SendAuthRequest(const std::wstring& method, const std::wstring& path, const std::string& body = "");
void HeartbeatThread();

bool DoLogin(const std::string& username, const std::string& password) {
    std::string hwid = GetNativeHWID();
    json req = {
        {"username", username},
        {"password", password},
        {"hwid", hwid}
    };
    std::string body = req.dump();
    
    HINTERNET hSession = WinHttpOpen(L"ArcadiumGuard/1.0", WINHTTP_ACCESS_TYPE_DEFAULT_PROXY, WINHTTP_NO_PROXY_NAME, WINHTTP_NO_PROXY_BYPASS, 0);
    if(hSession) {
        HINTERNET hConnect = WinHttpConnect(hSession, L"156.239.227.107", 3000, 0);
        if(hConnect) {
            HINTERNET hReq = WinHttpOpenRequest(hConnect, L"POST", L"/api/auth/login", NULL, WINHTTP_NO_REFERER, WINHTTP_DEFAULT_ACCEPT_TYPES, 0);
            if(hReq) {
                std::wstring headers = L"Content-Type: application/json\r\n";
                if(WinHttpSendRequest(hReq, headers.c_str(), -1L, (LPVOID)body.c_str(), body.length(), body.length(), 0) && WinHttpReceiveResponse(hReq, NULL)) {
                    std::string data = "";
                    DWORD size = 0, down = 0;
                    do {
                        size = 0; WinHttpQueryDataAvailable(hReq, &size);
                        if(size > 0) {
                            char* buf = new char[size + 1]; ZeroMemory(buf, size + 1);
                            WinHttpReadData(hReq, buf, size, &down);
                            data += buf; delete[] buf;
                        }
                    } while(size > 0);
                    
                    try {
                        json j = json::parse(data);
                        
                        // Debug log server response
                        FILE* f = fopen("C:\\ARC\\login_debug.log", "a");
                        if(f) { fprintf(f, "Server response: %s\n", data.c_str()); fclose(f); }
                        
                        if(j["success"] == true) {
                            std::string token = j["token"];
                            {
                                std::lock_guard<std::mutex> lock(g_authMutex);
                                g_authToken = token;
                            }
                            
                            // Parse JWT to extract user info
                            size_t dot1 = token.find('.');
                            size_t dot2 = token.find('.', dot1 + 1);
                            if (dot1 != std::string::npos && dot2 != std::string::npos) {
                                std::string payload = token.substr(dot1 + 1, dot2 - dot1 - 1);
                                for (char& c : payload) {
                                    if (c == '-') c = '+';
                                    else if (c == '_') c = '/';
                                }
                                while (payload.length() % 4 != 0) payload += '=';
                                
                                DWORD outLen = 0;
                                if (CryptStringToBinaryA(payload.c_str(), payload.length(), CRYPT_STRING_BASE64, NULL, &outLen, NULL, NULL)) {
                                    std::string decoded(outLen, '\0');
                                    if (CryptStringToBinaryA(payload.c_str(), payload.length(), CRYPT_STRING_BASE64, (BYTE*)decoded.data(), &outLen, NULL, NULL)) {
                                        try {
                                            json jwtJson = json::parse(decoded);
                                            g_currentUid = jwtJson.value("id", -1);
                                            g_currentUsername = jwtJson.value("username", "");
                                            g_userRole = jwtJson.value("role", "User");
                                        } catch(...) {}
                                    }
                                }
                            }
                            
                            // Fetch real points and avatar_path from profile API
                            std::string profileRes = SendAuthRequest(L"GET", L"/api/user/profile");
                            try {
                                json p = json::parse(profileRes);
                                if(p["success"] == true && p.contains("profile")) {
                                    g_currentPoints = p["profile"].value("points", 0);
                                    g_currentAvatarPath = p["profile"].value("avatar_path", "");
                                } else {
                                    g_currentPoints = 0;
                                    g_currentAvatarPath = "";
                                }
                            } catch(...) {
                                g_currentPoints = 0;
                                g_currentAvatarPath = "";
                            }
                            
                            g_validationToken = 0xDEADBEEFCAFEBABE;
                            
                            std::thread hb(HeartbeatThread);
                            hb.detach();
                            
                            WinHttpCloseHandle(hReq);
                            WinHttpCloseHandle(hConnect);
                            WinHttpCloseHandle(hSession);
                            return true;
                        }
                    } catch(const std::exception& e) {
                        FILE* f = fopen("C:\\ARC\\login_debug.log", "a");
                        if(f) { fprintf(f, "JSON parse error: %s\n", e.what()); fclose(f); }
                    }
                } else {
                    FILE* f = fopen("C:\\ARC\\login_debug.log", "a");
                    if(f) { fprintf(f, "WinHttpSendRequest or ReceiveResponse failed: %lu\n", GetLastError()); fclose(f); }
                }
                WinHttpCloseHandle(hReq);
            } else {
                FILE* f = fopen("C:\\ARC\\login_debug.log", "a");
                if(f) { fprintf(f, "WinHttpOpenRequest failed: %lu\n", GetLastError()); fclose(f); }
            }
            WinHttpCloseHandle(hConnect);
        } else {
            FILE* f = fopen("C:\\ARC\\login_debug.log", "a");
            if(f) { fprintf(f, "WinHttpConnect failed: %lu\n", GetLastError()); fclose(f); }
        }
        WinHttpCloseHandle(hSession);
    } else {
        FILE* f = fopen("C:\\ARC\\login_debug.log", "a");
        if(f) { fprintf(f, "WinHttpOpen failed: %lu\n", GetLastError()); fclose(f); }
    }
    return false;
}

std::string GetMOTD() {
    return "Native MOTD loaded securely.";
}

std::string GetUserRole() {
    return g_userRole;
}

std::string GetAnnouncement() {
    std::string ann = "";
    HINTERNET hSession = WinHttpOpen(L"ArcadiumGuard/1.0", WINHTTP_ACCESS_TYPE_DEFAULT_PROXY, WINHTTP_NO_PROXY_NAME, WINHTTP_NO_PROXY_BYPASS, 0);
    if(hSession) {
        HINTERNET hConnect = WinHttpConnect(hSession, L"156.239.227.107", 3000, 0);
        if(hConnect) {
            HINTERNET hReq = WinHttpOpenRequest(hConnect, L"GET", L"/api/public/announcement", NULL, WINHTTP_NO_REFERER, WINHTTP_DEFAULT_ACCEPT_TYPES, 0);
            if(hReq) {
                if(WinHttpSendRequest(hReq, WINHTTP_NO_ADDITIONAL_HEADERS, 0, WINHTTP_NO_REQUEST_DATA, 0, 0, 0) && WinHttpReceiveResponse(hReq, NULL)) {
                    std::string data = "";
                    DWORD size = 0, down = 0;
                    do {
                        size = 0; WinHttpQueryDataAvailable(hReq, &size);
                        if(size > 0) {
                            char* buf = new char[size + 1]; ZeroMemory(buf, size + 1);
                            WinHttpReadData(hReq, buf, size, &down);
                            data += buf; delete[] buf;
                        }
                    } while(size > 0);
                    try {
                        json j = json::parse(data);
                        if(j["success"] == true) ann = j["announcement"].get<std::string>();
                    } catch(...) {}
                }
                WinHttpCloseHandle(hReq);
            }
            WinHttpCloseHandle(hConnect);
        }
        WinHttpCloseHandle(hSession);
    }
    return ann;
}

std::string GetRequiredVersion() {
    std::string ver = "";
    HINTERNET hSession = WinHttpOpen(L"ArcadiumGuard/1.0", WINHTTP_ACCESS_TYPE_DEFAULT_PROXY, WINHTTP_NO_PROXY_NAME, WINHTTP_NO_PROXY_BYPASS, 0);
    if(hSession) {
        HINTERNET hConnect = WinHttpConnect(hSession, L"156.239.227.107", 3000, 0);
        if(hConnect) {
            HINTERNET hReq = WinHttpOpenRequest(hConnect, L"GET", L"/api/public/version", NULL, WINHTTP_NO_REFERER, WINHTTP_DEFAULT_ACCEPT_TYPES, 0);
            if(hReq) {
                if(WinHttpSendRequest(hReq, WINHTTP_NO_ADDITIONAL_HEADERS, 0, WINHTTP_NO_REQUEST_DATA, 0, 0, 0) && WinHttpReceiveResponse(hReq, NULL)) {
                    std::string data = "";
                    DWORD size = 0, down = 0;
                    do {
                        size = 0; WinHttpQueryDataAvailable(hReq, &size);
                        if(size > 0) {
                            char* buf = new char[size + 1]; ZeroMemory(buf, size + 1);
                            WinHttpReadData(hReq, buf, size, &down);
                            data += buf; delete[] buf;
                        }
                    } while(size > 0);
                    try {
                        json j = json::parse(data);
                        if(j["success"] == true) ver = j["client_version"].get<std::string>();
                    } catch(...) {}
                }
                WinHttpCloseHandle(hReq);
            }
            WinHttpCloseHandle(hConnect);
        }
        WinHttpCloseHandle(hSession);
    }
    return ver;
}


std::string SendAuthRequest(const std::wstring& method, const std::wstring& path, const std::string& body) {
    std::string result = "";
    std::string token = GetAuthToken();
    if (token.empty()) return result;
    HINTERNET hSession = WinHttpOpen(L"ArcadiumGuard/1.0", WINHTTP_ACCESS_TYPE_DEFAULT_PROXY, WINHTTP_NO_PROXY_NAME, WINHTTP_NO_PROXY_BYPASS, 0);
    if(hSession) {
        HINTERNET hConnect = WinHttpConnect(hSession, L"156.239.227.107", 3000, 0);
        if(hConnect) {
            HINTERNET hReq = WinHttpOpenRequest(hConnect, method.c_str(), path.c_str(), NULL, WINHTTP_NO_REFERER, WINHTTP_DEFAULT_ACCEPT_TYPES, 0);
            if(hReq) {
                std::wstring authHeader = L"Authorization: Bearer " + std::wstring(token.begin(), token.end()) + L"\r\n";
                if(body.length() > 0) authHeader += L"Content-Type: application/json\r\n";
                
                LPCWSTR pHeaders = authHeader.c_str();
                DWORD dwHeadersLen = -1L;
                LPVOID pData = body.length() > 0 ? (LPVOID)body.c_str() : WINHTTP_NO_REQUEST_DATA;
                DWORD dwDataLen = body.length();
                
                if(WinHttpSendRequest(hReq, pHeaders, dwHeadersLen, pData, dwDataLen, dwDataLen, 0) && WinHttpReceiveResponse(hReq, NULL)) {
                    DWORD size = 0, down = 0;
                    do {
                        size = 0; WinHttpQueryDataAvailable(hReq, &size);
                        if(size > 0) {
                            char* buf = new char[size + 1]; ZeroMemory(buf, size + 1);
                            WinHttpReadData(hReq, buf, size, &down);
                            result += buf; delete[] buf;
                        }
                    } while(size > 0);
                }
                WinHttpCloseHandle(hReq);
            }
            WinHttpCloseHandle(hConnect);
        }
        WinHttpCloseHandle(hSession);
    }
    return result;
}

bool UploadConfig(const std::string& name, const std::string& content) {
    json j = {{"name", name}, {"content", content}};
    std::string res = SendAuthRequest(L"POST", L"/api/client/configs/upload", j.dump());
    try { return json::parse(res)["success"] == true; } catch(...) { return false; }
}

std::string DownloadConfig(const std::string& name) {
    std::string res = SendAuthRequest(L"GET", std::wstring(L"/api/client/configs/download?name=") + std::wstring(name.begin(), name.end()));
    try { json j = json::parse(res); if(j["success"] == true) return j["content"].get<std::string>(); } catch(...) {}
    return "";
}

bool DeleteConfig(const std::string& name) {
    json j = {{"name", name}};
    std::string res = SendAuthRequest(L"POST", L"/api/client/configs/delete", j.dump());
    try { return json::parse(res)["success"] == true; } catch(...) { return false; }
}

int GetConfigCount() {
    std::string res = SendAuthRequest(L"GET", L"/api/client/configs/count");
    try { json j = json::parse(res); if(j["success"] == true) return j["count"].get<int>(); } catch(...) {}
    return 0;
}

std::string GetConfigNamesJson() {
    return SendAuthRequest(L"GET", L"/api/client/configs/names");
}

std::string GetConfigInfoJson(const std::string& name) {
    return SendAuthRequest(L"GET", std::wstring(L"/api/client/configs/info?name=") + std::wstring(name.begin(), name.end()));
}

std::string GetConfigTime(const std::string& name) {
    std::string res = SendAuthRequest(L"GET", std::wstring(L"/api/client/configs/time?name=") + std::wstring(name.begin(), name.end()));
    try { json j = json::parse(res); if(j["success"] == true) return j["time"].get<std::string>(); } catch(...) {}
    return "";
}

void HeartbeatThread() {
    while(true) {
        std::this_thread::sleep_for(std::chrono::seconds(60));
        
        std::string res = SendAuthRequest(L"POST", L"/api/client/heartbeat");
        if (res.empty()) {
            g_validationToken = 0; // Trigger crash
            break;
        }
        
        try {
            json j = json::parse(res);
            if (j["success"] == true) {
                g_validationToken = 0xDEADBEEFCAFEBABE;
            } else {
                g_validationToken = 0;
                break;
            }
        } catch(...) {
            g_validationToken = 0;
            break;
        }
    }
}

void SendIrcMessage(const std::string& msg) {
    // Send through WebSocket...
}

std::string GetSyncedPlayersJson() {
    std::lock_guard<std::mutex> lock(g_syncMutex);
    return g_syncedPlayers.dump();
}

uint64_t GetValidationToken() {
    return g_validationToken;
}

int GetCurrentUid() { return g_currentUid; }
int GetCurrentPoints() { return g_currentPoints; }
std::string GetCurrentUsername() { return g_currentUsername; }

std::string GetAuthToken() { return g_authToken; }
