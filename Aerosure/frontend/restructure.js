const fs = require('fs');
const path = require('path');

const srcApp = path.join(__dirname, 'src', 'app');

// Mapping of source absolute path (directory or file) to destination absolute path
const moves = [];

function addMove(src, dest) {
    moves.push({ src: path.join(srcApp, src), dest: path.join(srcApp, dest) });
}

// Map root folders to features
const featureMap = {
    'admin': 'admin',
    'assets': 'assets',
    'auth': 'auth',
    'claims': 'claims',
    'customer': 'customer',
    'dashboard': 'dashboard',
    'policies': 'policies',
    'policy-products': 'policy-products',
    'reinsurance': 'reinsurance',
    'users': 'users'
};

// 1. Move components into features/<name>/components
Object.keys(featureMap).forEach(folder => {
    const feature = featureMap[folder];
    const oldDir = path.join(srcApp, folder);
    if (fs.existsSync(oldDir)) {
        const items = fs.readdirSync(oldDir);
        items.forEach(item => {
            const itemPath = path.join(oldDir, item);
            if (fs.statSync(itemPath).isDirectory()) {
                addMove(`${folder}/${item}`, `features/${feature}/components/${item}`);
            } else {
                 // in case there are root level files here? Move them to components?
                 addMove(`${folder}/${item}`, `features/${feature}/components/${item}`);
            }
        });
    }
});

// Shared components
const componentsDir = path.join(srcApp, 'components');
if (fs.existsSync(componentsDir)) {
    const items = fs.readdirSync(componentsDir);
    items.forEach(item => {
        const itemPath = path.join(componentsDir, item);
        if (fs.statSync(itemPath).isDirectory()) {
            addMove(`components/${item}`, `features/shared/components/${item}`);
        } else {
            addMove(`components/${item}`, `features/shared/components/${item}`);
        }
    });
}

// 2. Move Services
const serviceMap = {
    'asset.service.ts': 'features/assets/services/asset.service.ts',
    'auth.service.ts': 'core/services/auth.service.ts',
    'claim.service.ts': 'features/claims/services/claim.service.ts',
    'customer.service.ts': 'features/customer/services/customer.service.ts',
    'loading.service.ts': 'core/services/loading.service.ts',
    'notification.service.ts': 'core/services/notification.service.ts',
    'policy-product.service.ts': 'features/policy-products/services/policy-product.service.ts',
    'policy.service.ts': 'features/policies/services/policy.service.ts',
    'reinsurance.service.ts': 'features/reinsurance/services/reinsurance.service.ts',
    'user.service.ts': 'features/users/services/user.service.ts'
};

const servicesDir = path.join(srcApp, 'services');
if (fs.existsSync(servicesDir)) {
    Object.keys(serviceMap).forEach(file => {
        if (fs.existsSync(path.join(servicesDir, file))) {
            addMove(`services/${file}`, serviceMap[file]);
        }
    });
}

const fileMoves = [];

function walkDir(dir) {
    let results = [];
    if (!fs.existsSync(dir)) return results;
    const list = fs.readdirSync(dir);
    list.forEach(file => {
        file = path.join(dir, file);
        const stat = fs.statSync(file);
        if (stat && stat.isDirectory()) { 
            results = results.concat(walkDir(file));
        } else { 
            results.push(file);
        }
    });
    return results;
}

const allFiles = walkDir(srcApp);

allFiles.forEach(file => {
    let newPath = file;
    // Check if this file falls under any of our moves
    for (let m of moves) {
        if (file === m.src || file.startsWith(m.src + path.sep)) {
            newPath = file.replace(m.src, m.dest);
            break;
        }
    }
    if (newPath !== file) {
        fileMoves.push({ oldPath: file, newPath: newPath });
    }
});

const originalToNew = new Map();
allFiles.forEach(f => {
    originalToNew.set(f, f);
});
fileMoves.forEach(m => {
    originalToNew.set(m.oldPath, m.newPath);
});

const newContents = new Map();
const tsFiles = Array.from(originalToNew.keys()).filter(f => f.endsWith('.ts'));

tsFiles.forEach(file => {
    let content = fs.readFileSync(file, 'utf8');
    let modified = false;
    const oldDir = path.dirname(file);
    const newDir = path.dirname(originalToNew.get(file));

    // replace standard imports
    const importRegex = /from\s+['"](\.[^'"]+)['"]/g;
    content = content.replace(importRegex, (match, importPath) => {
        let resolvedOldAbs = path.resolve(oldDir, importPath);
        
        if (originalToNew.has(resolvedOldAbs + '.ts')) {
            resolvedOldAbs += '.ts';
        }

        if (originalToNew.has(resolvedOldAbs)) {
            const targetNewAbs = originalToNew.get(resolvedOldAbs);
            if (targetNewAbs === file) return match; 
            let targetDir = path.dirname(targetNewAbs);
            let targetBase = path.basename(targetNewAbs, '.ts');
            
            let relativePath = path.relative(newDir, path.join(targetDir, targetBase));
            relativePath = relativePath.replace(/\\/g, '/');
            if (!relativePath.startsWith('.')) {
                relativePath = './' + relativePath;
            }
            if (relativePath.endsWith('/')) {
                 relativePath = relativePath.slice(0, -1);
            }
            modified = true;
            return `from '${relativePath}'`;
        }
        return match;
    });

    // replace dynamic loadComponent imports
    const loadRouteRegex = /loadComponent:\s*\(\)\s*=>\s*import\(['"](\.[^'"]+)['"]\)/g;
    content = content.replace(loadRouteRegex, (match, importPath) => {
        let resolvedOldAbs = path.resolve(oldDir, importPath + '.ts');
        if (originalToNew.has(resolvedOldAbs)) {
            const targetNewAbs = originalToNew.get(resolvedOldAbs);
            let targetDir = path.dirname(targetNewAbs);
            let targetBase = path.basename(targetNewAbs, '.ts');
            let relativePath = path.relative(newDir, path.join(targetDir, targetBase));
            relativePath = relativePath.replace(/\\/g, '/');
            if (!relativePath.startsWith('.')) relativePath = './' + relativePath;
            modified = true;
            return `loadComponent: () => import('${relativePath}')`;
        }
        return match;
    });

    if (modified) {
        newContents.set(file, content);
    }
});

fileMoves.forEach(m => {
    fs.mkdirSync(path.dirname(m.newPath), { recursive: true });
    // avoid moving file if dest already exists, although renameSync overwrites
    fs.renameSync(m.oldPath, m.newPath);
});

newContents.forEach((content, oldPath) => {
    const newPath = originalToNew.get(oldPath);
    if(fs.existsSync(newPath)) {
        fs.writeFileSync(newPath, content);
    }
});

function cleanEmptyDirs(dir) {
    if (!fs.existsSync(dir)) return;
    const items = fs.readdirSync(dir);
    items.forEach(f => {
        const p = path.join(dir, f);
        if (fs.statSync(p).isDirectory()) cleanEmptyDirs(p);
    });
    // check again
    if (fs.readdirSync(dir).length === 0) fs.rmdirSync(dir);
}

// Clean old folders that were moved
Object.keys(featureMap).forEach(folder => {
    cleanEmptyDirs(path.join(srcApp, folder));
});
cleanEmptyDirs(path.join(srcApp, 'components'));
cleanEmptyDirs(path.join(srcApp, 'services'));

console.log('Restructure complete! Check tree.');
