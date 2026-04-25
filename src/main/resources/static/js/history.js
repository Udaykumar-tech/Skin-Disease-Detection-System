// =========================================
// history.js - Prediction History Page
// =========================================

let allPredictions = [];

async function loadHistory() {
    try {
        const response = await fetch('/api/v1/predictions');
        allPredictions = await response.json();
        renderTable(allPredictions);
        loadStats();
    } catch (e) {
        document.getElementById('historyBody').innerHTML =
            '<tr><td colspan="8" class="text-muted text-center">Could not load history.</td></tr>';
    }
}

async function loadStats() {
    const statsRow = document.getElementById('statsRow');
    try {
        const statsRes = await fetch('/api/v1/predictions/stats');
        const stats = await statsRes.json();

        const total = allPredictions.length;
        const highSeverity = allPredictions.filter(p => p.severityLevel === 'HIGH').length;
        const topDisease = Object.entries(stats).sort((a, b) => b[1] - a[1])[0];

        statsRow.innerHTML = `
            <div class="stat-card">
                <div class="stat-value">${total}</div>
                <div class="stat-label"><i class="fas fa-vials"></i> Total Analyses</div>
            </div>
            <div class="stat-card">
                <div class="stat-value" style="color:#dc2626">${highSeverity}</div>
                <div class="stat-label"><i class="fas fa-exclamation-triangle"></i> High Severity Cases</div>
            </div>
            <div class="stat-card">
                <div class="stat-value" style="font-size:1.1rem">${topDisease ? topDisease[0] : 'N/A'}</div>
                <div class="stat-label"><i class="fas fa-chart-bar"></i> Most Common Disease</div>
            </div>
            <div class="stat-card">
                <div class="stat-value">${Object.keys(stats).length}</div>
                <div class="stat-label"><i class="fas fa-list"></i> Unique Diseases Found</div>
            </div>
        `;
    } catch (e) {
        statsRow.innerHTML = '';
    }
}

function renderTable(predictions) {
    const tbody = document.getElementById('historyBody');
    if (predictions.length === 0) {
        tbody.innerHTML = '<tr><td colspan="8" class="text-muted text-center">No predictions found.</td></tr>';
        return;
    }

    tbody.innerHTML = predictions.map(p => `
        <tr>
            <td><strong>#${p.id}</strong></td>
            <td>${p.patientName || 'N/A'}</td>
            <td>${p.patientAge || '-'}</td>
            <td><strong>${p.predictedDisease}</strong></td>
            <td>
                <div style="display:flex; align-items:center; gap:6px;">
                    <div style="flex:1; background:#e2e8f0; border-radius:99px; height:6px; min-width:60px;">
                        <div style="width:${p.confidenceScore || 0}%; height:100%; background:#2563eb; border-radius:99px;"></div>
                    </div>
                    <span style="font-size:0.8rem; color:#64748b">${p.confidenceScore ? p.confidenceScore.toFixed(1) : 0}%</span>
                </div>
            </td>
            <td><span class="badge badge-${p.severityLevel || 'NONE'}">${p.severityLevel || 'N/A'}</span></td>
            <td style="font-size:0.82rem; color:#64748b">${formatDate(p.createdAt)}</td>
            <td>
                <button class="btn btn-sm btn-danger" onclick="deletePrediction(${p.id})">
                    <i class="fas fa-trash"></i>
                </button>
            </td>
        </tr>`).join('');
}

function filterTable() {
    const query = document.getElementById('searchInput').value.toLowerCase();
    const filtered = allPredictions.filter(p =>
        (p.patientName || '').toLowerCase().includes(query) ||
        (p.predictedDisease || '').toLowerCase().includes(query)
    );
    renderTable(filtered);
}

async function deletePrediction(id) {
    if (!confirm(`Delete prediction #${id}?`)) return;
    try {
        await fetch(`/api/v1/predictions/${id}`, { method: 'DELETE' });
        allPredictions = allPredictions.filter(p => p.id !== id);
        renderTable(allPredictions);
        loadStats();
    } catch (e) {
        alert('Delete failed.');
    }
}

function formatDate(dateStr) {
    if (!dateStr) return '';
    const d = new Date(dateStr);
    return d.toLocaleDateString('en-IN', { day: '2-digit', month: 'short', year: 'numeric', hour: '2-digit', minute: '2-digit' });
}

loadHistory();
