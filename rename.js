const fs = require('fs');
const path = require('path');

function processFile(filePath) {
    const ext = path.extname(filePath);
    const validExts = ['.java', '.json', '.html', '.css', '.js', '.gradle', '.info', '.md'];
    if (!validExts.includes(ext) && path.basename(filePath) !== 'build.gradle') return;

    let content = fs.readFileSync(filePath, 'utf8');
    let original = content;

    // 1. Arcadium -> Arcadium (case-insensitive)
    content = content.replace(/Arcadium/gi, 'Arcadium');

    // 2. ARCADIUM -> ARCADIUM
    content = content.replace(/ARCADIUM/g, 'ARCADIUM');

    // 3. Arcadium -> Arcadium
    content = content.replace(/Arcadium/g, 'Arcadium');

    // 4. arcadium -> arcadium
    content = content.replace(/arcadium/g, 'arcadium');

    if (content !== original) {
        fs.writeFileSync(filePath, content, 'utf8');
        console.log('Updated: ' + filePath);
    }
}

function walk(dir) {
    const files = fs.readdirSync(dir);
    for (const file of files) {
        const fullPath = path.join(dir, file);
        if (fs.statSync(fullPath).isDirectory()) {
            if (file === '.git' || file === 'build' || file === 'run') continue;
            walk(fullPath);
        } else {
            processFile(fullPath);
        }
    }
}

walk(process.cwd());
