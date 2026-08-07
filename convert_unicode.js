const fs = require('fs');

function escapeUnicode(str) {
    return str.replace(/[^\0-~]/g, function(ch) {
        return '\\u' + ('000' + ch.charCodeAt(0).toString(16)).slice(-4);
    });
}

function convertFile(filePath) {
    let content = fs.readFileSync(filePath, 'utf8');
    let converted = escapeUnicode(content);
    fs.writeFileSync(filePath, converted, 'utf8');
    console.log('Converted ' + filePath);
}

convertFile('D:/Google/OpenArcadium-main/src/main/java/arcadium/util/I18n.java');
convertFile('D:/Google/OpenArcadium-main/src/main/java/arcadium/module/Description.java');
