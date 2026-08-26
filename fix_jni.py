import os

files = [
    "arcadium_native/include/arcadium_clientmisc_auth_NativeGuard.h",
    "arcadium_native/src/main.cpp"
]

for filepath in files:
    if os.path.exists(filepath):
        with open(filepath, 'r', encoding='utf-8') as f:
            content = f.read()
        
        new_content = content.replace("Java_arcadium_clientmisc_auth_NativeGuard_", "Java_arcadium_clientmisc_backend_NativeGuard_")
        
        with open(filepath, 'w', encoding='utf-8') as f:
            f.write(new_content)
