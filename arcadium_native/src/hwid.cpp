#include "arcadium_guard.h"
#include <windows.h>
#include <sstream>
#include <iomanip>
#include <intrin.h>

std::string GetNativeHWID() {
    std::stringstream hwid;
    
    // 1. CPU Info (CPUID)
    int cpuInfo[4] = { -1 };
    __cpuid(cpuInfo, 0);
    for (int i = 0; i < 4; ++i) {
        hwid << std::hex << std::uppercase << std::setw(8) << std::setfill('0') << cpuInfo[i];
    }
    
    // 2. Volume Serial Number (C:\)
    DWORD volumeSerialNumber = 0;
    GetVolumeInformationA("C:\\", NULL, 0, &volumeSerialNumber, NULL, NULL, NULL, 0);
    hwid << "-" << std::hex << std::uppercase << std::setw(8) << std::setfill('0') << volumeSerialNumber;
    
    return hwid.str();
}
