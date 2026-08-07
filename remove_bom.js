const fs = require('fs');
let content = fs.readFileSync('D:/Google/OpenArcadium-main/src/main/java/arcadium/ui/components/ArsenalCategoryComponent.java');
if (content[0] === 0xEF && content[1] === 0xBB && content[2] === 0xBF) {
    content = content.slice(3);
    fs.writeFileSync('D:/Google/OpenArcadium-main/src/main/java/arcadium/ui/components/ArsenalCategoryComponent.java', content);
}
