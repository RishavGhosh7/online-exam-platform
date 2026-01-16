let currentUser = null;

document.addEventListener('DOMContentLoaded', async () => {
    currentUser = await checkAuth();
    if (!currentUser) return;

    if (currentUser.role === 'ADMIN') {
        document.getElementById('studentDashboard').style.display = 'none';
        document.getElementById('adminDashboard').style.display = 'block';
        return;
    }

    loadExams();
    loadResults();
});

async function loadExams() {
    try {
        const response = await fetch('/api/exams', {
            credentials: 'include'
        });
        const data = await response.json();
        
        if (data.success) {
            displayExams(data.data);
        }
    } catch (error) {
        console.error('Error loading exams:', error);
    }
}

function displayExams(exams) {
    const container = document.getElementById('examsList');
    if (!container) return;

    if (exams.length === 0) {
        container.innerHTML = '<p>No exams available at this time.</p>';
        return;
    }

    container.innerHTML = exams.map(exam => {
        const startDate = exam.startDate ? new Date(exam.startDate).toLocaleString() : 'Not scheduled';
        const endDate = exam.endDate ? new Date(exam.endDate).toLocaleString() : 'No end date';
        
        return `
            <div class="exam-card">
                <h4>${exam.title}</h4>
                <p><strong>Description:</strong> ${exam.description || 'N/A'}</p>
                <p><strong>Duration:</strong> ${exam.duration} minutes</p>
                <p><strong>Total Marks:</strong> ${exam.totalMarks}</p>
                <p><strong>Passing Marks:</strong> ${exam.passingMarks}</p>
                <p><strong>Start Date:</strong> ${startDate}</p>
                <p><strong>End Date:</strong> ${endDate}</p>
                <p><strong>Max Attempts:</strong> ${exam.maxAttempts}</p>
                <a href="/exam.html?id=${exam.id}" class="btn-primary">Take Exam</a>
            </div>
        `;
    }).join('');
}

async function loadResults() {
    try {
        const response = await fetch('/api/results', {
            credentials: 'include'
        });
        const data = await response.json();
        
        if (data.success) {
            displayResults(data.data);
        }
    } catch (error) {
        console.error('Error loading results:', error);
    }
}

function displayResults(results) {
    const container = document.getElementById('resultsList');
    if (!container) return;

    if (results.length === 0) {
        container.innerHTML = '<p>No results available.</p>';
        return;
    }

    container.innerHTML = results.map(result => {
        return `
            <div class="result-item">
                <h4>Result #${result.id}</h4>
                <p><strong>Attempt:</strong> ${result.attemptNumber}</p>
                <p><strong>Score:</strong> ${result.obtainedMarks} / ${result.totalMarks}</p>
                <p><strong>Percentage:</strong> ${result.percentage.toFixed(2)}%</p>
                <p><strong>Status:</strong> <span class="status ${result.status.toLowerCase()}">${result.status}</span></p>
                <a href="/results.html?id=${result.id}" class="btn-primary">View Details</a>
            </div>
        `;
    }).join('');
}
