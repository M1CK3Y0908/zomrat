#pragma once
#include <windows.h>
#include <string>
#include <cstdint>

void StartWatchdog();
void StopWatchdog();

bool DoLogin(const std::string& username, const std::string& password);
std::string GetMOTD();
std::string GetUserRole();
std::string GetAnnouncement();
std::string GetRequiredVersion();

void ConnectWebSocket();
void SendIrcMessage(const std::string& msg);
std::string GetSyncedPlayersJson();

uint64_t GetValidationToken();

// New User Info exports
int GetCurrentUid();
int GetCurrentPoints();
std::string GetCurrentUsername();
std::string GetAuthToken();

// Config APIs
bool UploadConfig(const std::string& name, const std::string& content);
std::string DownloadConfig(const std::string& name);
bool DeleteConfig(const std::string& name);
int GetConfigCount();
std::string GetConfigNamesJson();
std::string GetConfigInfoJson(const std::string& name);
std::string GetConfigTime(const std::string& name);

std::string GetNativeHWID();
void ShowNativeLoginDialog(const char* localVersion = nullptr);
