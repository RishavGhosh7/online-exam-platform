let currentUser = null;

document.addEventListener('DOMContentLoaded', async () => {
    currentUser = await checkAuth();
    if (!currentUser) return;

    if (currentUser.role !== 'ADMIN') {
        document.getElementById('adminDashboard').style.display = 'none';
        return;
    }

    loadAdminStats();
});

async function loadAdminStats() {
    try {
        const examsResponse = await fetch('/api/admin/exams', {
            credentials: 'include'
        });
        const examsData = await examsResponse.json();
        
        if (examsData.success) {
            document.getElementById('examCount').textContent = examsData.data.length;
        }

        const resultsResponse = await fetch('/api/admin/results', {
            credentials: 'include'
        });
        const resultsData = await resultsResponse.json();
        
        if (resultsData.success) {
            document.getElementById('resultCount').textContent = resultsData.data.length;
        }
    } catch (error) {
        console.error('Error loading admin stats:', error);
    }
}
