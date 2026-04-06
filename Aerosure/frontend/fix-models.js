const fs = require('fs');
const path = require('path');

const srcApp = path.join(__dirname, 'src', 'app');
const modelsDir = path.join(srcApp, 'models');

function walkDir(dir) {
    let results = [];
    if (!fs.existsSync(dir)) return results;
    const list = fs.readdirSync(dir);
    list.forEach(file => {
        file = path.join(dir, file);
        const stat = fs.statSync(file);
        if (stat && stat.isDirectory()) { 
            results = results.concat(walkDir(file));
        } else if (file.endsWith('.ts')) { 
            results.push(file);
        }
    });
    return results;
}

const allTsFiles = walkDir(srcApp);

let modifiedCount = 0;

allTsFiles.forEach(file => {
    let content = fs.readFileSync(file, 'utf8');
    let modified = false;
    const fileDir = path.dirname(file);

    // match any import like from '../../models' or '../models'
    const importRegex = /from\s+['"](\.[^'"]*models)['"]/g;
    content = content.replace(importRegex, (match, importPath) => {
        // compute proper relative path to modelsDir
        let relativePath = path.relative(fileDir, modelsDir);
        relativePath = relativePath.replace(/\\/g, '/');
        if (!relativePath.startsWith('.')) {
            relativePath = './' + relativePath;
        }
        modified = true;
        return `from '${relativePath}'`;
    });

    if (modified) {
        fs.writeFileSync(file, content);
        modifiedCount++;
    }
});

console.log('Fixed models imports in ' + modifiedCount + ' files.');
