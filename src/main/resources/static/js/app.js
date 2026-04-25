// =========================================
// app.js - Skin Disease Detection Frontend
// Author: Ramanaboina Venkata Uday Kumar
// =========================================

let selectedFile = null;

// ---- Drag & Drop ----
const dropZone = document.getElementById('dropZone');
const imageInput = document.getElementById('imageInput');

dropZone.addEventListener('dragover', (e) => {
    e.preventDefault();
    dropZone.classList.add('drag-over');
});
dropZone.addEventListener('dragleave', () => dropZone.classList.remove('drag-over'));
dropZone.addEventListener('drop', (e) => {
    e.preventDefault();
    dropZone.classList.remove('drag-over');
    const file = e.dataTransfer.files[0];
    if (file && file.type.startsWith('image/')) handleFileSelect(file);
});
imageInput.addEventListener('change', (e) => {
    if (e.target.files[0]) handleFileSelect(e.target.files[0]);
});

function handleFileSelect(file) {
    selectedFile = file;
    const reader = new FileReader();
    reader.onload = (e) => {
        document.getElementById('imagePreview').src = e.target.result;
        document.getElementById('previewContainer').classList.remove('hidden');
        document.getElementById('dropZone').classList.add('hidden');
        document.getElementById('analyzeBtn').disabled = false;
    };
    reader.readAsDataURL(file);
}

function clearImage() {
    selectedFile = null;
    imageInput.value = '';
    document.getElementById('previewContainer').classList.add('hidden');
    document.getElementById('dropZone').classList.remove('hidden');
    document.getElementById('analyzeBtn').disabled = true;
    document.getElementById('resultCard').classList.add('hidden');
}

// ---- Analyze ----
async function analyzeImage() {
    if (!selectedFile) {
        alert('Please select an image first.');
        return;
    }

    const patientName = document.getElementById('patientName').value || 'Anonymous';
    const patientAge = document.getElementById('patientAge').value || 0;

    // Show loading
    document.getElementById('loadingDiv').classList.remove('hidden');
    document.getElementById('resultCard').classList.add('hidden');
    document.getElementById('analyzeBtn').disabled = true;

    try {
        const formData = new FormData();
        formData.append('image', selectedFile);
        formData.append('patientName', patientName);
        formData.append('patientAge', patientAge);

        const response = await fetch('/api/v1/predictions/analyze', {
            method: 'POST',
            body: formData
        });

        const result = await response.json();
        document.getElementById('loadingDiv').classList.add('hidden');

        if (result.success) {
            renderResult(result);
            loadRecentHistory();
        } else {
            showError(result.errorMessage || 'Analysis failed. Please try again.');
        }
    } catch (error) {
        document.getElementById('loadingDiv').classList.add('hidden');
        showError('Could not connect to the server. Please ensure the backend is running.');
        console.error('Error:', error);
    } finally {
        document.getElementById('analyzeBtn').disabled = false;
    }
}

function renderResult(result) {
    const severityColors = {
        'HIGH': '#dc2626', 'MEDIUM': '#d97706', 'LOW': '#16a34a', 'NONE': '#0284c7', 'UNKNOWN': '#64748b'
    };
    const color = severityColors[result.severityLevel] || '#64748b';
    const confidence = result.confidenceScore ? result.confidenceScore.toFixed(1) : '0.0';

    document.getElementById('resultBody').innerHTML = `
        <div style="display:flex; justify-content:space-between; align-items:flex-start; flex-wrap:wrap; gap:1rem;">
            <div>
                <p style="color:#64748b; font-size:0.85rem; margin-bottom:4px;">DETECTED CONDITION</p>
                <div class="result-disease" style="color:${color}">${result.predictedDisease}</div>
                <span class="badge badge-${result.severityLevel || 'NONE'}">
                    Severity: ${result.severityLevel || 'N/A'}
                </span>
            </div>
            <div style="text-align:right;">
                <p style="color:#64748b; font-size:0.85rem;">CONFIDENCE</p>
                <p style="font-size:2rem; font-weight:700; color:${color}">${confidence}%</p>
            </div>
        </div>
        <div class="confidence-bar" style="margin-top:1rem">
            <div class="confidence-fill" style="width:0%; background: linear-gradient(90deg, ${color}88, ${color});"
                 id="confFill"></div>
        </div>
        <div class="recommendation-box">
            <strong><i class="fas fa-stethoscope"></i> Recommendation:</strong><br/>
            ${result.recommendation}
        </div>
        <div style="display:grid; grid-template-columns:1fr 1fr 1fr; gap:1rem; margin-top:1.2rem; font-size:0.85rem; color:#64748b;">
            <div><strong>Patient:</strong><br/>${result.patientName || 'N/A'}</div>
            <div><strong>Age:</strong><br/>${result.patientAge || 'N/A'}</div>
            <div><strong>Record ID:</strong><br/>#${result.id}</div>
        </div>
    `;

    document.getElementById('resultCard').classList.remove('hidden');
    document.getElementById('resultCard').scrollIntoView({ behavior: 'smooth' });

    // Animate confidence bar
    setTimeout(() => {
        const fill = document.getElementById('confFill');
        if (fill) fill.style.width = confidence + '%';
    }, 100);
}

function showError(message) {
    document.getElementById('resultBody').innerHTML = `
        <div style="color:#dc2626; display:flex; align-items:center; gap:8px;">
            <i class="fas fa-exclamation-circle fa-2x"></i>
            <div>
                <strong>Analysis Failed</strong><br/>
                <span style="font-size:0.9rem">${message}</span>
            </div>
        </div>`;
    document.getElementById('resultCard').classList.remove('hidden');
}

// ---- Recent History ----
async function loadRecentHistory() {
    try {
        const response = await fetch('/api/v1/predictions');
        const predictions = await response.json();
        const recent = predictions.slice(0, 5);

        const container = document.getElementById('recentHistory');
        if (recent.length === 0) {
            container.innerHTML = '<p class="text-muted">No analyses yet. Upload an image above to begin.</p>';
            return;
        }

        container.innerHTML = recent.map(p => `
            <div class="history-item">
                <div>
                    <strong>${p.predictedDisease}</strong>
                    <span style="font-size:0.8rem; color:#64748b; margin-left:8px;">— ${p.patientName || 'N/A'}</span>
                </div>
                <div style="display:flex; align-items:center; gap:0.75rem;">
                    <span class="badge badge-${p.severityLevel || 'NONE'}">${p.severityLevel || 'N/A'}</span>
                    <span style="font-size:0.78rem; color:#94a3b8">${formatDate(p.createdAt)}</span>
                </div>
            </div>`).join('');
    } catch (e) {
        document.getElementById('recentHistory').innerHTML = '<p class="text-muted">Could not load history.</p>';
    }
}

function formatDate(dateStr) {
    if (!dateStr) return '';
    const d = new Date(dateStr);
    return d.toLocaleDateString('en-IN', { day: '2-digit', month: 'short', year: 'numeric' });
}

// Init
loadRecentHistory();
