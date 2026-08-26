#include <jni.h>
#include <string>
#include "arcadium_guard.h"

extern std::string g_currentAvatarPath;

static std::string JStringToString(JNIEnv* env, jstring jstr) {
    if (!jstr) return "";
    const char* str = env->GetStringUTFChars(jstr, nullptr);
    if (!str) return "";
    std::string result(str);
    env->ReleaseStringUTFChars(jstr, str);
    return result;
}

extern "C" {

JNIEXPORT void JNICALL Java_arcadium_clientmisc_backend_NativeGuard_showNativeLoginAndAuth(JNIEnv *env, jclass clazz, jstring localVersionJstr) {
    const char* localVersion = nullptr;
    if (localVersionJstr) {
        localVersion = env->GetStringUTFChars(localVersionJstr, nullptr);
    }
    
    StartWatchdog();
    ShowNativeLoginDialog(localVersion);
    
    if (localVersionJstr && localVersion) {
        env->ReleaseStringUTFChars(localVersionJstr, localVersion);
    }
}

JNIEXPORT jint JNICALL Java_arcadium_clientmisc_backend_NativeGuard_initializeAndAuth(JNIEnv *env, jclass clazz, jstring user, jstring pass) {
    std::string username = JStringToString(env, user);
    std::string password = JStringToString(env, pass);
    return DoLogin(username, password) ? 1 : 0;
}

JNIEXPORT jstring JNICALL Java_arcadium_clientmisc_backend_NativeGuard_getMOTD(JNIEnv *env, jclass clazz) {
    return env->NewStringUTF(GetMOTD().c_str());
}

JNIEXPORT jstring JNICALL Java_arcadium_clientmisc_backend_NativeGuard_getUserRole(JNIEnv *env, jclass clazz) {
    return env->NewStringUTF(GetUserRole().c_str());
}

JNIEXPORT jstring JNICALL Java_arcadium_clientmisc_backend_NativeGuard_getAnnouncement(JNIEnv *env, jclass clazz) {
    return env->NewStringUTF(GetAnnouncement().c_str());
}

JNIEXPORT jstring JNICALL Java_arcadium_clientmisc_backend_NativeGuard_getRequiredVersion(JNIEnv *env, jclass clazz) {
    return env->NewStringUTF(GetRequiredVersion().c_str());
}

JNIEXPORT void JNICALL Java_arcadium_clientmisc_backend_NativeGuard_sendIrcMessage(JNIEnv *env, jclass clazz, jstring msg) {
    SendIrcMessage(JStringToString(env, msg));
}

JNIEXPORT jstring JNICALL Java_arcadium_clientmisc_backend_NativeGuard_getSyncedPlayersJson(JNIEnv *env, jclass clazz) {
    return env->NewStringUTF(GetSyncedPlayersJson().c_str());
}

JNIEXPORT jint JNICALL Java_arcadium_clientmisc_backend_NativeGuard_getCurrentUid(JNIEnv *env, jclass clazz) {
    return GetCurrentUid();
}

JNIEXPORT jint JNICALL Java_arcadium_clientmisc_backend_NativeGuard_getCurrentPoints(JNIEnv *env, jclass clazz) {
    return GetCurrentPoints();
}

JNIEXPORT jstring JNICALL Java_arcadium_clientmisc_backend_NativeGuard_getCurrentUsername(JNIEnv *env, jclass clazz) {
    return env->NewStringUTF(GetCurrentUsername().c_str());
}

JNIEXPORT jlong JNICALL Java_arcadium_clientmisc_backend_NativeGuard_getValidationToken(JNIEnv *env, jclass clazz) {
    return GetValidationToken();
}

JNIEXPORT jboolean JNICALL Java_arcadium_clientmisc_backend_NativeGuard_uploadConfig(JNIEnv *env, jclass clazz, jstring name, jstring content) {
    bool result = UploadConfig(JStringToString(env, name), JStringToString(env, content));
    return result ? JNI_TRUE : JNI_FALSE;
}

JNIEXPORT jstring JNICALL Java_arcadium_clientmisc_backend_NativeGuard_downloadConfig(JNIEnv *env, jclass clazz, jstring name) {
    return env->NewStringUTF(DownloadConfig(JStringToString(env, name)).c_str());
}

JNIEXPORT jboolean JNICALL Java_arcadium_clientmisc_backend_NativeGuard_deleteConfig(JNIEnv *env, jclass clazz, jstring name) {
    bool result = DeleteConfig(JStringToString(env, name));
    return result ? JNI_TRUE : JNI_FALSE;
}

JNIEXPORT jint JNICALL Java_arcadium_clientmisc_backend_NativeGuard_getConfigCount(JNIEnv *env, jclass clazz) {
    return GetConfigCount();
}

JNIEXPORT jstring JNICALL Java_arcadium_clientmisc_backend_NativeGuard_getConfigNamesJson(JNIEnv *env, jclass clazz) {
    return env->NewStringUTF(GetConfigNamesJson().c_str());
}

JNIEXPORT jstring JNICALL Java_arcadium_clientmisc_backend_NativeGuard_getConfigInfoJson(JNIEnv *env, jclass clazz, jstring name) {
    return env->NewStringUTF(GetConfigInfoJson(JStringToString(env, name)).c_str());
}

JNIEXPORT jstring JNICALL Java_arcadium_clientmisc_backend_NativeGuard_getConfigTime(JNIEnv *env, jclass clazz, jstring name) {
    return env->NewStringUTF(GetConfigTime(JStringToString(env, name)).c_str());
}

JNIEXPORT jstring JNICALL Java_arcadium_clientmisc_backend_NativeGuard_getAuthToken(JNIEnv *env, jclass clazz) {
    return env->NewStringUTF(GetAuthToken().c_str());
}

JNIEXPORT jstring JNICALL Java_arcadium_clientmisc_backend_NativeGuard_getCurrentAvatarPath(JNIEnv *env, jclass clazz) {
    return env->NewStringUTF(g_currentAvatarPath.c_str());
}

} // extern "C"
