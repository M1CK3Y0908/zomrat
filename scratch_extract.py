import json

with open(r"C:\Users\93593\.gemini\antigravity\brain\210290cd-4d9e-4397-a388-7fe56fd740ee\.system_generated\logs\transcript_full.jsonl", "r", encoding="utf-8") as f:
    for line in f:
        data = json.loads(line)
        if 'tool_calls' in data:
            continue
        content = data.get('content', '')
        if "HUD.java" in content and "Showing lines 650 to 1022" in content:
            print("FOUND HUD FRAGMENT!")
            with open(r"D:\Google\OpenArcadium-main\arcadium_native\build\hud_backup.txt", "w", encoding="utf-8") as out:
                out.write(content)
        if "HUD.java" in content and "Showing lines 1 to 816" in content:
             pass # just exploring
