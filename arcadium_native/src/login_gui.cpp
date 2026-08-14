#include "arcadium_guard.h"
#include <windows.h>
#include <d3d11.h>
#include <tchar.h>
#include <thread>
#include <string>
#include <iostream>
#include <shellapi.h>
#include "ssl_jks.h"

#include <winhttp.h>
#pragma comment(lib, "winhttp.lib")

std::string cloudVersion = "";
std::string cloudNews = "";
bool apiFetchComplete = false;
bool needsUpdate = false;
bool g_handshakeSuccess = true;

int g_handshakeProgress = 0;
std::string g_handshakeStatusMsg = "Preparing handshake...";

void FetchApiData(std::string localVer) {
    HINTERNET hSession = WinHttpOpen(L"Arcadium Client/1.0", WINHTTP_ACCESS_TYPE_DEFAULT_PROXY, WINHTTP_NO_PROXY_NAME, WINHTTP_NO_PROXY_BYPASS, 0);
    if (hSession) {
        HINTERNET hConnect = WinHttpConnect(hSession, L"156.239.227.107", 3000, 0);
        if (hConnect) {
            // Wait 3 seconds before starting handshakes
            Sleep(3000);
            
            // Handshake 5 times
            for(int i = 1; i <= 5; i++) {
                g_handshakeProgress = i;
                g_handshakeStatusMsg = "Handshake " + std::to_string(i) + "/5: Pinging server...";
                
                HINTERNET hReq = WinHttpOpenRequest(hConnect, L"GET", L"/api/public/handshake", NULL, WINHTTP_NO_REFERER, WINHTTP_DEFAULT_ACCEPT_TYPES, 0);
                if(hReq) {
                    if (WinHttpSendRequest(hReq, WINHTTP_NO_ADDITIONAL_HEADERS, 0, WINHTTP_NO_REQUEST_DATA, 0, 0, 0) && WinHttpReceiveResponse(hReq, NULL)) {
                        DWORD sz = 0, dl = 0;
                        do {
                            WinHttpQueryDataAvailable(hReq, &sz);
                            if(sz > 0) {
                                char* buf = new char[sz];
                                WinHttpReadData(hReq, buf, sz, &dl);
                                delete[] buf;
                            }
                        } while(sz > 0);
                    } else {
                        g_handshakeSuccess = false;
                    }
                    WinHttpCloseHandle(hReq);
                } else {
                    g_handshakeSuccess = false;
                }
                
                if (!g_handshakeSuccess) {
                    g_handshakeStatusMsg = "Handshake failed! Unable to connect to server.";
                    break;
                }
                Sleep(3000); 
            }
            if (g_handshakeSuccess) {
                g_handshakeStatusMsg = "Handshake complete. Validating version...";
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
        if(s.empty()) return;
        s.erase(s.find_last_not_of(" \n\r\t")+1);
        s.erase(0, s.find_first_not_of(" \n\r\t"));
    };
    trim(cloudVersion);
    trim(cloudNews);

    // Simple JSON parsing just in case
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
    while((pos = cloudNews.find("\\n", pos)) != std::string::npos) {
        cloudNews.replace(pos, 2, "\n");
        pos += 1;
    }
    pos = 0;
    while((pos = cloudNews.find("\\t", pos)) != std::string::npos) {
        cloudNews.replace(pos, 2, "    ");
        pos += 4;
    }
    pos = 0;
    while((pos = cloudNews.find("\\r", pos)) != std::string::npos) {
        cloudNews.replace(pos, 2, "");
    }
    pos = 0;
    while((pos = cloudNews.find("//", pos)) != std::string::npos) {
        cloudNews.replace(pos, 2, " ");
        pos += 1;
    }

    if(cloudNews.empty()) {
        cloudNews = "Welcome to Arcadium Client.\nFetching latest updates from cloud...";
    }

    if (!cloudVersion.empty() && cloudVersion != localVer) {
        needsUpdate = true;
    }
    apiFetchComplete = true;
}


#include <wincrypt.h>
#include <shlobj.h>
#pragma comment(lib, "crypt32.lib")


#include "imgui/imgui.h"
#include "imgui/imgui_impl_win32.h"
#include "imgui/imgui_impl_dx11.h"

#define STB_IMAGE_IMPLEMENTATION
#include "imgui/stb_image.h"

#pragma comment(lib, "d3d11.lib")
#pragma comment(lib, "d3dcompiler.lib")

// Data
static ID3D11Device*            g_pd3dDevice = nullptr;
static ID3D11DeviceContext*     g_pd3dDeviceContext = nullptr;
static IDXGISwapChain*          g_pSwapChain = nullptr;
static bool                     g_SwapChainOccluded = false;
static UINT                     g_ResizeWidth = 0, g_ResizeHeight = 0;
static ID3D11RenderTargetView*  g_mainRenderTargetView = nullptr;

bool loginCompleted = false;

std::string GetAuthFilePath() {
    std::string dir = "C:\\arc.yuzaki.xyz";
    CreateDirectoryA(dir.c_str(), NULL);
    std::string userDir = dir + "\\UserData";
    CreateDirectoryA(userDir.c_str(), NULL);
    return userDir + "\\acc_token.dat";
}

bool rememberMe = false;

void SaveCredentials(const std::string& user, const std::string& pass) {
    std::string authFile = GetAuthFilePath();
    if (authFile.empty()) return;

    if (!rememberMe) {
        DeleteFileA(authFile.c_str());
        return;
    }

    std::string data = user + "\n" + pass;
    DATA_BLOB dataIn;
    dataIn.pbData = (BYTE*)data.c_str();
    dataIn.cbData = (DWORD)data.length() + 1; // Include null terminator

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

    BYTE* encryptedData = new BYTE[size];
    fread(encryptedData, 1, size, f);
    fclose(f);

    DATA_BLOB dataIn;
    dataIn.pbData = encryptedData;
    dataIn.cbData = size;

    DATA_BLOB dataOut;
    if (CryptUnprotectData(&dataIn, NULL, NULL, NULL, NULL, 0, &dataOut)) {
        std::string data((char*)dataOut.pbData);
        size_t newlinePos = data.find('\n');
        if (newlinePos != std::string::npos) {
            std::string u = data.substr(0, newlinePos);
            std::string p = data.substr(newlinePos + 1);
            strncpy(userBuf, u.c_str(), userMax - 1);
            strncpy(passBuf, p.c_str(), passMax - 1);
            rememberMe = true;
        }
        LocalFree(dataOut.pbData);
    }
    delete[] encryptedData;
}

bool loginSuccess = false;
std::string loginStatusMsg = "";
bool isAuthenticating = false;

// UI States
enum UIState {
    STATE_LOADING = 0,
    STATE_TRANSITION,
    STATE_UPDATE_REQUIRED,
    STATE_LOGIN
};

bool CreateDeviceD3D(HWND hWnd);
void CleanupDeviceD3D();
void CreateRenderTarget();
void CleanupRenderTarget();
LRESULT WINAPI WndProc(HWND hWnd, UINT msg, WPARAM wParam, LPARAM lParam);

extern IMGUI_IMPL_API LRESULT ImGui_ImplWin32_WndProcHandler(HWND hWnd, UINT msg, WPARAM wParam, LPARAM lParam);


#include <vector>

ImFont* g_titleFont = nullptr;
ImFont* g_normalFont = nullptr;

#include <math.h>
void DrawSpinner(float radius, float thickness, ImU32 color, float time) {
    ImDrawList* draw_list = ImGui::GetWindowDrawList();
    ImVec2 pos = ImGui::GetCursorScreenPos();
    
    ImGui::Dummy(ImVec2(radius * 2, radius * 2));
    
    int num_segments = 30;
    float start = abs(sin(time * 1.8f) * (num_segments - 5));
    
    const float a_min = 3.1415926535f * 2.0f * ((float)start) / (float)num_segments;
    const float a_max = 3.1415926535f * 2.0f * ((float)num_segments - 3) / (float)num_segments;
    
    const ImVec2 centre = ImVec2(pos.x + radius, pos.y + radius);
    
    draw_list->PathClear();
    for (int i = 0; i < num_segments; i++) {
        const float a = a_min + ((float)i / (float)num_segments) * (a_max - a_min);
        draw_list->PathLineTo(ImVec2(centre.x + cos(a + time * 8) * radius,
                                     centre.y + sin(a + time * 8) * radius));
    }
    
    draw_list->PathStroke(color, 0, thickness);
}

void SetupImGuiStyle() {
    ImGuiStyle& style = ImGui::GetStyle();
    
    // Modern Arcadium Dark Theme
    style.Colors[ImGuiCol_WindowBg] = ImVec4(12.0f/255.0f, 12.0f/255.0f, 14.0f/255.0f, 1.00f);
    style.Colors[ImGuiCol_ChildBg]  = ImVec4(18.0f/255.0f, 18.0f/255.0f, 22.0f/255.0f, 1.00f);
    style.Colors[ImGuiCol_PopupBg]  = ImVec4(24.0f/255.0f, 24.0f/255.0f, 28.0f/255.0f, 1.00f);
    
    style.Colors[ImGuiCol_Border]   = ImVec4(0.2f, 0.2f, 0.25f, 0.8f);
    style.Colors[ImGuiCol_FrameBg]  = ImVec4(35.0f/255.0f, 35.0f/255.0f, 42.0f/255.0f, 1.00f);
    style.Colors[ImGuiCol_FrameBgHovered] = ImVec4(50.0f/255.0f, 50.0f/255.0f, 60.0f/255.0f, 1.00f);
    style.Colors[ImGuiCol_FrameBgActive]  = ImVec4(70.0f/255.0f, 70.0f/255.0f, 85.0f/255.0f, 1.00f);
    
    style.Colors[ImGuiCol_Text] = ImVec4(0.95f, 0.95f, 0.95f, 1.00f);
    style.Colors[ImGuiCol_TextDisabled] = ImVec4(0.5f, 0.5f, 0.55f, 1.00f);
    
    style.Colors[ImGuiCol_Button] = ImVec4(45.0f/255.0f, 100.0f/255.0f, 200.0f/255.0f, 1.00f);
    style.Colors[ImGuiCol_ButtonHovered] = ImVec4(60.0f/255.0f, 120.0f/255.0f, 220.0f/255.0f, 1.00f);
    style.Colors[ImGuiCol_ButtonActive] = ImVec4(35.0f/255.0f, 80.0f/255.0f, 180.0f/255.0f, 1.00f);
    
    style.Colors[ImGuiCol_CheckMark] = ImVec4(0.9f, 0.9f, 0.9f, 1.0f);
    
    style.WindowRounding = 12.0f;
    style.ChildRounding = 12.0f;
    style.FrameRounding = 12.0f;
    style.PopupRounding = 12.0f;
    style.GrabRounding = 12.0f;
    
    style.ItemSpacing = ImVec2(10, 8);
    style.FramePadding = ImVec2(12, 10);
}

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

void ShowNativeLoginDialog(const char* localVersion) {
    WNDCLASSEXW wc = { sizeof(wc), CS_CLASSDC, WndProc, 0L, 0L, GetModuleHandle(nullptr), nullptr, nullptr, nullptr, nullptr, L"ArcadiumLogin", nullptr };
    ::RegisterClassExW(&wc);
    
    int screenWidth = GetSystemMetrics(SM_CXSCREEN);
    int screenHeight = GetSystemMetrics(SM_CYSCREEN);
    int windowWidth = 750;
    int windowHeight = 500;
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
    ImFontConfig font_cfg;
    font_cfg.FontDataOwnedByAtlas = false;
    g_normalFont = io.Fonts->AddFontFromFileTTF("C:\\Windows\\Fonts\\msyh.ttf", 20.0f, &font_cfg, io.Fonts->GetGlyphRangesChineseFull());
    if (!g_normalFont) g_normalFont = io.Fonts->AddFontFromFileTTF("C:\\Windows\\Fonts\\simhei.ttf", 20.0f, &font_cfg, io.Fonts->GetGlyphRangesChineseFull());
    if (!g_normalFont) g_normalFont = io.Fonts->AddFontFromFileTTF("C:\\Windows\\Fonts\\segoeui.ttf", 20.0f, &font_cfg);
    
    ImFontConfig icons_config;
    icons_config.MergeMode = true;
    icons_config.PixelSnapH = true;
    icons_config.FontDataOwnedByAtlas = false;
    icons_config.GlyphOffset = ImVec2(0, 2);
    static const ImWchar icons_ranges[] = { 0xe000, 0xf8ff, 0 };
    io.Fonts->AddFontFromFileTTF("C:\\arc.yuzaki.xyz\\Assets\\fontawesome.ttf", 16.0f, &icons_config, icons_ranges);
    
    g_titleFont = io.Fonts->AddFontFromFileTTF("C:\\Windows\\Fonts\\msyh.ttf", 34.0f, &font_cfg, io.Fonts->GetGlyphRangesChineseFull());
    if (!g_titleFont) g_titleFont = io.Fonts->AddFontFromFileTTF("C:\\Windows\\Fonts\\simhei.ttf", 34.0f, &font_cfg, io.Fonts->GetGlyphRangesChineseFull());
    if (!g_titleFont) g_titleFont = io.Fonts->AddFontFromFileTTF("C:\\Windows\\Fonts\\segoeui.ttf", 34.0f, &font_cfg);
    icons_config.GlyphOffset = ImVec2(0, 4);
    io.Fonts->AddFontFromFileTTF("C:\\arc.yuzaki.xyz\\Assets\\fontawesome.ttf", 24.0f, &icons_config, icons_ranges);
    
    if (!g_normalFont) g_normalFont = io.Fonts->AddFontDefault();
    if (!g_titleFont) g_titleFont = g_normalFont;
    std::thread apiThread(FetchApiData, std::string(localVersion ? localVersion : ""));
    
    char username[128] = {0};
    char password[128] = {0};
    LoadCredentials(username, sizeof(username), password, sizeof(password));
    
    UIState currentState = STATE_LOADING;
    float transitionAlpha = 0.0f;
    bool done = false;
    MSG msg;
    
    while (!done) {
        while (PeekMessage(&msg, NULL, 0U, 0U, PM_REMOVE)) {
            TranslateMessage(&msg);
            DispatchMessage(&msg);
            if (msg.message == WM_QUIT) done = true;
        }
        if (done) break;
        
        // Handle resize
        if (g_ResizeWidth != 0 && g_ResizeHeight != 0) {
            CleanupRenderTarget();
            g_pSwapChain->ResizeBuffers(0, g_ResizeWidth, g_ResizeHeight, DXGI_FORMAT_UNKNOWN, 0);
            g_ResizeWidth = g_ResizeHeight = 0;
            CreateRenderTarget();
        }
        
        ImGui_ImplDX11_NewFrame();
        ImGui_ImplWin32_NewFrame();
        ImGui::NewFrame();
        
        // Get window size
        ImVec2 windowSize = ImGui::GetIO().DisplaySize;
        ImGui::SetNextWindowPos(ImVec2(0, 0));
        ImGui::SetNextWindowSize(windowSize);
        
        ImGui::Begin("##MainWindow", nullptr, ImGuiWindowFlags_NoTitleBar | ImGuiWindowFlags_NoResize | ImGuiWindowFlags_NoMove | ImGuiWindowFlags_NoScrollbar);
        
        // STATE MACHINE
        switch (currentState) {
        case STATE_LOADING: {
            // Center content exactly
            float winW = ImGui::GetWindowWidth();
            float winH = ImGui::GetWindowHeight();
            float centerX = winW * 0.5f;
            float centerY = winH * 0.5f;
            ImU32 spinnerColor = IM_COL32(100, 200, 255, 255); // Default Blue/White
            if (!g_handshakeSuccess) {
                spinnerColor = IM_COL32(255, 80, 80, 255); // Red
            } else if (apiFetchComplete && !needsUpdate) {
                spinnerColor = IM_COL32(80, 255, 120, 255); // Green
            }
            
            float spinnerRadius = 150.0f;
            
            if (g_handshakeSuccess && apiFetchComplete && !needsUpdate) {
                // Show green checkmark instead of spinner
                ImGui::PushFont(g_titleFont);
                const char* check = "\xef\x81\x98"; // f058 Check Circle
                float checkW = ImGui::CalcTextSize(check).x;
                float checkH = ImGui::CalcTextSize(check).y;
                ImGui::SetCursorPos(ImVec2(centerX - checkW * 0.5f, centerY - checkH * 0.5f - 40.0f));
                ImGui::TextColored(ImVec4(80.0f/255.0f, 255.0f/255.0f, 120.0f/255.0f, 1.0f), "%s", check);
                ImGui::PopFont();
            } else {
                ImGui::SetCursorPos(ImVec2(centerX - spinnerRadius, centerY - spinnerRadius));
                DrawSpinner(spinnerRadius, 8.0f, spinnerColor, !apiFetchComplete ? (float)ImGui::GetTime() : 0.0f);
            }
            
            // Handshake status text inside spinner
            ImGui::PushFont(g_normalFont);
            float textW = ImGui::CalcTextSize(g_handshakeStatusMsg.c_str()).x;
            float textH = ImGui::CalcTextSize(g_handshakeStatusMsg.c_str()).y;
            ImGui::SetCursorPos(ImVec2(centerX - textW * 0.5f, centerY - textH * 0.5f));
            ImGui::Text("%s", g_handshakeStatusMsg.c_str());
            ImGui::PopFont();
            
            // Check if API fetch is complete
            if (apiFetchComplete) {
                if (!g_handshakeSuccess) {
                    // Show error, but continue to let user retry or close
                    ImGui::SetCursorPos(ImVec2(centerX - 70, centerY + spinnerRadius + 20));
                    ImGui::TextColored(ImVec4(1, 0.3f, 0.3f, 1), "Connection failed!");
                } else if (needsUpdate) {
                    currentState = STATE_UPDATE_REQUIRED;
                } else {
                    static float delayTimer = 0.0f;
                    delayTimer += ImGui::GetIO().DeltaTime;
                    if (delayTimer > 2.5f) {
                        currentState = STATE_TRANSITION;
                    }
                }
            }
            break;
        }
        case STATE_TRANSITION: {
            transitionAlpha += ImGui::GetIO().DeltaTime * 3.0f;
            if (transitionAlpha >= 1.0f) {
                transitionAlpha = 1.0f;
                currentState = STATE_LOGIN;
            }
            // Fade effect - just show loading briefly then switch
            float centerX = windowSize.x * 0.5f;
            float centerY = windowSize.y * 0.5f;
            ImGui::SetCursorPos(ImVec2(centerX - 80, centerY));
            ImGui::Text("Preparing login...");
            break;
        }
        case STATE_UPDATE_REQUIRED: {
            float centerX = windowSize.x * 0.5f;
            float centerY = windowSize.y * 0.35f;
            
            ImGui::SetCursorPos(ImVec2(centerX - 120, centerY));
            ImGui::TextColored(ImVec4(1, 0.8f, 0.2f, 1), "Update Required!");
            ImGui::SetCursorPos(ImVec2(centerX - 180, centerY + 30));
            ImGui::Text("Server version: %s", cloudVersion.c_str());
            ImGui::SetCursorPos(ImVec2(centerX - 180, centerY + 50));
            ImGui::Text("Your version: %s", localVersion ? localVersion : "unknown");
            ImGui::SetCursorPos(ImVec2(centerX - 60, centerY + 90));
            if (ImGui::Button("Exit", ImVec2(120, 35))) {
                // Kill the process - version mismatch
                ExitProcess(1);
            }
            break;
        }
        case STATE_LOGIN: {
            // Split into left (login form) and right (announcements)
            float leftWidth = windowSize.x * 0.55f;
            
            // LEFT PANEL - Login Form
            ImGui::BeginChild("##LoginPanel", ImVec2(leftWidth, windowSize.y - 20), true, ImGuiWindowFlags_NoScrollbar | ImGuiWindowFlags_NoScrollWithMouse);
            {
                float panelW = ImGui::GetWindowWidth();
                float panelH = ImGui::GetWindowHeight();
                
                // Calculate form height
                float formHeight = 220.0f; // Compact height
                ImGui::SetCursorPosY( (panelH - formHeight) * 0.5f - 30.0f ); // Shift upwards slightly
                
                // "Arcadium Login" title centered
                ImGui::PushFont(g_titleFont);
                const char* title = "Arcadium Login";
                float titleW = ImGui::CalcTextSize(title).x;
                ImGui::SetCursorPosX((panelW - titleW) * 0.5f);
                ImGui::Text("%s", title);
                ImGui::PopFont();
                ImGui::Dummy(ImVec2(0, 15));
                
                // Username
                ImGui::PushFont(g_normalFont);
                
                float inputWidth = panelW * 0.75f;
                float inputOffsetX = (panelW - inputWidth) * 0.5f;
                
                ImGui::SetCursorPosX(inputOffsetX);
                ImGui::Text("\xef\x80\x87 Username");
                ImGui::SetCursorPosX(inputOffsetX);
                ImGui::PushItemWidth(inputWidth);
                ImGui::InputText("##user", username, sizeof(username));
                
                // Password
                ImGui::SetCursorPosX(inputOffsetX);
                ImGui::Text("\xef\x80\xa3 Password");
                ImGui::SetCursorPosX(inputOffsetX);
                ImGui::InputText("##pass", password, sizeof(password), ImGuiInputTextFlags_Password);
                ImGui::PopItemWidth();
                
                // Remember Me
                ImGui::SetCursorPosX(inputOffsetX);
                ImGui::PushStyleVar(ImGuiStyleVar_FramePadding, ImVec2(4, 4));
                ImGui::Checkbox("Remember Me", &rememberMe);
                ImGui::PopStyleVar();
                ImGui::Dummy(ImVec2(0, 5));
                
                // Login Button
                ImGui::SetCursorPosX(inputOffsetX);
                if (ImGui::Button("\xef\x8b\xb6 Login", ImVec2(inputWidth, 40)) && !isAuthenticating) {
                    if (strlen(username) > 0 && strlen(password) > 0) {
                        isAuthenticating = true;
                        loginStatusMsg = "Authenticating...";
                        
                        // Do login in background thread
                        std::thread([&]() {
                            extern bool DoLogin(std::string, std::string);
                            bool ok = DoLogin(std::string(username), std::string(password));
                            if (ok) {
                                SaveCredentials(username, password);
                                
                                // Release ssl.jks
                                CreateDirectoryA("C:\\arc.yuzaki.xyz\\Assets", NULL);
                                FILE* f = fopen("C:\\arc.yuzaki.xyz\\Assets\\ssl.jks", "wb");
                                if (f) {
                                    fwrite(ssl_jks_data, 1, ssl_jks_size, f);
                                    fclose(f);
                                }
                                
                                loginSuccess = true;
                                loginStatusMsg = "Login successful!";
                            } else {
                                loginSuccess = false;
                                loginStatusMsg = "Login failed! Check credentials.";
                            }
                            isAuthenticating = false;
                        }).detach();
                    } else {
                        loginStatusMsg = "Please enter username and password.";
                    }
                }
                
                // Status message
                if (!loginStatusMsg.empty()) {
                    ImGui::Dummy(ImVec2(0, 5));
                    if (loginSuccess) {
                        ImGui::TextColored(ImVec4(0.2f, 1.0f, 0.2f, 1.0f), "%s", loginStatusMsg.c_str());
                    } else if (isAuthenticating) {
                        ImGui::TextColored(ImVec4(1.0f, 1.0f, 0.5f, 1.0f), "%s", loginStatusMsg.c_str());
                    } else {
                        ImGui::TextColored(ImVec4(1.0f, 0.3f, 0.3f, 1.0f), "%s", loginStatusMsg.c_str());
                    }
                }
                
                // If login succeeded, exit after a brief delay
                if (loginSuccess && !isAuthenticating) {
                    static float successTimer = 0.0f;
                    successTimer += ImGui::GetIO().DeltaTime;
                    if (successTimer > 0.5f) {
                        loginCompleted = true;
                        done = true;
                    }
                }
                ImGui::PopFont();
            }
            ImGui::EndChild();
            
            ImGui::SameLine();
            
            // RIGHT PANEL - Announcements
            ImGui::BeginChild("##NewsPanel", ImVec2(0, windowSize.y - 20), true);
            {
                ImGui::Dummy(ImVec2(0, 10));
                ImGui::PushFont(g_titleFont);
                ImGui::Text("\xef\x82\xa1 Announcements");
                ImGui::PopFont();
                ImGui::Separator();
                ImGui::Dummy(ImVec2(0, 10));
                ImGui::PushFont(g_normalFont);
                ImGui::TextWrapped("%s", cloudNews.c_str());
                ImGui::PopFont();
            }
            ImGui::EndChild();
            break;
        }
        }
        
        ImGui::End();
        ImGui::Render();
        
        const float clear_color[4] = { 0.06f, 0.06f, 0.06f, 1.0f };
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
