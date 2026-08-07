#include <iostream>
#include <string>
#include <winhttp.h>

#pragma comment(lib, "winhttp.lib")

int main() {
    std::string username = "3ar4t";
    std::string password = "password";
    std::string hwid = "test";
    
    HINTERNET hSession = WinHttpOpen(L"ArcadiumGuard/1.0", WINHTTP_ACCESS_TYPE_DEFAULT_PROXY, WINHTTP_NO_PROXY_NAME, WINHTTP_NO_PROXY_BYPASS, 0);
    HINTERNET hConnect = WinHttpConnect(hSession, L"156.239.227.107", 3000, 0);
    HINTERNET hRequest = WinHttpOpenRequest(hConnect, L"POST", L"/api/auth/login", NULL, WINHTTP_NO_REFERER, WINHTTP_DEFAULT_ACCEPT_TYPES, 0);
    
    std::string body = "{\"username\":\"" + username + "\",\"password\":\"" + password + "\",\"hwid\":\"" + hwid + "\"}";
    LPCWSTR headers = L"Content-Type: application/json\r\n";
    BOOL bResults = WinHttpSendRequest(hRequest, headers, -1L, (LPVOID)body.c_str(), body.length(), body.length(), 0);
    
    if (bResults) {
        bResults = WinHttpReceiveResponse(hRequest, NULL);
        if (bResults) {
            DWORD dwSize = 0;
            DWORD dwDownloaded = 0;
            std::string responseData = "";
            do {
                dwSize = 0;
                WinHttpQueryDataAvailable(hRequest, &dwSize);
                if (!dwSize) break;
                char* pszOutBuffer = new char[dwSize + 1];
                ZeroMemory(pszOutBuffer, dwSize + 1);
                WinHttpReadData(hRequest, (LPVOID)pszOutBuffer, dwSize, &dwDownloaded);
                responseData += std::string(pszOutBuffer, dwDownloaded);
                delete[] pszOutBuffer;
            } while (dwSize > 0);
            std::cout << "Response: " << responseData << std::endl;
        } else {
            std::cout << "WinHttpReceiveResponse failed: " << GetLastError() << std::endl;
        }
    } else {
        std::cout << "WinHttpSendRequest failed: " << GetLastError() << std::endl;
    }
    return 0;
}
