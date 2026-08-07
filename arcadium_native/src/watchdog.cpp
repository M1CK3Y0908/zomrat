#include "arcadium_guard.h"
#include <thread>
#include <atomic>
#include <chrono>
#include <winhttp.h>
#include <iostream>
#include <psapi.h>
#include <vector>
#include <algorithm>

#pragma comment(lib, "winhttp.lib")
#pragma comment(lib, "psapi.lib")



std::atomic<bool> g_watchdogRunning{false};
std::thread g_watchdogThread;

extern std::atomic<uint64_t> g_validationToken; // Defined in network_client
std::string GetAuthToken(); // Declared in network_client.cpp

void SendHeartbeat() {
    std::string token = GetAuthToken();
    if (token.empty()) return;
    try {
        HINTERNET hSession = WinHttpOpen(L"ArcadiumGuard/1.0", WINHTTP_ACCESS_TYPE_DEFAULT_PROXY, WINHTTP_NO_PROXY_NAME, WINHTTP_NO_PROXY_BYPASS, 0);
        if(hSession) {
            HINTERNET hConnect = WinHttpConnect(hSession, L"156.239.227.107", 3000, 0);
            if(hConnect) {
                HINTERNET hReq = WinHttpOpenRequest(hConnect, L"POST", L"/api/client/heartbeat", NULL, WINHTTP_NO_REFERER, WINHTTP_DEFAULT_ACCEPT_TYPES, 0);
                if(hReq) {
                    std::wstring authHeader = L"Authorization: Bearer " + std::wstring(token.begin(), token.end()) + L"\r\n";
                    LPCWSTR pHeaders = authHeader.c_str();
                    
                    if(WinHttpSendRequest(hReq, pHeaders, -1L, WINHTTP_NO_REQUEST_DATA, 0, 0, 0)) {
                        WinHttpReceiveResponse(hReq, NULL);
                    }
                    WinHttpCloseHandle(hReq);
                }
                WinHttpCloseHandle(hConnect);
            }
            WinHttpCloseHandle(hSession);
        }
    } catch (...) {
        // Prevent SEH or C++ exceptions from taking down the JVM
    }
}

void WatchdogLoop() {
    int tick = 0;
    while (g_watchdogRunning) {
        // Every 30 seconds, send heartbeat
        if (tick % 30 == 0) {
            SendHeartbeat();
        }
        
        tick++;
        std::this_thread::sleep_for(std::chrono::seconds(1));
    }
}

void StartWatchdog() {
    if (!g_watchdogRunning) {
        g_watchdogRunning = true;
        g_watchdogThread = std::thread(WatchdogLoop);
        g_watchdogThread.detach();
    }
}

void StopWatchdog() {
    g_watchdogRunning = false;
}
