// Seed state matching Neon PostgreSQL schema
let wizards = [
    { wizardId: 1, name: "Harry Potter", house: "Gryffindor" },
    { wizardId: 2, name: "Draco Malfoy", house: "Slytherin" },
    { wizardId: 3, name: "Hermione Granger", house: "Gryffindor" },
    { wizardId: 4, name: "Bellatrix Lestrange", house: "Slytherin" }
];

let vaults = [
    { vaultId: 687, wizardId: 1, security: "STANDARD", galleons: 50625, sickles: 340, knuts: 120 },
    { vaultId: 101, wizardId: 2, security: "DRAGON_GUARDED", galleons: 250000, sickles: 1000, knuts: 500 },
    { vaultId: 314, wizardId: 3, security: "STANDARD", galleons: 1200, sickles: 85, knuts: 40 },
    { vaultId: 711, wizardId: 4, security: "DRAGON_GUARDED", galleons: 180000, sickles: 0, knuts: 0 }
];

let staff = [
    { workId: 1, name: "Griphook", occupation: "CLERK", breed: "GOBLIN", workDays: ["Monday", "Tuesday", "Wednesday", "Thursday", "Friday"] },
    { workId: 2, name: "Bill Weasley", occupation: "CURSE_BREAKER", breed: "HUMAN", workDays: ["Monday", "Wednesday", "Friday"] },
    { workId: 3, name: "Bogrod", occupation: "GUARD", breed: "GOBLIN", workDays: ["Saturday", "Sunday"] }
];

const fxRates = { CAD: 9.25, GBP: 5.00 };

function logSQL(msg, type = "normal") {
    const feed = document.getElementById("log-feed");
    const entry = document.createElement("div");
    entry.className = `log-entry ${type}`;
    const time = new Date().toLocaleTimeString();
    entry.textContent = `[${time}] ${msg}`;
    feed.prepend(entry);
}

function switchTab(tabId, btn) {
    document.querySelectorAll(".tab-section").forEach(s => s.classList.remove("active"));
    document.querySelectorAll(".tab-btn").forEach(b => b.classList.remove("active"));
    document.getElementById(tabId).classList.add("active");
    btn.classList.add("active");
}

function calcNetWorthGalleons(g, s, k) {
    return (g + s / 17.0 + k / 493.0).toFixed(2);
}

function refreshAll() {
    renderLeaderboard();
    populateDropdowns();
    renderWizardPortfolio();
    renderStaff();
}

function renderLeaderboard() {
    const tbody = document.getElementById("leaderboard-body");
    const ranked = wizards.map(w => {
        const owned = vaults.filter(v => v.wizardId === w.wizardId);
        const totalG = owned.reduce((sum, v) => sum + v.galleons, 0);
        const totalS = owned.reduce((sum, v) => sum + v.sickles, 0);
        const totalK = owned.reduce((sum, v) => sum + v.knuts, 0);
        const netWorth = parseFloat(calcNetWorthGalleons(totalG, totalS, totalK));
        return { ...w, vaultCount: owned.length, totalG, totalS, totalK, netWorth };
    }).sort((a, b) => b.netWorth - a.netWorth);

    tbody.innerHTML = ranked.map((r, idx) => `
        <tr>
            <td><strong>#${idx + 1}</strong></td>
            <td><strong>${r.name}</strong></td>
            <td>${r.house}</td>
            <td><span class="pill">${r.vaultCount} vault(s)</span></td>
            <td>${r.totalG.toLocaleString()}</td>
            <td>${r.totalS.toLocaleString()}</td>
            <td>${r.totalK.toLocaleString()}</td>
            <td><strong>${r.netWorth.toLocaleString()} G</strong></td>
        </tr>
    `).join("");
}

function populateDropdowns() {
    const wizOptions = wizards.map(w => `<option value="${w.wizardId}">#${w.wizardId} — ${w.name} (${w.house})</option>`).join("");
    document.getElementById("inspect-wizard-select").innerHTML = wizOptions;
    document.getElementById("existing-wizard-select").innerHTML = wizOptions;

    const vaultOptions = vaults.map(v => {
        const owner = wizards.find(w => w.wizardId === v.wizardId)?.name || "Unknown";
        return `<option value="${v.vaultId}">Vault #${v.vaultId} (${owner} — ${v.galleons.toLocaleString()} G)</option>`;
    }).join("");
    document.getElementById("tx-from-vault").innerHTML = vaultOptions;
    document.getElementById("tx-to-vault").innerHTML = vaultOptions;
    if (vaults.length > 1) document.getElementById("tx-to-vault").selectedIndex = 1;
    document.getElementById("fx-vault").innerHTML = vaultOptions;

    document.getElementById("shift-staff-select").innerHTML = staff.map(s =>
        `<option value="${s.workId}">#${s.workId} — ${s.name} (${s.occupation})</option>`
    ).join("");
}

function renderWizardPortfolio() {
    const wizardId = parseInt(document.getElementById("inspect-wizard-select").value);
    const wiz = wizards.find(w => w.wizardId === wizardId);
    const owned = vaults.filter(v => v.wizardId === wizardId);

    const totalG = owned.reduce((s, v) => s + v.galleons, 0);
    const totalS = owned.reduce((s, v) => s + v.sickles, 0);
    const totalK = owned.reduce((s, v) => s + v.knuts, 0);

    document.getElementById("wizard-total-summary").innerHTML =
        `Combined Balance for <strong>${wiz.name}</strong> (${owned.length} vault(s)): ` +
        `<span style="color:var(--crimson-seal)">${totalG.toLocaleString()} Galleons, ${totalS} Sickles, ${totalK} Knuts</span>`;

    document.getElementById("wizard-vaults-body").innerHTML = owned.map(v => `
        <tr>
            <td><strong>#${v.vaultId}</strong></td>
            <td><span class="pill ${v.security === 'DRAGON_GUARDED' ? 'dragon' : ''}">${v.security}</span></td>
            <td>${v.galleons.toLocaleString()}</td>
            <td>${v.sickles}</td>
            <td>${v.knuts}</td>
        </tr>
    `).join("");
}

function toggleOpenMode() {
    const mode = document.getElementById("open-mode").value;
    document.getElementById("existing-wizard-group").style.display = mode === "existing" ? "block" : "none";
    document.getElementById("new-wizard-group").style.display = mode === "new" ? "block" : "none";
}

function openVaultAction() {
    const mode = document.getElementById("open-mode").value;
    const vaultId = parseInt(document.getElementById("new-vault-id").value);
    const security = document.getElementById("new-vault-security").value;
    const galleons = parseInt(document.getElementById("new-vault-galleons").value) || 0;

    if (!vaultId || vaults.some(v => v.vaultId === vaultId)) {
        logSQL(`ERROR: Vault #${vaultId} already exists or is invalid! Transaction rolled back.`, "error");
        return;
    }

    let targetWizardId;
    let ownerName;

    if (mode === "new") {
        ownerName = document.getElementById("new-wizard-name").value.trim();
        const house = document.getElementById("new-wizard-house").value;
        if (!ownerName) {
            logSQL("ERROR: Wizard name cannot be empty!", "error");
            return;
        }
        targetWizardId = wizards.length + 1;
        wizards.push({ wizardId: targetWizardId, name: ownerName, house });
        logSQL(`BEGIN; INSERT INTO wizards (name, house) VALUES ('${ownerName}', '${house}') -> wizard_id=${targetWizardId}`, "lock");
    } else {
        targetWizardId = parseInt(document.getElementById("existing-wizard-select").value);
        ownerName = wizards.find(w => w.wizardId === targetWizardId).name;
    }

    vaults.push({ vaultId, wizardId: targetWizardId, security, galleons, sickles: 0, knuts: 0 });
    logSQL(`INSERT INTO vaults VALUES (${vaultId}, ${targetWizardId}, '${security}', ${galleons}, 0, 0); COMMIT;`, "lock");
    document.getElementById("new-vault-id").value = vaultId + 1;
    refreshAll();
}

function executeTransfer() {
    const fromId = parseInt(document.getElementById("tx-from-vault").value);
    const toId = parseInt(document.getElementById("tx-to-vault").value);
    const currency = document.getElementById("tx-currency").value;
    const amount = parseInt(document.getElementById("tx-amount").value);

    if (fromId === toId) {
        logSQL("ERROR: Cannot transfer to the same vault!", "error");
        return;
    }
    if (!amount || amount <= 0) {
        logSQL("ERROR: Transfer amount must be positive!", "error");
        return;
    }

    const firstLock = Math.min(fromId, toId);
    const secondLock = Math.max(fromId, toId);
    const fromVault = vaults.find(v => v.vaultId === fromId);
    const toVault = vaults.find(v => v.vaultId === toId);

    const fieldMap = { GALLEON: "galleons", SICKLE: "sickles", KNUT: "knuts" };
    const field = fieldMap[currency];

    if (fromVault[field] < amount) {
        logSQL(`ROLLBACK: Goblin Alert! Vault #${fromId} only has ${fromVault[field]} ${currency}. Overdraft blocked.`, "error");
        return;
    }

    fromVault[field] -= amount;
    toVault[field] += amount;

    logSQL(`BEGIN; SELECT ... FROM vaults WHERE vault_id IN (${firstLock}, ${secondLock}) ORDER BY vault_id ASC FOR UPDATE; -> Transferred ${amount} ${currency} (#${fromId} -> #${toId}); COMMIT;`, "lock");
    refreshAll();
}

function executeFX() {
    const vaultId = parseInt(document.getElementById("fx-vault").value);
    const curr = document.getElementById("fx-currency").value;
    const muggleAmount = parseFloat(document.getElementById("fx-amount").value);
    const rate = fxRates[curr];

    const galleonsCredited = Math.floor(muggleAmount / rate);
    if (galleonsCredited <= 0) {
        logSQL(`ERROR: ${muggleAmount} ${curr} is less than 1 Galleon (Rate: ${rate}).`, "error");
        return;
    }

    const vault = vaults.find(v => v.vaultId === vaultId);
    vault.galleons += galleonsCredited;

    logSQL(`BEGIN; SELECT rate FROM exchange_rates WHERE to_currency='${curr}' FOR UPDATE; SELECT * FROM vaults WHERE vault_id=${vaultId} FOR UPDATE; -> Credited +${galleonsCredited} Galleons (FLOOR(${muggleAmount}/${rate})); COMMIT;`, "lock");
    refreshAll();
}

function renderStaff() {
    document.getElementById("staff-body").innerHTML = staff.map(s => `
        <tr>
            <td>#${s.workId}</td>
            <td><strong>${s.name}</strong></td>
            <td>${s.occupation}</td>
            <td>${s.breed}</td>
            <td><code>ARRAY[${s.workDays.map(d => `'${d}'`).join(", ")}]</code></td>
            <td><button class="action-btn danger-btn" onclick="fireStaff(${s.workId})">Fire</button></td>
        </tr>
    `).join("");
}

function updateShiftAction() {
    const workId = parseInt(document.getElementById("shift-staff-select").value);
    const raw = document.getElementById("shift-days-input").value;
    const days = raw.split(",").map(d => d.trim()).filter(Boolean);
    const member = staff.find(s => s.workId === workId);
    if (!member || days.length === 0) return;

    member.workDays = days;
    logSQL(`BEGIN; SELECT * FROM staff FOR UPDATE; UPDATE staff SET work_days = string_to_array('${days.join(",")}', ',') WHERE work_id = ${workId}; COMMIT;`, "lock");
    refreshAll();
}

function hireStaffAction() {
    const name = document.getElementById("hire-name").value.trim();
    const role = document.getElementById("hire-role").value;
    if (!name) {
        logSQL("ERROR: Staff name is required!", "error");
        return;
    }
    const newId = staff.length ? Math.max(...staff.map(s => s.workId)) + 1 : 1;
    staff.push({ workId: newId, name, occupation: role, breed: "GOBLIN", workDays: ["Monday", "Tuesday", "Wednesday", "Thursday", "Friday"] });
    logSQL(`INSERT INTO staff (name, occupation, breed) VALUES ('${name}', '${role}', 'GOBLIN'); COMMIT;`, "lock");
    document.getElementById("hire-name").value = "";
    refreshAll();
}

function fireStaff(workId) {
    staff = staff.filter(s => s.workId !== workId);
    logSQL(`DELETE FROM staff WHERE work_id = ${workId}; COMMIT;`, "lock");
    refreshAll();
}

// Initial boot
logSQL("Connected to Gringotts Core Ledger Simulator. All constraints and locks active.");
refreshAll();