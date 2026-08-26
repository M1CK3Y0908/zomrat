import os

replacements = [
    ("arcadium.clientother.util.font", "arcadium.clientvisual.font"),
    ("arcadium/clientother/util/font", "arcadium/clientvisual/font"),
    
    ("arcadium.clientother.util.shader", "arcadium.clientvisual.shaders"),
    ("arcadium/clientother/util/shader", "arcadium/clientvisual/shaders"),
    
    ("arcadium.clientother.util.render", "arcadium.clientvisual.render"),
    ("arcadium/clientother/util/render", "arcadium/clientvisual/render"),
    
    ("arcadium.clientmain.accountmanager", "arcadium.clientvisual.ui.accountmanager"),
    ("arcadium/clientmain/accountmanager", "arcadium/clientvisual/ui/accountmanager"),
    
    ("arcadium.clientmisc.auth", "arcadium.clientmisc.backend"),
    ("arcadium/clientmisc/auth", "arcadium/clientmisc/backend")
]

def process_file(filepath):
    with open(filepath, 'r', encoding='utf-8', errors='ignore') as f:
        content = f.read()
    
    new_content = content
    for old_str, new_str in replacements:
        new_content = new_content.replace(old_str, new_str)
        
    if new_content != content:
        with open(filepath, 'w', encoding='utf-8') as f:
            f.write(new_content)
        print(f"Updated {filepath}")

for root, _, files in os.walk('.'):
    if '.git' in root or 'build' in root or '.gradle' in root or '.idea' in root:
        continue
    for f in files:
        if f.endswith(('.java', '.json', '.yml', '.xml', '.md')):
            process_file(os.path.join(root, f))
