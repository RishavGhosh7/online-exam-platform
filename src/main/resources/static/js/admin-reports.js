let results = [];
let exams = [];
let currentUser = null;
let currentExamId = null;

document.addEventListener('DOMContentLoaded', async () => {
    currentUser = await checkAuth();
    if (!currentUser || currentUser.role !== 'ADMIN') {
        window.location.href = '/dashboard.html';
        return;
    }

    await loadExams();
    await loadResults();
    setupEventListeners();
});

function setupEventListeners() {
    document.getElementById('examFilter').addEventListener('change', (e) => {
        currentExamId = e.target.value || null;
        filterResults(currentExamId);
    });

    document.getElementById('exportBtn').addEventListener('click', () => {
        exportResults('excel');
    });

    const exportCsvBtn = document.getElementById('exportCsvBtn');
    if (exportCsvBtn) {
        exportCsvBtn.addEventListener('click', () => {
            exportResults('csv');
        });
    }
}

async function loadExams() {
    try {
        const response = await fetch('/api/admin/exams', {
            credentials: 'include'
        });
        const data = await response.json();
        
        if (data.success) {
            exams = data.data;
            const filterSelect = document.getElementById('examFilter');
            filterSelect.innerHTML = '<option value="">All Exams</option>' + 
                exams.map(exam => `<option value="${exam.id}">${exam.title}</option>`).join('');
        }
    } catch (error) {
        console.error('Error loading exams:', error);
    }
}

async function loadResults(examId = null) {
    try {
        const url = examId ? `/api/admin/results/exam/${examId}` : '/api/admin/results';
        const response = await fetch(url, {
            credentials: 'include'
        });
        const data = await response.json();
        
        if (data.success) {
            results = data.data;
            displayResults(results);
        }
    } catch (error) {
        console.error('Error loading results:', error);
        showError('Failed to load results');
    }
}

function filterResults(examId) {
    currentExamId = examId || null;
    if (examId) {
        loadResults(examId);
    } else {
        loadResults();
    }
}

async function exportResults(format) {
    try {
        const examIdParam = currentExamId ? `?examId=${currentExamId}` : '';
        const url = `/api/admin/results/export/${format}${examIdParam}`;
        
        const response = await fetch(url, {
            method: 'GET',
            credentials: 'include'
        });

        if (!response.ok) {
            showError(`Failed to export results: ${response.status}`);
            return;
        }

        const blob = await response.blob();
        const downloadUrl = window.URL.createObjectURL(blob);
        const link = document.createElement('a');
        link.href = downloadUrl;
        
        const contentDisposition = response.headers.get('Content-Disposition');
        let filename = format === 'excel' ? 'results.xlsx' : 'results.csv';
        if (contentDisposition) {
            const filenameMatch = contentDisposition.match(/filename="?(.+)"?/);
            if (filenameMatch) {
                filename = filenameMatch[1];
            }
        }
        
        link.download = filename;
        link.style.display = 'none';
        document.body.appendChild(link);
        link.click();
        document.body.removeChild(link);
        window.URL.revokeObjectURL(downloadUrl);
    } catch (error) {
        console.error('Error exporting results:', error);
        showError('Failed to export results: ' + error.message);
    }
}

function displayResults(resultsList) {
    const tbody = document.getElementById('resultsTableBody');
    
    if (resultsList.length === 0) {
        tbody.innerHTML = '<tr><td colspan="9" style="text-align: center;">No results found.</td></tr>';
        return;
    }

    // We need to get exam and user details - for now showing basic info
    tbody.innerHTML = resultsList.map(result => {
        const submittedDate = new Date(result.submittedAt).toLocaleString();
        const statusClass = result.status === 'PASS' ? 'pass' : 'fail';
        const timeTaken = result.timeTaken ? `${Math.floor(result.timeTaken / 60)}:${(result.timeTaken % 60).toString().padStart(2, '0')}` : 'N/A';
        const userName = result.user ? (result.user.username || `${result.user.firstName || ''} ${result.user.lastName || ''}`.trim() || `User ${result.userId}`) : `User ${result.userId}`;
        const examTitle = result.exam ? result.exam.title : `Exam ${result.examId}`;
        
        return `
            <tr>
                <td>${result.id}</td>
                <td>${userName}</td>
                <td>${examTitle}</td>
                <td>${result.attemptNumber}</td>
                <td>${result.obtainedMarks} / ${result.totalMarks}</td>
                <td>${result.percentage.toFixed(2)}%</td>
                <td><span class="status ${statusClass}">${result.status}</span></td>
                <td>${submittedDate}</td>
                <td>
                    <button class="btn-primary btn-small" onclick="viewDetails(${result.id})">View</button>
                </td>
            </tr>
        `;
    }).join('');
}

function viewDetails(resultId) {
    window.location.href = `/results.html?id=${resultId}`;
}

function showError(message) {
    alert(message);
}
