const fs = require('fs');

function addRageBotProps() {
    let content = fs.readFileSync('D:/Google/OpenArcadium-main/src/main/java/arcadium/module/modules/RageBot.java', 'utf8');
    
    // Add properties
    const props = `
    public final FloatProperty minerRange = new FloatProperty("MinerRange", 30.0f, 1.0f, 50.0f);
    public final FloatProperty minerSmooth = new FloatProperty("MinerSmooth", 0.0f, 0.0f, 1.0f);
    public final FloatProperty minerDelay = new FloatProperty("MinerDelay", 0.0f, 0.0f, 1000.0f);
    public final FloatProperty sniperRange = new FloatProperty("SniperRange", 50.0f, 1.0f, 100.0f);
    public final FloatProperty sniperSmooth = new FloatProperty("SniperSmooth", 0.0f, 0.0f, 1.0f);
    public final FloatProperty sniperDelay = new FloatProperty("SniperDelay", 0.0f, 0.0f, 1000.0f);
    `;
    content = content.replace('// Per-weapon aim position', props + '\n    // Per-weapon aim position');
    
    const aimPos = `
    public final arcadium.property.properties.ModeProperty minerAimPos = new arcadium.property.properties.ModeProperty("MinerAimPos", 0, new String[]{"Head", "Body", "Legs"});
    public final arcadium.property.properties.ModeProperty sniperAimPos = new arcadium.property.properties.ModeProperty("SniperAimPos", 0, new String[]{"Head", "Body", "Legs"});
    `;
    content = content.replace('// Per-weapon prediction toggle', aimPos + '\n    // Per-weapon prediction toggle');
    
    const predict = `
    public final BooleanProperty minerPredict = new BooleanProperty("MinerPredict", true);
    public final BooleanProperty sniperPredict = new BooleanProperty("SniperPredict", true);
    `;
    content = content.replace('private EntityLivingBase target = null;', predict + '\n    private EntityLivingBase target = null;');
    
    // Add to getters
    content = content.replace('if (item == net.minecraft.init.Items.flint_and_steel) return dbarrelRange.getValue();', 'if (item == net.minecraft.init.Items.flint_and_steel) return dbarrelRange.getValue();\n        if (item == net.minecraft.init.Items.golden_pickaxe) return minerRange.getValue();\n        if (item == net.minecraft.init.Items.wooden_shovel) return sniperRange.getValue();');
    
    content = content.replace('if (item == net.minecraft.init.Items.flint_and_steel) return dbarrelSmooth.getValue();', 'if (item == net.minecraft.init.Items.flint_and_steel) return dbarrelSmooth.getValue();\n        if (item == net.minecraft.init.Items.golden_pickaxe) return minerSmooth.getValue();\n        if (item == net.minecraft.init.Items.wooden_shovel) return sniperSmooth.getValue();');
    
    content = content.replace('if (item == net.minecraft.init.Items.flint_and_steel) return dbarrelDelay.getValue();', 'if (item == net.minecraft.init.Items.flint_and_steel) return dbarrelDelay.getValue();\n        if (item == net.minecraft.init.Items.golden_pickaxe) return minerDelay.getValue();\n        if (item == net.minecraft.init.Items.wooden_shovel) return sniperDelay.getValue();');
    
    content = content.replace('if (item == net.minecraft.init.Items.flint_and_steel) return dbarrelAimPos.getModeString();', 'if (item == net.minecraft.init.Items.flint_and_steel) return dbarrelAimPos.getModeString();\n        if (item == net.minecraft.init.Items.golden_pickaxe) return minerAimPos.getModeString();\n        if (item == net.minecraft.init.Items.wooden_shovel) return sniperAimPos.getModeString();');
    
    content = content.replace('if (item == net.minecraft.init.Items.flint_and_steel) return dbarrelPredict.getValue();', 'if (item == net.minecraft.init.Items.flint_and_steel) return dbarrelPredict.getValue();\n        if (item == net.minecraft.init.Items.golden_pickaxe) return minerPredict.getValue();\n        if (item == net.minecraft.init.Items.wooden_shovel) return sniperPredict.getValue();');
    
    fs.writeFileSync('D:/Google/OpenArcadium-main/src/main/java/arcadium/module/modules/RageBot.java', content, 'utf8');
}

function updateArsenalGUI() {
    let content = fs.readFileSync('D:/Google/OpenArcadium-main/src/main/java/arcadium/ui/components/ArsenalCategoryComponent.java', 'utf8');
    content = content.replace('"Flame", "Rainbow", "Electric", "DBarrel"', '"Flame", "Rainbow", "Electric", "DBarrel", "Miner", "Sniper"');
    fs.writeFileSync('D:/Google/OpenArcadium-main/src/main/java/arcadium/ui/components/ArsenalCategoryComponent.java', content, 'utf8');
}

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

addRageBotProps();
updateArsenalGUI();

appendToI18n('Miner', '黄金矿枪');
appendToI18n('Sniper', '狙击枪');

appendToI18n('MinerRange', '矿枪范围');
appendToI18n('MinerSmooth', '矿枪平滑');
appendToI18n('MinerDelay', '矿枪延迟');
appendToI18n('MinerPredict', '矿枪预判');

appendToI18n('SniperRange', '狙击范围');
appendToI18n('SniperSmooth', '狙击平滑');
appendToI18n('SniperDelay', '狙击延迟');
appendToI18n('SniperPredict', '狙击预判');
