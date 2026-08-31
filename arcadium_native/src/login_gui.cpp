#define NOMINMAX
#pragma execution_character_set("utf-8")
#include "arcadium_guard.h"
#include <windows.h>
#include <d3d11.h>
#include <tchar.h>
#include <thread>
#include <string>
#include <vector>
#include <iostream>
#include <cmath>
#include <algorithm>
#include <shellapi.h>
#include <wincrypt.h>
#include <shlobj.h>
#include "ssl_jks.h"
#include "arcadium_definitions.h"

#include <winhttp.h>
#pragma comment(lib, "winhttp.lib")
#pragma comment(lib, "crypt32.lib")
#pragma comment(lib, "d3d11.lib")
#pragma comment(lib, "d3dcompiler.lib")

#include "imgui/imgui.h"
#include "imgui/imgui_internal.h"
#include "imgui/imgui_impl_win32.h"
#include "imgui/imgui_impl_dx11.h"

// ----------------------------------------------------------------------------------
// Global API & State Variables
// ----------------------------------------------------------------------------------
std::string cloudVersion = "";
std::string cloudNews = "";
bool apiFetchComplete = false;
bool needsUpdate = false;
bool g_handshakeSuccess = true;
int g_handshakeProgress = 0;
std::string g_handshakeStatusMsg = "正在建立安全通道...";

void FetchApiData(std::string localVer) {
    HINTERNET hSession = WinHttpOpen(L"Arcadium Client/1.0", WINHTTP_ACCESS_TYPE_DEFAULT_PROXY, WINHTTP_NO_PROXY_NAME, WINHTTP_NO_PROXY_BYPASS, 0);
    if (hSession) {
        HINTERNET hConnect = WinHttpConnect(hSession, L"156.239.227.107", 3000, 0);
        if (hConnect) {
            Sleep(350);
            
            // Handshake 5 times with server
            for (int i = 1; i <= 5; i++) {
                g_handshakeProgress = i;
                g_handshakeStatusMsg = "正在校验认证节点 (" + std::to_string(i) + "/5)...";
                
                HINTERNET hReq = WinHttpOpenRequest(hConnect, L"GET", L"/api/public/handshake", NULL, WINHTTP_NO_REFERER, WINHTTP_DEFAULT_ACCEPT_TYPES, 0);
                if (hReq) {
                    if (WinHttpSendRequest(hReq, WINHTTP_NO_ADDITIONAL_HEADERS, 0, WINHTTP_NO_REQUEST_DATA, 0, 0, 0) && WinHttpReceiveResponse(hReq, NULL)) {
                        DWORD sz = 0, dl = 0;
                        do {
                            WinHttpQueryDataAvailable(hReq, &sz);
                            if (sz > 0) {
                                char* buf = new char[sz];
                                WinHttpReadData(hReq, buf, sz, &dl);
                                delete[] buf;
                            }
                        } while (sz > 0);
                    } else {
                        g_handshakeSuccess = false;
                    }
                    WinHttpCloseHandle(hReq);
                } else {
                    g_handshakeSuccess = false;
                }
                
                if (!g_handshakeSuccess) {
                    g_handshakeStatusMsg = "连接认证服务器失败，请检查网络";
                    break;
                }
                Sleep(300);
            }
            if (g_handshakeSuccess) {
                g_handshakeStatusMsg = "连接成功，正在同步云端数据...";
            }
            
            // Fetch Version
            HINTERNET hRequestVer = WinHttpOpenRequest(hConnect, L"GET", L"/api/public/version", NULL, WINHTTP_NO_REFERER, WINHTTP_DEFAULT_ACCEPT_TYPES, 0);
            if (hRequestVer) {
                if (WinHttpSendRequest(hRequestVer, WINHTTP_NO_ADDITIONAL_HEADERS, 0, WINHTTP_NO_REQUEST_DATA, 0, 0, 0) && WinHttpReceiveResponse(hRequestVer, NULL)) {
                    DWORD size = 0;
                    DWORD downloaded = 0;
                    do {
                        size = 0;
                        if (!WinHttpQueryDataAvailable(hRequestVer, &size)) break;
                        if (size == 0) break;
                        char* outBuffer = new char[size + 1];
                        ZeroMemory(outBuffer, size + 1);
                        if (WinHttpReadData(hRequestVer, (LPVOID)outBuffer, size, &downloaded)) {
                            cloudVersion.append(outBuffer, downloaded);
                        }
                        delete[] outBuffer;
                    } while (size > 0);
                }
                WinHttpCloseHandle(hRequestVer);
            }

            // Fetch News
            HINTERNET hRequestNews = WinHttpOpenRequest(hConnect, L"GET", L"/api/public/announcement", NULL, WINHTTP_NO_REFERER, WINHTTP_DEFAULT_ACCEPT_TYPES, 0);
            if (hRequestNews) {
                if (WinHttpSendRequest(hRequestNews, WINHTTP_NO_ADDITIONAL_HEADERS, 0, WINHTTP_NO_REQUEST_DATA, 0, 0, 0) && WinHttpReceiveResponse(hRequestNews, NULL)) {
                    DWORD size = 0;
                    DWORD downloaded = 0;
                    do {
                        size = 0;
                        if (!WinHttpQueryDataAvailable(hRequestNews, &size)) break;
                        if (size == 0) break;
                        char* outBuffer = new char[size + 1];
                        ZeroMemory(outBuffer, size + 1);
                        if (WinHttpReadData(hRequestNews, (LPVOID)outBuffer, size, &downloaded)) {
                            cloudNews.append(outBuffer, downloaded);
                        }
                        delete[] outBuffer;
                    } while (size > 0);
                }
                WinHttpCloseHandle(hRequestNews);
            }
            WinHttpCloseHandle(hConnect);
        }
        WinHttpCloseHandle(hSession);
    }
    
    if (cloudVersion.empty()) g_handshakeSuccess = false;
    
    auto trim = [](std::string& s) {
        if (s.empty()) return;
        s.erase(s.find_last_not_of(" \n\r\t") + 1);
        s.erase(0, s.find_first_not_of(" \n\r\t"));
    };
    trim(cloudVersion);
    trim(cloudNews);

    // Parse version from JSON
    size_t verPos = cloudVersion.find("\"version\"");
    if (verPos != std::string::npos) {
        size_t colon = cloudVersion.find(":", verPos);
        if (colon != std::string::npos) {
            size_t quote1 = cloudVersion.find("\"", colon);
            if (quote1 != std::string::npos) {
                size_t quote2 = cloudVersion.find("\"", quote1 + 1);
                if (quote2 != std::string::npos) {
                    cloudVersion = cloudVersion.substr(quote1 + 1, quote2 - quote1 - 1);
                }
            }
        }
    }

    // Parse announcement from JSON
    size_t annPos = cloudNews.find("\"announcement\"");
    if (annPos != std::string::npos) {
        size_t colon = cloudNews.find(":", annPos);
        if (colon != std::string::npos) {
            size_t quote1 = cloudNews.find("\"", colon);
            if (quote1 != std::string::npos) {
                size_t quote2 = cloudNews.find("\"", quote1 + 1);
                if (quote2 != std::string::npos) {
                    cloudNews = cloudNews.substr(quote1 + 1, quote2 - quote1 - 1);
                }
            }
        }
    }
    
    size_t pos = 0;
    while ((pos = cloudNews.find("\\n", pos)) != std::string::npos) {
        cloudNews.replace(pos, 2, "\n");
        pos += 1;
    }
    pos = 0;
    while ((pos = cloudNews.find("\\t", pos)) != std::string::npos) {
        cloudNews.replace(pos, 2, "    ");
        pos += 4;
    }
    pos = 0;
    while ((pos = cloudNews.find("\\r", pos)) != std::string::npos) {
        cloudNews.replace(pos, 2, "");
    }

    if (cloudNews.empty()) {
        cloudNews = "欢迎使用 Arcadium 客户端。\n节点与安全服务运行正常。\n请关注官方最新更新动态。";
    }

    if (!cloudVersion.empty() && !localVer.empty() && cloudVersion != localVer) {
        needsUpdate = true;
    }
    apiFetchComplete = true;
}

// ----------------------------------------------------------------------------------
// Credential Persistence (DPAPI Encrypted)
// ----------------------------------------------------------------------------------
static bool rememberMe = false;
static bool autoLogin = false;

std::string GetAuthFilePath() {
    std::string dir = "C:\\arc.yuzaki.xyz";
    CreateDirectoryA(dir.c_str(), NULL);
    std::string userDir = dir + "\\UserData";
    CreateDirectoryA(userDir.c_str(), NULL);
    return userDir + "\\acc_token.dat";
}

void SaveCredentials(const std::string& user, const std::string& pass) {
    std::string authFile = GetAuthFilePath();
    if (authFile.empty()) return;

    if (!rememberMe) {
        DeleteFileA(authFile.c_str());
        return;
    }

    std::string data = user + "\n" + pass + "\n" + (rememberMe ? "1" : "0") + "\n" + (autoLogin ? "1" : "0");
    DATA_BLOB dataIn;
    dataIn.pbData = (BYTE*)data.c_str();
    dataIn.cbData = (DWORD)data.length() + 1;

    DATA_BLOB dataOut;
    if (CryptProtectData(&dataIn, L"ArcadiumAuth", NULL, NULL, NULL, 0, &dataOut)) {
        FILE* f = fopen(authFile.c_str(), "wb");
        if (f) {
            fwrite(dataOut.pbData, 1, dataOut.cbData, f);
            fclose(f);
        }
        LocalFree(dataOut.pbData);
    }
}

void LoadCredentials(char* userBuf, size_t userMax, char* passBuf, size_t passMax) {
    std::string authFile = GetAuthFilePath();
    if (authFile.empty()) return;

    FILE* f = fopen(authFile.c_str(), "rb");
    if (!f) return;

    fseek(f, 0, SEEK_END);
    long size = ftell(f);
    rewind(f);

    if (size <= 0) {
        fclose(f);
        return;
    }

    BYTE* encryptedData = new BYTE[size];
    fread(encryptedData, 1, size, f);
    fclose(f);

    DATA_BLOB dataIn;
    dataIn.pbData = encryptedData;
    dataIn.cbData = (DWORD)size;

    DATA_BLOB dataOut;
    if (CryptUnprotectData(&dataIn, NULL, NULL, NULL, NULL, 0, &dataOut)) {
        std::string data((char*)dataOut.pbData);
        std::vector<std::string> lines;
        size_t start = 0;
        while (start < data.length()) {
            size_t end = data.find('\n', start);
            if (end == std::string::npos) end = data.length();
            lines.push_back(data.substr(start, end - start));
            start = end + 1;
        }

        if (lines.size() >= 2) {
            strncpy(userBuf, lines[0].c_str(), userMax - 1);
            strncpy(passBuf, lines[1].c_str(), passMax - 1);
            rememberMe = true;
        }
        if (lines.size() >= 3) {
            rememberMe = (lines[2] == "1");
        }
        if (lines.size() >= 4) {
            autoLogin = (lines[3] == "1");
        }
        LocalFree(dataOut.pbData);
    }
    delete[] encryptedData;
}

// ----------------------------------------------------------------------------------
// DirectX 11 & Window Handles
// ----------------------------------------------------------------------------------
static ID3D11Device*            g_pd3dDevice = nullptr;
static ID3D11DeviceContext*     g_pd3dDeviceContext = nullptr;
static IDXGISwapChain*          g_pSwapChain = nullptr;
static ID3D11RenderTargetView*  g_mainRenderTargetView = nullptr;
static UINT                     g_ResizeWidth = 0, g_ResizeHeight = 0;

static ImFont* g_fontTitle = nullptr;
static ImFont* g_fontSubtitle = nullptr;
static ImFont* g_fontMedium = nullptr;
static ImFont* g_fontNormal = nullptr;
static ImFont* g_fontSmall = nullptr;

bool CreateDeviceD3D(HWND hWnd);
void CleanupDeviceD3D();
void CreateRenderTarget();
void CleanupRenderTarget();
LRESULT WINAPI WndProc(HWND hWnd, UINT msg, WPARAM wParam, LPARAM lParam);
extern IMGUI_IMPL_API LRESULT ImGui_ImplWin32_WndProcHandler(HWND hWnd, UINT msg, WPARAM wParam, LPARAM lParam);

// ----------------------------------------------------------------------------------
// Toast Notification Engine
// ----------------------------------------------------------------------------------
enum ToastType { TOAST_INFO, TOAST_SUCCESS, TOAST_ERROR, TOAST_WARNING };

struct Toast {
    std::string message;
    ToastType type;
    float timer;
    float maxTimer;
    float animProgress;
};

static std::vector<Toast> g_toasts;

void ShowToast(const std::string& msg, ToastType type, float duration = 3.0f) {
    Toast t;
    t.message = msg;
    t.type = type;
    t.timer = duration;
    t.maxTimer = duration;
    t.animProgress = 0.0f;
    g_toasts.push_back(t);
}

void RenderToasts(float windowW, float windowH) {
    ImDrawList* fgDrawList = ImGui::GetForegroundDrawList();
    float dt = ImGui::GetIO().DeltaTime;
    float startY = windowH - 24.0f;

    for (int i = (int)g_toasts.size() - 1; i >= 0; i--) {
        Toast& t = g_toasts[i];
        t.timer -= dt;

        if (t.timer <= 0.0f) {
            t.animProgress -= dt * 6.0f;
            if (t.animProgress <= 0.0f) {
                g_toasts.erase(g_toasts.begin() + i);
                continue;
            }
        } else {
            t.animProgress = (std::min)(1.0f, t.animProgress + dt * 6.0f);
        }

        float toastW = 320.0f;
        float toastH = 40.0f;
        float targetX = 24.0f;
        float currentX = targetX + (1.0f - t.animProgress) * -20.0f;
        float currentY = startY - toastH;
        startY -= (toastH + 8.0f) * t.animProgress;

        ImU32 bgColor = IM_COL32(18, 20, 26, (int)(250 * t.animProgress));
        ImU32 borderColor = IM_COL32(255, 255, 255, (int)(25 * t.animProgress));
        ImU32 tagColor = IM_COL32(94, 106, 210, (int)(255 * t.animProgress));

        if (t.type == TOAST_SUCCESS) {
            tagColor = IM_COL32(52, 199, 89, (int)(255 * t.animProgress));
        } else if (t.type == TOAST_ERROR) {
            tagColor = IM_COL32(239, 68, 68, (int)(255 * t.animProgress));
        } else if (t.type == TOAST_WARNING) {
            tagColor = IM_COL32(245, 158, 11, (int)(255 * t.animProgress));
        }

        fgDrawList->AddRectFilled(ImVec2(currentX, currentY), ImVec2(currentX + toastW, currentY + toastH), bgColor, 8.0f);
        fgDrawList->AddRect(ImVec2(currentX, currentY), ImVec2(currentX + toastW, currentY + toastH), borderColor, 8.0f, 0, 1.0f);
        
        // Status indicator dot
        fgDrawList->AddCircleFilled(ImVec2(currentX + 16, currentY + toastH * 0.5f), 4.0f, tagColor);

        // Text Message
        fgDrawList->AddText(g_fontNormal ? g_fontNormal : g_fontSmall, 13.0f, ImVec2(currentX + 30, currentY + 12), IM_COL32(240, 242, 246, (int)(255 * t.animProgress)), t.message.c_str());
    }
}

// ----------------------------------------------------------------------------------
// Modern Kinetic Loading Screen
// ----------------------------------------------------------------------------------
void DrawKineticLoading(ImDrawList* drawList, ImVec2 windowSize, float time, const char* statusMsg, int progress) {
    float cx = windowSize.x * 0.5f;
    float cy = windowSize.y * 0.44f;

    // Glowing Arcadium Logo Brand
    if (g_fontTitle) {
        const char* title = "ARCADIUM";
        ImVec2 tSz = g_fontTitle->CalcTextSizeA(26.0f, FLT_MAX, 0.0f, title);
        
        drawList->AddCircleFilled(ImVec2(cx, cy - 20), 45.0f, IM_COL32(94, 106, 210, 20));
        drawList->AddText(g_fontTitle, 26.0f, ImVec2(cx - tSz.x * 0.5f, cy - 35.0f), IM_COL32(245, 247, 252, 255), title);
    }

    // Laser Hairline Progress Bar
    float barW = 260.0f;
    float barH = 3.0f;
    float barX = cx - barW * 0.5f;
    float barY = cy + 25.0f;

    drawList->AddRectFilled(ImVec2(barX, barY), ImVec2(barX + barW, barY + barH), IM_COL32(255, 255, 255, 16), 2.0f);

    float targetRatio = (float)progress / 5.0f;
    if (targetRatio > 1.0f) targetRatio = 1.0f;
    if (targetRatio < 0.08f) targetRatio = 0.08f;

    float fillW = barW * targetRatio;
    drawList->AddRectFilled(ImVec2(barX, barY), ImVec2(barX + fillW, barY + barH), IM_COL32(94, 106, 210, 255), 2.0f);
    drawList->AddCircleFilled(ImVec2(barX + fillW, barY + barH * 0.5f), 3.5f, IM_COL32(140, 155, 255, 240));

    // Status Text
    if (statusMsg && g_fontNormal) {
        ImVec2 msgSz = g_fontNormal->CalcTextSizeA(13.0f, FLT_MAX, 0.0f, statusMsg);
        drawList->AddText(g_fontNormal, 13.0f, ImVec2(cx - msgSz.x * 0.5f, barY + 18.0f), IM_COL32(140, 145, 155, 255), statusMsg);
    }
}

// ----------------------------------------------------------------------------------
// Modern Dark Theme & Form Styling
// ----------------------------------------------------------------------------------
void SetupImGuiStyle() {
    ImGuiStyle& style = ImGui::GetStyle();
    
    style.Colors[ImGuiCol_WindowBg]         = ImVec4(14.0f/255.0f, 15.0f/255.0f, 19.0f/255.0f, 1.00f);
    style.Colors[ImGuiCol_ChildBg]          = ImVec4(18.0f/255.0f, 20.0f/255.0f, 25.0f/255.0f, 0.00f);
    style.Colors[ImGuiCol_PopupBg]          = ImVec4(20.0f/255.0f, 22.0f/255.0f, 28.0f/255.0f, 0.98f);
    style.Colors[ImGuiCol_Border]           = ImVec4(1.0f, 1.0f, 1.0f, 0.08f);
    
    // Inputs
    style.Colors[ImGuiCol_FrameBg]          = ImVec4(22.0f/255.0f, 24.0f/255.0f, 30.0f/255.0f, 1.00f);
    style.Colors[ImGuiCol_FrameBgHovered]   = ImVec4(28.0f/255.0f, 30.0f/255.0f, 38.0f/255.0f, 1.00f);
    style.Colors[ImGuiCol_FrameBgActive]    = ImVec4(34.0f/255.0f, 36.0f/255.0f, 46.0f/255.0f, 1.00f);
    
    // Typography
    style.Colors[ImGuiCol_Text]             = ImVec4(0.93f, 0.94f, 0.96f, 1.00f);
    style.Colors[ImGuiCol_TextDisabled]     = ImVec4(0.52f, 0.54f, 0.60f, 1.00f);
    
    // Primary Action (Linear Indigo #5E6AD2)
    style.Colors[ImGuiCol_Button]           = ImVec4(94.0f/255.0f, 106.0f/255.0f, 210.0f/255.0f, 1.00f);
    style.Colors[ImGuiCol_ButtonHovered]    = ImVec4(112.0f/255.0f, 124.0f/255.0f, 228.0f/255.0f, 1.00f);
    style.Colors[ImGuiCol_ButtonActive]     = ImVec4(78.0f/255.0f, 90.0f/255.0f, 190.0f/255.0f, 1.00f);
    
    style.Colors[ImGuiCol_CheckMark]        = ImVec4(0.95f, 0.96f, 1.00f, 1.0f);
    style.Colors[ImGuiCol_ScrollbarBg]      = ImVec4(14.0f/255.0f, 15.0f/255.0f, 19.0f/255.0f, 0.00f);
    style.Colors[ImGuiCol_ScrollbarGrab]    = ImVec4(45.0f/255.0f, 48.0f/255.0f, 60.0f/255.0f, 0.50f);
    style.Colors[ImGuiCol_ScrollbarGrabHovered] = ImVec4(60.0f/255.0f, 65.0f/255.0f, 80.0f/255.0f, 0.80f);
    style.Colors[ImGuiCol_ScrollbarGrabActive]  = ImVec4(94.0f/255.0f, 106.0f/255.0f, 210.0f/255.0f, 1.00f);
    
    style.WindowRounding    = 12.0f;
    style.ChildRounding     = 10.0f;
    style.FrameRounding     = 8.0f;
    style.PopupRounding     = 8.0f;
    style.GrabRounding      = 6.0f;
    style.ScrollbarRounding = 4.0f;
    
    style.ItemSpacing       = ImVec2(10, 10);
    style.FramePadding      = ImVec2(12, 9);
}

// ----------------------------------------------------------------------------------
// Device Lifecycle
// ----------------------------------------------------------------------------------
bool CreateDeviceD3D(HWND hWnd) {
    DXGI_SWAP_CHAIN_DESC sd;
    ZeroMemory(&sd, sizeof(sd));
    sd.BufferCount = 2;
    sd.BufferDesc.Width = 0;
    sd.BufferDesc.Height = 0;
    sd.BufferDesc.Format = DXGI_FORMAT_R8G8B8A8_UNORM;
    sd.BufferDesc.RefreshRate.Numerator = 60;
    sd.BufferDesc.RefreshRate.Denominator = 1;
    sd.Flags = DXGI_SWAP_CHAIN_FLAG_ALLOW_MODE_SWITCH;
    sd.BufferUsage = DXGI_USAGE_RENDER_TARGET_OUTPUT;
    sd.OutputWindow = hWnd;
    sd.SampleDesc.Count = 1;
    sd.SampleDesc.Quality = 0;
    sd.Windowed = TRUE;
    sd.SwapEffect = DXGI_SWAP_EFFECT_DISCARD;
    
    UINT createDeviceFlags = 0;
    D3D_FEATURE_LEVEL featureLevel;
    const D3D_FEATURE_LEVEL featureLevelArray[2] = { D3D_FEATURE_LEVEL_11_0, D3D_FEATURE_LEVEL_10_0 };
    HRESULT res = D3D11CreateDeviceAndSwapChain(nullptr, D3D_DRIVER_TYPE_HARDWARE, nullptr, createDeviceFlags, featureLevelArray, 2, D3D11_SDK_VERSION, &sd, &g_pSwapChain, &g_pd3dDevice, &featureLevel, &g_pd3dDeviceContext);
    if (res == DXGI_ERROR_UNSUPPORTED)
        res = D3D11CreateDeviceAndSwapChain(nullptr, D3D_DRIVER_TYPE_WARP, nullptr, createDeviceFlags, featureLevelArray, 2, D3D11_SDK_VERSION, &sd, &g_pSwapChain, &g_pd3dDevice, &featureLevel, &g_pd3dDeviceContext);
    if (res != S_OK) return false;
    CreateRenderTarget();
    return true;
}

void CleanupRenderTarget() {
    if (g_mainRenderTargetView) { g_mainRenderTargetView->Release(); g_mainRenderTargetView = nullptr; }
}

void CreateRenderTarget() {
    ID3D11Texture2D* pBackBuffer;
    g_pSwapChain->GetBuffer(0, IID_PPV_ARGS(&pBackBuffer));
    g_pd3dDevice->CreateRenderTargetView(pBackBuffer, nullptr, &g_mainRenderTargetView);
    pBackBuffer->Release();
}

void CleanupDeviceD3D() {
    CleanupRenderTarget();
    if (g_pSwapChain) { g_pSwapChain->Release(); g_pSwapChain = nullptr; }
    if (g_pd3dDeviceContext) { g_pd3dDeviceContext->Release(); g_pd3dDeviceContext = nullptr; }
    if (g_pd3dDevice) { g_pd3dDevice->Release(); g_pd3dDevice = nullptr; }
}

LRESULT WINAPI WndProc(HWND hWnd, UINT msg, WPARAM wParam, LPARAM lParam) {
    if (ImGui_ImplWin32_WndProcHandler(hWnd, msg, wParam, lParam))
        return true;
    switch (msg) {
    case WM_SIZE:
        if (wParam == SIZE_MINIMIZED) return 0;
        g_ResizeWidth = (UINT)LOWORD(lParam);
        g_ResizeHeight = (UINT)HIWORD(lParam);
        return 0;
    case WM_DESTROY:
        PostQuitMessage(0);
        return 0;
    }
    return DefWindowProc(hWnd, msg, wParam, lParam);
}

// ----------------------------------------------------------------------------------
// Main Dialog Entrypoint
// ----------------------------------------------------------------------------------
enum UIState {
    STATE_LOADING = 0,
    STATE_TRANSITION,
    STATE_UPDATE_REQUIRED,
    STATE_LOGIN
};

static bool isAuthenticating = false;
static bool loginSuccess = false;

void TriggerLogin(const std::string& u, const std::string& p, bool isAuto) {
    if (u.empty() || p.empty() || isAuthenticating) return;
    isAuthenticating = true;
    ShowToast(isAuto ? "正在自动登录..." : "正在验证登录凭据...", TOAST_INFO);

    std::thread([u, p]() {
        bool ok = DoLogin(u, p);
        if (ok) {
            SaveCredentials(u, p);

            // Extract ssl.jks certificate
            CreateDirectoryA("C:\\arc.yuzaki.xyz\\Assets", NULL);
            FILE* f = fopen("C:\\arc.yuzaki.xyz\\Assets\\ssl.jks", "wb");
            if (f) {
                fwrite(ssl_jks_data, 1, ssl_jks_size, f);
                fclose(f);
            }

            // Extract Lua API Type Definitions (arcadium.d.lua)
            CreateDirectoryA("C:\\arc.yuzaki.xyz", NULL);
            CreateDirectoryA("C:\\arc.yuzaki.xyz\\Lua", NULL);
            CreateDirectoryA("C:\\arc.yuzaki.xyz\\Lua\\definitions", NULL);
            FILE* fLuaDef = fopen("C:\\arc.yuzaki.xyz\\Lua\\definitions\\arcadium.d.lua", "wb");
            if (fLuaDef) {
                fwrite(g_ArcadiumTypeDefinitions, 1, strlen(g_ArcadiumTypeDefinitions), fLuaDef);
                fclose(fLuaDef);
            }

            loginSuccess = true;
            ShowToast("登录成功，正在进入客户端...", TOAST_SUCCESS);
        } else {
            loginSuccess = false;
            ShowToast("认证失败，账号或密码错误", TOAST_ERROR);
        }
        isAuthenticating = false;
    }).detach();
}

void ShowNativeLoginDialog(const char* localVersion) {
    WNDCLASSEXW wc = { sizeof(wc), CS_CLASSDC, WndProc, 0L, 0L, GetModuleHandle(nullptr), nullptr, nullptr, nullptr, nullptr, L"ArcadiumLogin", nullptr };
    ::RegisterClassExW(&wc);
    
    int screenWidth = GetSystemMetrics(SM_CXSCREEN);
    int screenHeight = GetSystemMetrics(SM_CYSCREEN);
    int windowWidth = 860;
    int windowHeight = 520;
    int xPos = (screenWidth - windowWidth) / 2;
    int yPos = (screenHeight - windowHeight) / 2;
    
    HWND hwnd = ::CreateWindowW(wc.lpszClassName, L"Arcadium Client", WS_POPUP | WS_VISIBLE, xPos, yPos, windowWidth, windowHeight, nullptr, nullptr, wc.hInstance, nullptr);
    
    if (!CreateDeviceD3D(hwnd)) {
        CleanupDeviceD3D();
        ::UnregisterClassW(wc.lpszClassName, wc.hInstance);
        return;
    }
    
    ::ShowWindow(hwnd, SW_SHOWDEFAULT);
    ::UpdateWindow(hwnd);
    
    IMGUI_CHECKVERSION();
    ImGui::CreateContext();
    ImGuiIO& io = ImGui::GetIO(); (void)io;
    
    SetupImGuiStyle();
    
    ImGui_ImplWin32_Init(hwnd);
    ImGui_ImplDX11_Init(g_pd3dDevice, g_pd3dDeviceContext);

    // Font Configuration
    ImFontConfig font_cfg;
    font_cfg.FontDataOwnedByAtlas = false;
    font_cfg.OversampleH = 2;
    font_cfg.OversampleV = 2;
    font_cfg.PixelSnapH = true;

    const char* fontPaths[] = {
        "C:\\Windows\\Fonts\\msyh.ttc",
        "C:\\Windows\\Fonts\\msyhbd.ttc",
        "C:\\Windows\\Fonts\\simhei.ttf",
        "C:\\Windows\\Fonts\\simsun.ttc",
        "C:\\Windows\\Fonts\\segoeui.ttf"
    };

    for (const char* path : fontPaths) {
        if (FILE* f = fopen(path, "rb")) {
            fclose(f);
            g_fontNormal   = io.Fonts->AddFontFromFileTTF(path, 14.0f, &font_cfg, io.Fonts->GetGlyphRangesChineseFull());
            g_fontTitle    = io.Fonts->AddFontFromFileTTF(path, 22.0f, &font_cfg, io.Fonts->GetGlyphRangesChineseFull());
            g_fontSubtitle = io.Fonts->AddFontFromFileTTF(path, 17.0f, &font_cfg, io.Fonts->GetGlyphRangesChineseFull());
            g_fontMedium   = io.Fonts->AddFontFromFileTTF(path, 15.0f, &font_cfg, io.Fonts->GetGlyphRangesChineseFull());
            g_fontSmall    = io.Fonts->AddFontFromFileTTF(path, 12.0f, &font_cfg, io.Fonts->GetGlyphRangesChineseFull());
            break;
        }
    }

    if (!g_fontNormal) g_fontNormal = io.Fonts->AddFontDefault();
    if (!g_fontTitle) g_fontTitle = g_fontNormal;
    if (!g_fontSubtitle) g_fontSubtitle = g_fontNormal;
    if (!g_fontMedium) g_fontMedium = g_fontNormal;
    if (!g_fontSmall) g_fontSmall = g_fontNormal;

    std::thread apiThread(FetchApiData, std::string(localVersion ? localVersion : ""));
    
    char username[128] = {0};
    char password[128] = {0};
    LoadCredentials(username, sizeof(username), password, sizeof(password));
    
    UIState currentState = STATE_LOADING;
    float transitionAlpha = 0.0f;
    bool done = false;
    bool loginCompleted = false;
    bool showPassword = false;
    bool autoLoginTriggered = false;
    
    // Diprella Sliding Switch State (0.0f = Switch on Left / Show Form B; 1.0f = Switch on Right / Show Form A)
    float switchProgress = 0.0f;
    float targetSwitchState = 0.0f;

    MSG msg;

    while (!done) {
        while (PeekMessage(&msg, NULL, 0U, 0U, PM_REMOVE)) {
            TranslateMessage(&msg);
            DispatchMessage(&msg);
            if (msg.message == WM_QUIT) done = true;
        }
        if (done) break;
        
        if (g_ResizeWidth != 0 && g_ResizeHeight != 0) {
            CleanupRenderTarget();
            g_pSwapChain->ResizeBuffers(0, g_ResizeWidth, g_ResizeHeight, DXGI_FORMAT_UNKNOWN, 0);
            g_ResizeWidth = g_ResizeHeight = 0;
            CreateRenderTarget();
        }
        
        ImGui_ImplDX11_NewFrame();
        ImGui_ImplWin32_NewFrame();
        ImGui::NewFrame();
        
        ImVec2 windowSize = ImGui::GetIO().DisplaySize;
        ImVec2 mousePos = ImGui::GetIO().MousePos;
        float time = (float)ImGui::GetTime();
        float dt = ImGui::GetIO().DeltaTime;

        // Smooth Exponential Deceleration Curve for Fluid Motion
        float diff = targetSwitchState - switchProgress;
        if (fabsf(diff) > 0.0001f) {
            switchProgress += diff * (std::min)(1.0f, dt * 7.5f);
        } else {
            switchProgress = targetSwitchState;
        }

        ImGui::SetNextWindowPos(ImVec2(0, 0));
        ImGui::SetNextWindowSize(windowSize);
        
        ImGui::Begin("##MainWindow", nullptr, ImGuiWindowFlags_NoTitleBar | ImGuiWindowFlags_NoResize | ImGuiWindowFlags_NoMove | ImGuiWindowFlags_NoScrollbar | ImGuiWindowFlags_NoBringToFrontOnFocus);
        
        ImDrawList* drawList = ImGui::GetWindowDrawList();

        // 1. Clean Window Background & Border
        drawList->AddRectFilled(ImVec2(0, 0), windowSize, IM_COL32(15, 16, 20, 255), 12.0f);
        drawList->AddRect(ImVec2(0, 0), windowSize, IM_COL32(255, 255, 255, 22), 12.0f, 0, 1.0f);

        // 2. Integrated Header Bar (38px)
        float titleBarHeight = 38.0f;
        drawList->AddLine(ImVec2(0, titleBarHeight), ImVec2(windowSize.x, titleBarHeight), IM_COL32(255, 255, 255, 12), 1.0f);

        // Brand & Status Dot
        drawList->AddText(g_fontMedium, 14.0f, ImVec2(20, 11), IM_COL32(245, 247, 252, 255), "Arcadium");
        drawList->AddText(g_fontSmall, 12.0f, ImVec2(86, 13), IM_COL32(140, 145, 155, 255), "v0.0.2");
        
        drawList->AddLine(ImVec2(132, 14), ImVec2(132, 24), IM_COL32(255, 255, 255, 18), 1.0f);
        drawList->AddCircleFilled(ImVec2(146, 19), 3.0f, IM_COL32(52, 199, 89, 255));
        drawList->AddText(g_fontSmall, 12.0f, ImVec2(154, 13), IM_COL32(140, 145, 155, 255), "认证节点正常 (18ms)");

        // Top-Right Minimize & Close Buttons
        ImVec2 minBtnPos(windowSize.x - 64, 8);
        ImVec2 minBtnSz(24, 24);
        bool minHovered = mousePos.x >= minBtnPos.x && mousePos.x <= minBtnPos.x + minBtnSz.x && mousePos.y >= minBtnPos.y && mousePos.y <= minBtnPos.y + minBtnSz.y;
        if (minHovered) {
            drawList->AddRectFilled(minBtnPos, ImVec2(minBtnPos.x + minBtnSz.x, minBtnPos.y + minBtnSz.y), IM_COL32(255, 255, 255, 18), 5.0f);
            if (ImGui::IsMouseClicked(0)) {
                ShowWindow(hwnd, SW_MINIMIZE);
            }
        }
        drawList->AddText(g_fontSmall, 13.0f, ImVec2(minBtnPos.x + 8, minBtnPos.y + 4), minHovered ? IM_COL32(255, 255, 255, 255) : IM_COL32(160, 165, 175, 255), "-");

        ImVec2 closeBtnPos(windowSize.x - 34, 8);
        ImVec2 closeBtnSz(24, 24);
        bool closeHovered = mousePos.x >= closeBtnPos.x && mousePos.x <= closeBtnPos.x + closeBtnSz.x && mousePos.y >= closeBtnPos.y && mousePos.y <= closeBtnPos.y + closeBtnSz.y;
        if (closeHovered) {
            drawList->AddRectFilled(closeBtnPos, ImVec2(closeBtnPos.x + closeBtnSz.x, closeBtnPos.y + closeBtnSz.y), IM_COL32(239, 68, 68, 220), 5.0f);
            if (ImGui::IsMouseClicked(0)) {
                done = true;
            }
        }
        drawList->AddText(g_fontSmall, 13.0f, ImVec2(closeBtnPos.x + 7, closeBtnPos.y + 4), closeHovered ? IM_COL32(255, 255, 255, 255) : IM_COL32(160, 165, 175, 255), "x");

        // Draggable Titlebar Area
        if (ImGui::IsMouseClicked(0) && mousePos.y <= titleBarHeight && mousePos.x < windowSize.x - 70) {
            ReleaseCapture();
            SendMessage(hwnd, WM_NCLBUTTONDOWN, HTCAPTION, 0);
        }

        // 3. UI State Machine
        switch (currentState) {
        case STATE_LOADING: {
            DrawKineticLoading(drawList, windowSize, time, g_handshakeStatusMsg.c_str(), g_handshakeProgress);

            if (apiFetchComplete) {
                if (!g_handshakeSuccess) {
                    ImGui::SetCursorPos(ImVec2(windowSize.x * 0.5f - 55, windowSize.y * 0.70f));
                    if (ImGui::Button("重试连接", ImVec2(110, 32))) {
                        apiFetchComplete = false;
                        g_handshakeSuccess = true;
                        g_handshakeProgress = 0;
                        std::thread(FetchApiData, std::string(localVersion ? localVersion : "")).detach();
                    }
                } else if (needsUpdate) {
                    currentState = STATE_UPDATE_REQUIRED;
                } else {
                    static float delayTimer = 0.0f;
                    delayTimer += dt;
                    if (delayTimer > 0.5f) {
                        currentState = STATE_TRANSITION;
                    }
                }
            }
            break;
        }
        case STATE_TRANSITION: {
            transitionAlpha += dt * 4.5f;
            if (transitionAlpha >= 1.0f) {
                transitionAlpha = 1.0f;
                currentState = STATE_LOGIN;
            }
            DrawKineticLoading(drawList, windowSize, time, "就绪，正在载入...", 5);
            break;
        }
        case STATE_UPDATE_REQUIRED: {
            float cx = windowSize.x * 0.5f;
            float cy = windowSize.y * 0.40f;

            drawList->AddRectFilled(ImVec2(cx - 170, cy - 35), ImVec2(cx + 170, cy + 145), IM_COL32(20, 22, 28, 255), 10.0f);
            drawList->AddRect(ImVec2(cx - 170, cy - 35), ImVec2(cx + 170, cy + 145), IM_COL32(245, 158, 11, 180), 10.0f, 0, 1.0f);

            ImGui::SetCursorPos(ImVec2(cx - 55, cy - 15));
            ImGui::PushFont(g_fontTitle);
            ImGui::TextColored(ImVec4(0.96f, 0.62f, 0.04f, 1.0f), "版本更新提示");
            ImGui::PopFont();

            ImGui::SetCursorPos(ImVec2(cx - 130, cy + 30));
            ImGui::Text("云端最新版本:  %s", cloudVersion.c_str());
            ImGui::SetCursorPos(ImVec2(cx - 130, cy + 54));
            ImGui::Text("当前本地版本:  %s", localVersion ? localVersion : "未知");

            ImGui::SetCursorPos(ImVec2(cx - 55, cy + 92));
            if (ImGui::Button("退出更新", ImVec2(110, 34))) {
                ExitProcess(1);
            }
            break;
        }
        case STATE_LOGIN: {
            // Auto Login Trigger
            if (autoLogin && !autoLoginTriggered && strlen(username) > 0 && strlen(password) > 0 && !isAuthenticating && !loginSuccess) {
                autoLoginTriggered = true;
                TriggerLogin(std::string(username), std::string(password), true);
            }

            float contentTop = titleBarHeight;
            float contentHeight = windowSize.y - contentTop;
            float switchBaseWidth = 350.0f;
            float formWidth = windowSize.x - switchBaseWidth; // 510px
            
            // Diprella Elastic Stretch Width Effect
            float stretch = sinf(switchProgress * 3.14159265f) * 35.0f;
            float currentSwitchWidth = switchBaseWidth + stretch;
            
            float maxTravel = windowSize.x - switchBaseWidth;
            float currentSwitchX = switchProgress * maxTravel;

            // --------------------------------------------------------------
            // FORM A: News / Updates Panel (Left Side, smooth cross-fade & parallax)
            // --------------------------------------------------------------
            float formAAlpha = (std::max)(0.0f, (std::min)(1.0f, (switchProgress - 0.20f) * 1.5f));
            if (formAAlpha > 0.005f) {
                float formAOffsetX = (1.0f - formAAlpha) * -30.0f;
                float formA_X = 0.0f + formAOffsetX;

                ImGui::PushStyleVar(ImGuiStyleVar_Alpha, formAAlpha);
                ImGui::SetCursorPos(ImVec2(formA_X + 35.0f, contentTop + 25.0f));
                ImGui::BeginChild("##FormA_News", ImVec2(formWidth - 70.0f, contentHeight - 40.0f), false, ImGuiWindowFlags_NoScrollbar | (formAAlpha < 0.7f ? ImGuiWindowFlags_NoInputs : 0));
                {
                    ImGui::PushFont(g_fontTitle);
                    ImGui::Text("最新版本动态");
                    ImGui::PopFont();

                    ImGui::PushFont(g_fontSmall);
                    ImGui::TextColored(ImVec4(0.55f, 0.58f, 0.65f, 1.0f), "Arcadium Cloud Announcements & Updates");
                    ImGui::PopFont();

                    ImGui::Dummy(ImVec2(0, 6));
                    ImGui::Separator();
                    ImGui::Dummy(ImVec2(0, 8));

                    // News Scrollable List
                    float newsListH = contentHeight - 165.0f;
                    ImGui::BeginChild("##NewsScroll", ImVec2(0, newsListH), false);
                    {
                        ImDrawList* childDraw = ImGui::GetWindowDrawList();
                        ImGui::PushFont(g_fontNormal);
                        
                        std::string newsText = cloudNews;
                        size_t start = 0;
                        while (start < newsText.length()) {
                            size_t end = newsText.find('\n', start);
                            if (end == std::string::npos) end = newsText.length();
                            std::string line = newsText.substr(start, end - start);
                            start = end + 1;

                            if (line.empty()) {
                                ImGui::Dummy(ImVec2(0, 3));
                                continue;
                            }

                            if (line[0] == '+') {
                                ImVec2 p = ImGui::GetCursorScreenPos();
                                childDraw->AddRectFilled(ImVec2(p.x, p.y + 1), ImVec2(p.x + 36, p.y + 20), IM_COL32(34, 197, 94, 30), 4.0f);
                                childDraw->AddText(g_fontSmall, 11.0f, ImVec2(p.x + 6, p.y + 4), IM_COL32(74, 222, 128, 255), "新增");
                                ImGui::SetCursorPosX(ImGui::GetCursorPosX() + 44.0f);
                                ImGui::TextWrapped("%s", line.substr(1).c_str());
                            } else if (line[0] == '#') {
                                ImVec2 p = ImGui::GetCursorScreenPos();
                                childDraw->AddRectFilled(ImVec2(p.x, p.y + 1), ImVec2(p.x + 36, p.y + 20), IM_COL32(59, 130, 246, 30), 4.0f);
                                childDraw->AddText(g_fontSmall, 11.0f, ImVec2(p.x + 6, p.y + 4), IM_COL32(96, 165, 250, 255), "优化");
                                ImGui::SetCursorPosX(ImGui::GetCursorPosX() + 44.0f);
                                ImGui::TextWrapped("%s", line.substr(1).c_str());
                            } else {
                                ImGui::TextWrapped("%s", line.c_str());
                            }
                            ImGui::Dummy(ImVec2(0, 4));
                        }
                        ImGui::PopFont();
                    }
                    ImGui::EndChild();

                    ImGui::Dummy(ImVec2(0, 4));
                    ImGui::Separator();
                    ImGui::Dummy(ImVec2(0, 4));
                    ImGui::PushFont(g_fontSmall);
                    std::string hwid = GetNativeHWID();
                    if (hwid.length() > 16) hwid = hwid.substr(0, 16) + "...";
                    ImGui::TextColored(ImVec4(0.45f, 0.48f, 0.55f, 1.0f), "指纹: %s  |  守护进程安全就绪", hwid.c_str());
                    ImGui::PopFont();
                }
                ImGui::EndChild();
                ImGui::PopStyleVar();
            }

            // --------------------------------------------------------------
            // FORM B: Sign In Panel (Right Side, smooth cross-fade & parallax)
            // --------------------------------------------------------------
            float formBAlpha = (std::max)(0.0f, (std::min)(1.0f, (1.0f - switchProgress * 1.5f)));
            if (formBAlpha > 0.005f) {
                float formBOffsetX = (1.0f - formBAlpha) * 30.0f;
                float formB_X = switchBaseWidth + formBOffsetX;
                float inputW = 340.0f;
                float formPadX = (formWidth - inputW) * 0.5f;

                ImGui::PushStyleVar(ImGuiStyleVar_Alpha, formBAlpha);
                ImGui::SetCursorPos(ImVec2(formB_X + formPadX, contentTop + 35.0f));
                ImGui::BeginChild("##FormB_Login", ImVec2(inputW, contentHeight - 50.0f), false, ImGuiWindowFlags_NoScrollbar | (formBAlpha < 0.7f ? ImGuiWindowFlags_NoInputs : 0));
                {
                    ImGui::PushFont(g_fontTitle);
                    ImGui::Text("欢迎登录");
                    ImGui::PopFont();

                    ImGui::PushFont(g_fontSmall);
                    ImGui::TextColored(ImVec4(0.55f, 0.58f, 0.65f, 1.0f), "请输入您的 Arcadium 账号凭据");
                    ImGui::PopFont();

                    ImGui::Dummy(ImVec2(0, 14));

                    // Username Input
                    ImGui::PushFont(g_fontSmall);
                    ImGui::TextColored(ImVec4(0.75f, 0.78f, 0.84f, 1.0f), "账号 / 用户名");
                    ImGui::PopFont();

                    ImGui::PushItemWidth(inputW);
                    ImGui::InputText("##username", username, sizeof(username));
                    ImGui::PopItemWidth();

                    ImGui::Dummy(ImVec2(0, 6));

                    // Password Input
                    ImGui::PushFont(g_fontSmall);
                    ImGui::TextColored(ImVec4(0.75f, 0.78f, 0.84f, 1.0f), "登录密码");
                    ImGui::PopFont();

                    float eyeBtnW = 46.0f;
                    float passInputW = inputW - eyeBtnW - 8.0f;
                    ImGui::PushItemWidth(passInputW);
                    ImGuiInputTextFlags passFlags = showPassword ? 0 : ImGuiInputTextFlags_Password;
                    ImGui::InputText("##password", password, sizeof(password), passFlags);
                    ImGui::PopItemWidth();

                    ImGui::SameLine(0, 8.0f);
                    const char* eyeLabel = showPassword ? "隐藏" : "显示";
                    if (ImGui::Button(eyeLabel, ImVec2(eyeBtnW, 36))) {
                        showPassword = !showPassword;
                    }

                    ImGui::Dummy(ImVec2(0, 6));

                    // Checkboxes: Remember Me & Auto Login
                    ImGui::PushFont(g_fontSmall);
                    if (ImGui::Checkbox("记住密码", &rememberMe)) {
                        if (!rememberMe) {
                            autoLogin = false;
                        }
                    }
                    ImGui::SameLine(0, 24.0f);
                    if (ImGui::Checkbox("自动登录", &autoLogin)) {
                        if (autoLogin) {
                            rememberMe = true;
                        }
                    }
                    ImGui::PopFont();

                    ImGui::Dummy(ImVec2(0, 16));

                    // Sign In Action Button (Neumorphic Pill Shape)
                    if (isAuthenticating) {
                        ImGui::PushStyleColor(ImGuiCol_Button, ImVec4(60.0f/255.0f, 70.0f/255.0f, 140.0f/255.0f, 0.7f));
                        ImGui::Button("正在验证凭据...", ImVec2(inputW, 42));
                        ImGui::PopStyleColor();
                    } else {
                        if (ImGui::Button("登    录", ImVec2(inputW, 42))) {
                            if (strlen(username) > 0 && strlen(password) > 0) {
                                TriggerLogin(std::string(username), std::string(password), false);
                            } else {
                                ShowToast("请输入账号和密码", TOAST_WARNING);
                            }
                        }
                    }

                    if (loginSuccess && !isAuthenticating) {
                        static float successTimer = 0.0f;
                        successTimer += dt;
                        if (successTimer > 0.5f) {
                            loginCompleted = true;
                            done = true;
                        }
                    }
                }
                ImGui::EndChild();
                ImGui::PopStyleVar();
            }

            // --------------------------------------------------------------
            // DIPRELLA SLIDING SWITCH OVERLAY PANEL (100% Solid Opaque)
            // --------------------------------------------------------------
            ImVec2 switchMin(currentSwitchX, contentTop);
            ImVec2 switchMax(currentSwitchX + currentSwitchWidth, windowSize.y);

            // 100% Solid Background
            drawList->AddRectFilled(switchMin, switchMax, IM_COL32(24, 26, 36, 255), 10.0f);
            drawList->AddRect(switchMin, switchMax, IM_COL32(94, 106, 210, 80), 10.0f, 0, 1.0f);

            // Clip decorative circles to Switch Panel bounds
            drawList->PushClipRect(switchMin, switchMax, true);
            {
                float circle1X = currentSwitchX + currentSwitchWidth * 0.2f;
                float circle1Y = contentTop + contentHeight * 0.85f;
                drawList->AddCircleFilled(ImVec2(circle1X, circle1Y), 160.0f, IM_COL32(94, 106, 210, 24), 48);

                float circle2X = currentSwitchX + currentSwitchWidth * 0.85f;
                float circle2Y = contentTop + contentHeight * 0.15f;
                drawList->AddCircleFilled(ImVec2(circle2X, circle2Y), 120.0f, IM_COL32(94, 106, 210, 18), 48);
            }
            drawList->PopClipRect();

            // Switch Content Container with Smooth Parallax Cross-Fade
            float switchContentY = contentTop + contentHeight * 0.33f;

            // Mode 1 (Switch on Left): "Hello Friend!"
            float mode1Alpha = (std::max)(0.0f, (std::min)(1.0f, 1.0f - switchProgress * 2.2f));
            if (mode1Alpha > 0.005f) {
                float mode1OffsetX = (1.0f - mode1Alpha) * -20.0f;
                ImU32 textCol = IM_COL32(245, 247, 252, (int)(255 * mode1Alpha));
                ImU32 subCol  = IM_COL32(165, 170, 185, (int)(255 * mode1Alpha));

                if (g_fontTitle) {
                    const char* title = "Hello Friend !";
                    ImVec2 sz = g_fontTitle->CalcTextSizeA(22.0f, FLT_MAX, 0.0f, title);
                    drawList->AddText(g_fontTitle, 22.0f, ImVec2(currentSwitchX + mode1OffsetX + (currentSwitchWidth - sz.x) * 0.5f, switchContentY), textCol, title);
                }

                if (g_fontNormal) {
                    const char* desc1 = "查看最新公告与版本动态";
                    const char* desc2 = "保持与 Arcadium 节点云端同步";
                    ImVec2 sz1 = g_fontNormal->CalcTextSizeA(13.0f, FLT_MAX, 0.0f, desc1);
                    ImVec2 sz2 = g_fontNormal->CalcTextSizeA(13.0f, FLT_MAX, 0.0f, desc2);
                    drawList->AddText(g_fontNormal, 13.0f, ImVec2(currentSwitchX + mode1OffsetX + (currentSwitchWidth - sz1.x) * 0.5f, switchContentY + 36.0f), subCol, desc1);
                    drawList->AddText(g_fontNormal, 13.0f, ImVec2(currentSwitchX + mode1OffsetX + (currentSwitchWidth - sz2.x) * 0.5f, switchContentY + 54.0f), subCol, desc2);
                }

                // Switch Pill Button
                float btnW = 160.0f;
                float btnH = 40.0f;
                float btnX = currentSwitchX + mode1OffsetX + (currentSwitchWidth - btnW) * 0.5f;
                float btnY = switchContentY + 95.0f;

                bool btnHovered = mousePos.x >= btnX && mousePos.x <= btnX + btnW && mousePos.y >= btnY && mousePos.y <= btnY + btnH;
                ImU32 btnBg = btnHovered ? IM_COL32(94, 106, 210, (int)(200 * mode1Alpha)) : IM_COL32(255, 255, 255, (int)(18 * mode1Alpha));
                ImU32 btnBorder = IM_COL32(255, 255, 255, (int)(90 * mode1Alpha));

                drawList->AddRectFilled(ImVec2(btnX, btnY), ImVec2(btnX + btnW, btnY + btnH), btnBg, 20.0f);
                drawList->AddRect(ImVec2(btnX, btnY), ImVec2(btnX + btnW, btnY + btnH), btnBorder, 20.0f, 0, 1.2f);

                const char* btnTxt = "最新公告";
                ImVec2 bSz = g_fontMedium->CalcTextSizeA(14.0f, FLT_MAX, 0.0f, btnTxt);
                drawList->AddText(g_fontMedium, 14.0f, ImVec2(btnX + (btnW - bSz.x) * 0.5f, btnY + 11.0f), textCol, btnTxt);

                if (btnHovered && ImGui::IsMouseClicked(0) && mode1Alpha > 0.6f) {
                    targetSwitchState = 1.0f;
                }
            }

            // Mode 2 (Switch on Right): "Welcome Back!"
            float mode2Alpha = (std::max)(0.0f, (std::min)(1.0f, (switchProgress - 0.55f) * 2.2f));
            if (mode2Alpha > 0.005f) {
                float mode2OffsetX = (1.0f - mode2Alpha) * 20.0f;
                ImU32 textCol = IM_COL32(245, 247, 252, (int)(255 * mode2Alpha));
                ImU32 subCol  = IM_COL32(165, 170, 185, (int)(255 * mode2Alpha));

                if (g_fontTitle) {
                    const char* title = "Welcome Back !";
                    ImVec2 sz = g_fontTitle->CalcTextSizeA(22.0f, FLT_MAX, 0.0f, title);
                    drawList->AddText(g_fontTitle, 22.0f, ImVec2(currentSwitchX + mode2OffsetX + (currentSwitchWidth - sz.x) * 0.5f, switchContentY), textCol, title);
                }

                if (g_fontNormal) {
                    const char* desc1 = "立即登录您的个人专属账号";
                    const char* desc2 = "开启极速反作弊与末日助手";
                    ImVec2 sz1 = g_fontNormal->CalcTextSizeA(13.0f, FLT_MAX, 0.0f, desc1);
                    ImVec2 sz2 = g_fontNormal->CalcTextSizeA(13.0f, FLT_MAX, 0.0f, desc2);
                    drawList->AddText(g_fontNormal, 13.0f, ImVec2(currentSwitchX + mode2OffsetX + (currentSwitchWidth - sz2.x) * 0.5f, switchContentY + 36.0f), subCol, desc1);
                    drawList->AddText(g_fontNormal, 13.0f, ImVec2(currentSwitchX + mode2OffsetX + (currentSwitchWidth - sz2.x) * 0.5f, switchContentY + 54.0f), subCol, desc2);
                }

                // Switch Pill Button
                float btnW = 160.0f;
                float btnH = 40.0f;
                float btnX = currentSwitchX + mode2OffsetX + (currentSwitchWidth - btnW) * 0.5f;
                float btnY = switchContentY + 95.0f;

                bool btnHovered = mousePos.x >= btnX && mousePos.x <= btnX + btnW && mousePos.y >= btnY && mousePos.y <= btnY + btnH;
                ImU32 btnBg = btnHovered ? IM_COL32(94, 106, 210, (int)(200 * mode2Alpha)) : IM_COL32(255, 255, 255, (int)(18 * mode2Alpha));
                ImU32 btnBorder = IM_COL32(255, 255, 255, (int)(90 * mode2Alpha));

                drawList->AddRectFilled(ImVec2(btnX, btnY), ImVec2(btnX + btnW, btnY + btnH), btnBg, 20.0f);
                drawList->AddRect(ImVec2(btnX, btnY), ImVec2(btnX + btnW, btnY + btnH), btnBorder, 20.0f, 0, 1.2f);

                const char* btnTxt = "登    录";
                ImVec2 bSz = g_fontMedium->CalcTextSizeA(14.0f, FLT_MAX, 0.0f, btnTxt);
                drawList->AddText(g_fontMedium, 14.0f, ImVec2(btnX + (btnW - bSz.x) * 0.5f, btnY + 11.0f), textCol, btnTxt);

                if (btnHovered && ImGui::IsMouseClicked(0) && mode2Alpha > 0.6f) {
                    targetSwitchState = 0.0f;
                }
            }
            break;
        }
        }

        // 4. Floating Toast Notification Layer
        RenderToasts(windowSize.x, windowSize.y);

        ImGui::End();
        ImGui::Render();
        
        const float clear_color[4] = { 0.05f, 0.06f, 0.07f, 1.0f };
        g_pd3dDeviceContext->OMSetRenderTargets(1, &g_mainRenderTargetView, nullptr);
        g_pd3dDeviceContext->ClearRenderTargetView(g_mainRenderTargetView, clear_color);
        ImGui_ImplDX11_RenderDrawData(ImGui::GetDrawData());
        
        g_pSwapChain->Present(1, 0);
    }
    
    ImGui_ImplDX11_Shutdown();
    ImGui_ImplWin32_Shutdown();
    ImGui::DestroyContext();
    
    CleanupDeviceD3D();
    ::DestroyWindow(hwnd);
    ::UnregisterClassW(wc.lpszClassName, wc.hInstance);
    
    if (apiThread.joinable()) apiThread.join();
    
    if (!loginCompleted) {
        ExitProcess(0);
    }
}
