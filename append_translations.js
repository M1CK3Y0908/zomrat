const fs = require('fs');

function escapeUnicode(str) {
    return str.replace(/[^\0-~]/g, function(ch) {
        return '\\u' + ('000' + ch.charCodeAt(0).toString(16)).slice(-4);
    });
}

function appendToI18n(key, zhStr) {
    let content = fs.readFileSync('D:/Google/OpenArcadium-main/src/main/java/arcadium/util/I18n.java', 'utf8');
    let escapedZh = escapeUnicode(zhStr);
    let injection = `        dict.put("${key}", "${escapedZh}");\n`;
    content = content.replace('// UI Texts', injection + '        // UI Texts');
    fs.writeFileSync('D:/Google/OpenArcadium-main/src/main/java/arcadium/util/I18n.java', content, 'utf8');
}

function appendToDesc(key, zhStr, enStr) {
    let content = fs.readFileSync('D:/Google/OpenArcadium-main/src/main/java/arcadium/module/Description.java', 'utf8');
    let escapedZh = escapeUnicode(zhStr);
    let injectionZh = `        ZH_DESCRIPTIONS.put("${key}", "${escapedZh}");\n`;
    let injectionEn = `        EN_DESCRIPTIONS.put("${key}", "${enStr}");\n`;
    
    content = content.replace('EN_DESCRIPTIONS.put', injectionZh + '        EN_DESCRIPTIONS.put');
    content = content.replace('public static String get', injectionEn + '    public static String get');
    fs.writeFileSync('D:/Google/OpenArcadium-main/src/main/java/arcadium/module/Description.java', content, 'utf8');
}

appendToI18n('Show Tooltips', '显示提示框');
appendToDesc('Show Tooltips', '开启后，当鼠标悬停在模块或设置上时，会显示详细的功能介绍提示框。', 'When enabled, displays a detailed tooltip description when you hover over modules or settings.');
