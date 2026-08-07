const sharp = require('C:/Users/93593/.gemini/antigravity/scratch/node_modules/sharp');
const fs = require('fs');

const svgCode = fs.readFileSync('D:/Google/OpenArcadium-main/Arcadium_Logo_Minimal.svg');

const outDir = 'D:/Google/OpenArcadium-main/src/main/resources/assets/minecraft/arcadium/';

Promise.all([
  sharp(svgCode).png().toFile(outDir + 'logo.png'),
  sharp(svgCode).resize(16, 16).png().toFile(outDir + 'icon_16x16.png'),
  sharp(svgCode).resize(32, 32).png().toFile(outDir + 'icon_32x32.png')
]).then(() => {
  console.log('Successfully created logo.png, icon_16x16.png, and icon_32x32.png!');
}).catch(err => {
  console.error('Error generating PNGs:', err);
});
