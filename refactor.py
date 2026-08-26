import os
import shutil

moves = [
    ("src/main/java/arcadium/clientother/util/font/EmojiManager.java", "src/main/java/arcadium/clientvisual/font/EmojiManager.java"),
    ("src/main/java/arcadium/clientother/util/shader", "src/main/java/arcadium/clientvisual/shaders_merge"),
    ("src/main/java/arcadium/clientother/util/render", "src/main/java/arcadium/clientvisual/render"),
    ("src/main/java/arcadium/clientmain/accountmanager", "src/main/java/arcadium/clientvisual/ui/accountmanager"),
    ("src/main/java/arcadium/clientmisc/auth", "src/main/java/arcadium/clientmisc/backend")
]

for src, dst in moves:
    if os.path.exists(src):
        if src.endswith('.java'):
            os.makedirs(os.path.dirname(dst), exist_ok=True)
            shutil.move(src, dst)
        else:
            if not os.path.exists(dst) and "_merge" not in dst:
                os.makedirs(os.path.dirname(dst), exist_ok=True)
                shutil.move(src, dst)
            elif "_merge" in dst:
                dst_real = dst.replace("_merge", "")
                os.makedirs(dst_real, exist_ok=True)
                for f in os.listdir(src):
                    shutil.move(os.path.join(src, f), os.path.join(dst_real, f))
                shutil.rmtree(src)

# Let's clean up empty directories
def remove_empty(path):
    if not os.path.isdir(path):
        return
    for f in os.listdir(path):
        remove_empty(os.path.join(path, f))
    if not os.listdir(path):
        os.rmdir(path)

remove_empty("src/main/java/arcadium/clientother/util/font")
remove_empty("src/main/java/arcadium/clientother/util")
