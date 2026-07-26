const API_BASE = 'http://localhost:1337/api';

let modulesData = [];
let currentCategory = 'RageBot';
const categories = ['RageBot', 'Movement', 'Render', 'Player', 'Misc'];
let isFirstRender = true;

// Language state
let currentLang = localStorage.getItem('lang') || 'en';

// Translation Dictionary
const translations = {
    'en': {
        'RageBot': 'RageBot', 'Movement': 'Movement', 'Render': 'Render', 'Player': 'Player', 'Misc': 'Misc',
        'Toggle Theme': 'Toggle Theme', 'Connected': 'Connected', 'Global Core': 'Global Core',
        'SilentAim': 'SilentAim', 'AutoFire': 'AutoFire', 'ForceFire': 'ForceFire', 'Humanized': 'Humanized', 'Swap': 'Swap',
        'SaveOne': 'SaveOne', 'WallCheck': 'WallCheck', 'MovementFix': 'MovementFix', 'QuadraticRandom': 'QuadraticRandom',
        'FireDelay(ms)': 'FireDelay(ms)', 'SwapDelay(ms)': 'SwapDelay(ms)', 'PredictDelay(ms)': 'PredictDelay(ms)', 'FOV': 'FOV', 'Priority': 'Priority', 'AimJitter': 'AimJitter',
        'Range': 'Range', 'Smooth': 'Smooth', 'Delay': 'Delay', 'AimPos': 'AimPos', 'Predict': 'Predict',
        'Default': 'Default', 'Pistol': 'Pistol', 'Rifle': 'Rifle', 'Shotgun': 'Shotgun',
        'Flame': 'Flame', 'Rainbow': 'Rainbow', 'Electric': 'Electric', 'DBarrel': 'DBarrel',
        'Chams': 'Chams', 'ESP': 'ESP', 'TeamESP': 'TeamESP', 'DownedESP': 'DownedESP',
        'FullBright': 'FullBright', 'GuiModule': 'GuiModule', 'HUD': 'HUD', 'TargetHUD': 'TargetHUD',
        'AutoRevive': 'AutoRevive', 'ItemESP': 'ItemESP', 'NameTags': 'NameTags',
        'NoHurtCam': 'NoHurtCam', 'Radar': 'Radar', 'Tracers': 'Tracers',
        'ViewClip': 'ViewClip', 'BulletTrails': 'BulletTrails'
    },
    'zh': {
        'RageBot': '自瞄', 'Movement': '移动', 'Render': '渲染', 'Player': '玩家', 'Misc': '杂项',
        'Toggle Theme': '切换主题', 'Connected': '已连接', 'Global Core': '全局核心',
        'SilentAim': '静默自瞄', 'AutoFire': '自动开火', 'ForceFire': '强制开火', 'Humanized': '人性化转头', 'Swap': '自动切枪',
        'SaveOne': '保留最后一只', 'WallCheck': '隔墙检测', 'MovementFix': '移动修复', 'QuadraticRandom': '二次随机化',
        'FireDelay(ms)': '开火延迟(ms)', 'SwapDelay(ms)': '切枪延迟(ms)', 'PredictDelay(ms)': '预测延迟(ms)', 'FOV': '视野范围', 'Priority': '优先目标', 'AimJitter': '瞄准抖动',
        'Range': '范围', 'Smooth': '平滑度', 'Delay': '延迟', 'AimPos': '瞄准部位', 'Predict': '预测',
        'Default': '默认', 'Pistol': '手枪', 'Rifle': '步枪', 'Shotgun': '霰弹枪',
        'Flame': '火焰枪', 'Rainbow': '彩虹枪', 'Electric': '电击枪', 'DBarrel': '双管猎枪',
        'Chams': '玩家透视', 'ESP': '盒子透视', 'TeamESP': '团队透视', 'DownedESP': '倒地透视',
        'FullBright': '夜视', 'GuiModule': '界面模块', 'HUD': '抬头显示', 'TargetHUD': '目标信息',
        'AutoRevive': '自动复活', 'ItemESP': '物品透视', 'NameTags': '玩家标签',
        'NoHurtCam': '无受击晃动', 'Radar': '雷达', 'Tracers': '玩家连线',
        'ViewClip': '视角穿墙', 'BulletTrails': '子弹轨迹'
    }
};

function t(key) {
    return translations[currentLang][key] || key;
}

// SVG Icons Dictionary
const weaponIcons = {
    'Default': '<circle cx="12" cy="12" r="10"/><line x1="12" y1="2" x2="12" y2="6"/><line x1="12" y1="18" x2="12" y2="22"/><line x1="4" y1="12" x2="8" y2="12"/><line x1="16" y1="12" x2="20" y2="12"/>',
    'Pistol': '<path d="M19 8H6c-1.1 0-2 .9-2 2v2c0 1.1.9 2 2 2h3v5c0 1.1.9 2 2 2h2c1.1 0 2-.9 2-2v-5h4c1.1 0 2-.9 2-2V10c0-1.1-.9-2-2-2z"/>',
    'Rifle': '<line x1="22" y1="2" x2="2" y2="22"/><path d="M22 2l-6 6"/><path d="M12 12l-6 6"/><path d="M6 18l-4 4"/>',
    'Shotgun': '<circle cx="12" cy="12" r="2"/><circle cx="18" cy="8" r="1.5"/><circle cx="6" cy="16" r="1.5"/><circle cx="8" cy="6" r="1.5"/><circle cx="16" cy="18" r="1.5"/>',
    'Flame': '<path d="M12 2c0 0-4 4-4 9 0 2.2 1.8 4 4 4s4-1.8 4-4c0-5-4-9-4-9z"/><path d="M12 11c-1.1 0-2 1.3-2 3 0 1.1.9 2 2 2s2-.9 2-2c0-1.7-.9-3-2-3z"/>',
    'Rainbow': '<path d="M22 12c0-5.5-4.5-10-10-10S2 6.5 2 12"/><path d="M18 12c0-3.3-2.7-6-6-6s-6 2.7-6 6"/><path d="M14 12c0-1.1-.9-2-2-2s-2 .9-2 2"/>',
    'Electric': '<polygon points="13 2 3 14 12 14 11 22 21 10 12 10 13 2"/>',
    'DBarrel': '<rect x="3" y="9" width="18" height="3" rx="1"/><rect x="3" y="12" width="18" height="3" rx="1"/><circle cx="21" cy="10.5" r="1.5"/><circle cx="21" cy="13.5" r="1.5"/><path d="M3 10l-1 4"/>'
};

// Theme setup
const themeToggle = document.getElementById('theme-toggle');
const currentTheme = localStorage.getItem('theme') || 'dark';
document.body.className = currentTheme + '-theme';

themeToggle.addEventListener('click', () => {
    const isDark = document.body.classList.contains('dark-theme');
    const newTheme = isDark ? 'light' : 'dark';
    document.body.className = newTheme + '-theme';
    localStorage.setItem('theme', newTheme);
});

// Language setup
const langToggle = document.getElementById('lang-toggle');
const langText = document.getElementById('lang-text');
const themeText = document.getElementById('theme-text');

function updateStaticText() {
    langText.innerText = currentLang === 'zh' ? '中文' : 'English';
    themeText.innerText = t('Toggle Theme');
    const statusText = document.querySelector('.status-indicator');
    if (statusText) {
        statusText.innerHTML = `<span class="dot pulse"></span> ${t('Connected')}`;
    }
}
updateStaticText();

langToggle.addEventListener('click', () => {
    currentLang = currentLang === 'en' ? 'zh' : 'en';
    localStorage.setItem('lang', currentLang);
    updateStaticText();
    render(); // re-render interface with new lang
});

async function fetchModules() {
    try {
        const response = await fetch(`${API_BASE}/modules`);
        const data = await response.json();
        
        if (modulesData.length === 0) {
            modulesData = data;
        } else {
            data.forEach(newMod => {
                const oldMod = modulesData.find(m => m.name === newMod.name);
                if (oldMod) {
                    newMod.expanded = oldMod.expanded; // preserve expanded state
                }
            });
            modulesData = data;
        }
        
        if (isFirstRender) {
            render();
            isFirstRender = false;
        } else {
            updateDOM();
        }
    } catch (e) {
        console.error("Failed to fetch modules", e);
    }
}

async function toggleModule(name) {
    try {
        await fetch(`${API_BASE}/toggle`, { method: 'POST', body: name });
        const mod = modulesData.find(m => m.name === name);
        if (mod) {
            mod.enabled = !mod.enabled;
            updateDOM();
        }
    } catch (e) { console.error(e); }
}

async function updateSetting(modName, propName, value) {
    try {
        await fetch(`${API_BASE}/setting`, { method: 'POST', body: `${modName}|${propName}|${value}` });
    } catch (e) { console.error(e); }
}

function renderTabs() {
    const tabsContainer = document.getElementById('tabs-container');
    tabsContainer.innerHTML = '';
    categories.forEach(cat => {
        const div = document.createElement('div');
        div.className = 'tab' + (currentCategory === cat ? ' active' : '');
        div.innerHTML = `<span>${t(cat)}</span>`;
        div.onclick = () => {
            currentCategory = cat;
            render();
        };
        tabsContainer.appendChild(div);
    });
    document.getElementById('current-category').innerText = t(currentCategory);
}

function createControl(mod, prop) {
    if (prop.type === 'boolean') {
        const chk = document.createElement('div');
        chk.className = 'checkbox-setting' + (prop.value ? ' enabled' : '');
        chk.id = `prop-${mod.name}-${prop.name}`;
        chk.innerHTML = `<span class="setting-label">${t(prop.name)}</span><div class="check-box"></div>`;
        chk.onclick = () => {
            prop.value = !prop.value;
            chk.className = 'checkbox-setting' + (prop.value ? ' enabled' : '');
            updateSetting(mod.name, prop.name, prop.value);
        };
        return chk;
    } else if (prop.type === 'float' || prop.type === 'int') {
        const sld = document.createElement('div');
        sld.className = 'slider-setting';
        sld.id = `prop-${mod.name}-${prop.name}`;
        const head = document.createElement('div');
        head.className = 'slider-header';
        // Give the value a class so we can style cursor: ew-resize on it
        head.innerHTML = `<span class="setting-label">${t(prop.name)}</span><span class="slider-val" style="cursor: ew-resize; user-select: none;">${prop.type === 'float' ? prop.value.toFixed(2) : prop.value}</span>`;
        
        const track = document.createElement('div');
        track.className = 'slider-track';
        const fill = document.createElement('div');
        fill.className = 'slider-fill';
        let percent = (prop.value - prop.min) / (prop.max - prop.min);
        fill.style.width = (percent * 100) + '%';
        
        track.appendChild(fill);
        sld.appendChild(head);
        sld.appendChild(track);
        
        let isDragging = false;
        
        const updateSlider = (e, initialX, initialVal) => {
            if (initialX !== undefined) {
                // Dragging from the text value (delta dragging)
                const delta = e.clientX - initialX;
                const range = prop.max - prop.min;
                // Sensible scaling: 100px drag = full range
                let val = initialVal + (delta / 150) * range; 
                val = Math.max(prop.min, Math.min(prop.max, val));
                let p = (val - prop.min) / range;
                fill.style.width = (p * 100) + '%';
                if (prop.type === 'int') val = Math.round(val);
                head.querySelector('.slider-val').innerText = prop.type === 'float' ? val.toFixed(2) : val;
                prop.value = val;
                updateSetting(mod.name, prop.name, val);
            } else {
                // Dragging on the track
                const rect = track.getBoundingClientRect();
                let p = (e.clientX - rect.left) / rect.width;
                p = Math.max(0, Math.min(1, p));
                fill.style.width = (p * 100) + '%';
                let val = prop.min + p * (prop.max - prop.min);
                if (prop.type === 'int') val = Math.round(val);
                head.querySelector('.slider-val').innerText = prop.type === 'float' ? val.toFixed(2) : val;
                prop.value = val;
                updateSetting(mod.name, prop.name, val);
            }
        };

        // Attach event listeners for the track
        track.onmousedown = (e) => { 
            isDragging = true; 
            updateSlider(e); 
        };

        // Attach event listeners for dragging from the text value
        const valText = head.querySelector('.slider-val');
        let initialDragX = 0;
        let initialDragVal = 0;
        let isTextDragging = false;

        valText.onmousedown = (e) => {
            isTextDragging = true;
            initialDragX = e.clientX;
            initialDragVal = prop.value;
            e.preventDefault(); // Prevent text selection
        };

        window.addEventListener('mouseup', () => {
            isDragging = false;
            isTextDragging = false;
        });
        
        window.addEventListener('mousemove', (e) => { 
            if (isDragging) updateSlider(e); 
            if (isTextDragging) updateSlider(e, initialDragX, initialDragVal);
        });
        
        return sld;
    } else if (prop.type === 'mode') {
        const md = document.createElement('div');
        md.className = 'mode-setting';
        md.id = `prop-${mod.name}-${prop.name}`;
        md.innerHTML = `
            <span class="setting-label">${t(prop.name)}</span>
            <div class="mode-box"><span class="mode-val">${prop.modes[prop.value]}</span></div>
        `;
        md.onclick = () => {
            prop.value = (prop.value + 1) % prop.modes.length;
            md.querySelector('.mode-val').innerText = prop.modes[prop.value];
            updateSetting(mod.name, prop.name, prop.value);
        };
        return md;
    }
    return document.createElement('div');
}

function renderRageBot(mod) {
    const container = document.getElementById('modules-container');
    container.innerHTML = '';
    
    // Grid Container
    const dash = document.createElement('div');
    dash.className = 'dashboard-grid';
    
    // Global Panel
    const globalPanel = document.createElement('div');
    globalPanel.className = 'global-panel';
    
    const globalHeader = document.createElement('div');
    globalHeader.className = 'global-header' + (mod.enabled ? ' enabled' : '');
    globalHeader.id = 'mod-header-' + mod.name;
    
    globalHeader.innerHTML = `<h3>${t('Global Core')}</h3>`;
    const switchDiv = document.createElement('div');
    switchDiv.className = 'switch';
    switchDiv.onclick = () => toggleModule(mod.name);
    globalHeader.appendChild(switchDiv);
    globalPanel.appendChild(globalHeader);
    
    const globalKeys = ["SilentAim", "AutoFire", "ForceFire", "Humanized", "Swap", "SaveOne", "WallCheck", "MovementFix", "QuadraticRandom", "FireDelay(ms)", "SwapDelay(ms)", "PredictDelay(ms)", "FOV", "Priority", "AimJitter"];
    
    globalKeys.forEach(k => {
        const prop = mod.properties.find(p => p.name === k);
        if (prop) globalPanel.appendChild(createControl(mod, prop));
    });
    
    dash.appendChild(globalPanel);
    
    // Weapons Container
    const weaponsPanel = document.createElement('div');
    weaponsPanel.className = 'dashboard-weapons';
    
    const weapons = ['Default', 'Pistol', 'Rifle', 'Shotgun', 'Flame', 'Rainbow', 'Electric', 'DBarrel'];
    
    weapons.forEach((w, idx) => {
        const card = document.createElement('div');
        card.className = 'weapon-card';
        card.style.animationDelay = `${idx * 0.05}s`;
        
        card.innerHTML = `
            <div class="weapon-header">
                <div class="weapon-icon">
                    <svg viewBox="0 0 24 24">${weaponIcons[w]}</svg>
                </div>
                <div class="weapon-name">${t(w)}</div>
            </div>
            <div class="weapon-settings" id="ws-${w}"></div>
        `;
        
        const settingsDiv = card.querySelector(`#ws-${w}`);
        const prefix = w === 'Default' ? 'Default' : w;
        
        ['Range', 'Smooth', 'Delay', 'AimPos', 'Predict'].forEach(suffix => {
            const propName = prefix + suffix;
            const prop = mod.properties.find(p => p.name === propName);
            if (prop) {
                // clone prop to adjust its display name to just 'Range', 'Smooth', etc.
                const cloneProp = { ...prop, name: suffix };
                const ctrl = createControl(mod, cloneProp);
                // Fix the ID back to actual property name so updateSetting works
                ctrl.id = `prop-${mod.name}-${propName}`;
                
                // Fix the onclick/onmousedown to use actual prop name
                if (prop.type === 'boolean') {
                    ctrl.onclick = () => {
                        prop.value = !prop.value;
                        ctrl.className = 'checkbox-setting' + (prop.value ? ' enabled' : '');
                        updateSetting(mod.name, prop.name, prop.value);
                    };
                } else if (prop.type === 'float' || prop.type === 'int') {
                    const track = ctrl.querySelector('.slider-track');
                    const head = ctrl.querySelector('.slider-header');
                    const fill = ctrl.querySelector('.slider-fill');
                    const valText = head.querySelector('.slider-val');
                    
                    let isDragging = false;
                    let isTextDragging = false;
                    let initialDragX = 0;
                    let initialDragVal = 0;
                    
                    const updateSlider = (e, initialX, initialVal) => {
                        if (initialX !== undefined) {
                            const delta = e.clientX - initialX;
                            const range = prop.max - prop.min;
                            let val = initialVal + (delta / 150) * range; 
                            val = Math.max(prop.min, Math.min(prop.max, val));
                            let p = (val - prop.min) / range;
                            fill.style.width = (p * 100) + '%';
                            if (prop.type === 'int') val = Math.round(val);
                            head.querySelector('.slider-val').innerText = prop.type === 'float' ? val.toFixed(2) : val;
                            prop.value = val;
                            updateSetting(mod.name, prop.name, val); // actual name
                        } else {
                            const rect = track.getBoundingClientRect();
                            let p = (e.clientX - rect.left) / rect.width;
                            p = Math.max(0, Math.min(1, p));
                            fill.style.width = (p * 100) + '%';
                            let val = prop.min + p * (prop.max - prop.min);
                            if (prop.type === 'int') val = Math.round(val);
                            head.querySelector('.slider-val').innerText = prop.type === 'float' ? val.toFixed(2) : val;
                            prop.value = val;
                            updateSetting(mod.name, prop.name, val); // actual name
                        }
                    };

                    track.onmousedown = (e) => { isDragging = true; updateSlider(e); };
                    
                    valText.onmousedown = (e) => {
                        isTextDragging = true;
                        initialDragX = e.clientX;
                        initialDragVal = prop.value;
                        e.preventDefault();
                    };

                    window.addEventListener('mouseup', () => {
                        isDragging = false;
                        isTextDragging = false;
                    });
                    
                    window.addEventListener('mousemove', (e) => { 
                        if (isDragging) updateSlider(e); 
                        if (isTextDragging) updateSlider(e, initialDragX, initialDragVal);
                    });
                } else if (prop.type === 'mode') {
                    ctrl.onclick = () => {
                        prop.value = (prop.value + 1) % prop.modes.length;
                        ctrl.querySelector('.mode-val').innerText = prop.modes[prop.value];
                        updateSetting(mod.name, prop.name, prop.value);
                    };
                }
                settingsDiv.appendChild(ctrl);
            }
        });
        
        weaponsPanel.appendChild(card);
    });
    
    dash.appendChild(weaponsPanel);
    container.appendChild(dash);
}

function renderModules() {
    if (currentCategory === 'RageBot') {
        const rageMod = modulesData.find(m => m.name === 'RageBot');
        if (rageMod) {
            renderRageBot(rageMod);
            return;
        }
    }
    
    const container = document.getElementById('modules-container');
    container.innerHTML = '';
    
    // Re-add normal grid class
    container.className = 'modules-grid';
    
    const mods = modulesData.filter(m => (m.category || 'Misc') === currentCategory);
    
    mods.forEach((mod, index) => {
        const hasSettings = mod.properties && mod.properties.length > 0;
        
        const gb = document.createElement('div');
        gb.className = 'group-box' + (hasSettings ? ' has-settings' : '') + (mod.expanded ? ' expanded' : '');
        gb.style.animationDelay = `${index * 0.05}s`;
        
        // Header
        const header = document.createElement('div');
        header.id = 'mod-header-' + mod.name;
        header.className = 'module-header' + (mod.enabled ? ' enabled' : '');
        
        const info = document.createElement('div');
        info.className = 'module-info';
        info.innerHTML = `
            <span class="module-name">${t(mod.name)}</span>
            <svg class="expand-icon" viewBox="0 0 24 24"><path d="M7 10l5 5 5-5z"/></svg>
        `;
        
        const switchDiv = document.createElement('div');
        switchDiv.className = 'switch';
        
        header.appendChild(info);
        header.appendChild(switchDiv);
        
        header.onclick = (e) => {
            if (e.target.closest('.switch')) {
                toggleModule(mod.name);
                return;
            }
            if (hasSettings) {
                mod.expanded = !mod.expanded;
                if (mod.expanded) gb.classList.add('expanded');
                else gb.classList.remove('expanded');
            }
        };
        
        gb.appendChild(header);
        
        if (hasSettings) {
            const settingsContainer = document.createElement('div');
            settingsContainer.className = 'settings-container';
            
            const divider = document.createElement('div');
            divider.className = 'settings-inner-divider';
            settingsContainer.appendChild(divider);
            
            mod.properties.forEach(prop => {
                settingsContainer.appendChild(createControl(mod, prop));
            });
            gb.appendChild(settingsContainer);
        }
        container.appendChild(gb);
    });
}

function render() {
    renderTabs();
    
    const container = document.getElementById('modules-container');
    // Ensure parent classes are handled properly
    if (currentCategory === 'RageBot') {
        container.className = ''; // handled internally by renderRageBot
    } else {
        container.className = 'modules-grid';
    }
    
    renderModules();
}

function updateDOM() {
    modulesData.forEach(mod => {
        const header = document.getElementById('mod-header-' + mod.name);
        if (header) {
            if (mod.enabled) header.classList.add('enabled');
            else header.classList.remove('enabled');
        }
        
        if (mod.properties) {
            mod.properties.forEach(prop => {
                if (prop.type === 'boolean') {
                    const chk = document.getElementById(`prop-${mod.name}-${prop.name}`);
                    if(chk) {
                        if (prop.value) chk.classList.add('enabled');
                        else chk.classList.remove('enabled');
                    }
                }
            });
        }
    });
}

fetchModules();
setInterval(fetchModules, 1000);
