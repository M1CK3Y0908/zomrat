const fs = require('fs');
let content = fs.readFileSync('D:/Google/OpenArcadium-main/src/main/java/arcadium/module/Description.java', 'utf8');
content = content.replace(
    'new String[]{"Pistol", "Rifle", "Shotgun", "Flame", "Rainbow", "Electric", "DBarrel"}',
    'new String[]{"Pistol", "Rifle", "Shotgun", "Flame", "Rainbow", "Electric", "DBarrel", "Miner", "Sniper"}'
);
fs.writeFileSync('D:/Google/OpenArcadium-main/src/main/java/arcadium/module/Description.java', content, 'utf8');
