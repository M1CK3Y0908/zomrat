import os

with open(r'D:\Google\OpenArcadium-main\arcadium_native\src\login_gui.cpp', 'r', encoding='utf-8') as f:
    content = f.read()

content = content.replace('void ShowNativeLoginDialog(const char* localVersion) { printf(">>> Entering ShowNativeLoginDialog\\n"); fflush(stdout); DoLogin("mock", "mock"); printf(">>> After DoLogin\\n"); fflush(stdout); ConnectWebSocket(); printf(">>> Exiting ShowNativeLoginDialog\\n"); fflush(stdout); }', 
r'''void ShowNativeLoginDialog(const char* localVersion) {
    FILE* f = fopen("D:\\Google\\OpenArcadium-main\\scratch\\debug.log", "a");
    if(f) { fprintf(f, "Entering ShowNativeLoginDialog...\n"); fclose(f); }
    DoLogin("mock", "mock");
    if(f=fopen("D:\\Google\\OpenArcadium-main\\scratch\\debug.log", "a")) { fprintf(f, "After DoLogin...\n"); fclose(f); }
    ConnectWebSocket();
    if(f=fopen("D:\\Google\\OpenArcadium-main\\scratch\\debug.log", "a")) { fprintf(f, "Exiting ShowNativeLoginDialog...\n"); fclose(f); }
}''')

with open(r'D:\Google\OpenArcadium-main\arcadium_native\src\login_gui.cpp', 'w', encoding='utf-8') as f:
    f.write(content)

with open(r'D:\Google\OpenArcadium-main\arcadium_native\src\main.cpp', 'r', encoding='utf-8') as f:
    content2 = f.read()

content2 = content2.replace('StartWatchdog();', r'''    FILE* f = fopen("D:\\Google\\OpenArcadium-main\\scratch\\debug.log", "a");
    if(f) { fprintf(f, "In JNI function... calling StartWatchdog\n"); fclose(f); }
    StartWatchdog();''')
content2 = content2.replace('ConnectWebSocket();\n    env->ReleaseStringUTFChars(localVersionJstr, localVer);', r'''    if(f=fopen("D:\\Google\\OpenArcadium-main\\scratch\\debug.log", "a")) { fprintf(f, "After ShowNativeLoginDialog, calling ConnectWebSocket\n"); fclose(f); }
    ConnectWebSocket();
    env->ReleaseStringUTFChars(localVersionJstr, localVer);
    if(f=fopen("D:\\Google\\OpenArcadium-main\\scratch\\debug.log", "a")) { fprintf(f, "Returning from JNI!\n"); fclose(f); }''')

with open(r'D:\Google\OpenArcadium-main\arcadium_native\src\main.cpp', 'w', encoding='utf-8') as f:
    f.write(content2)

