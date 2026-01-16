let exams = [];
let currentUser = null;

document.addEventListener('DOMContentLoaded', async () => {
    currentUser = await checkAuth();
    if (!currentUser || currentUser.role !== 'ADMIN') {
        window.location.href = '/dashboard.html';
        return;
    }

    loadExams();
    setupEventListeners();
});

function setupEventListeners() {
    document.getElementById('createExamBtn').addEventListener('click', () => {
        openModal();
    });

    document.querySelector('.close').addEventListener('click', closeModal);
    
    document.getElementById('examForm').addEventListener('submit', handleExamSubmit);

    window.onclick = function(event) {
        const modal = document.getElementById('examModal');
        if (event.target === modal) {
            closeModal();
        }
    }
}

async function loadExams() {
    try {
        const response = await fetch('/api/admin/exams', {
            credentials: 'include'
        });
        
        if (!response.ok) {
            const errorData = await response.json().catch(() => ({ message: 'Failed to load exams' }));
            showError(errorData.message || `Error ${response.status}: Failed to load exams`);
            return;
        }
        
        const data = await response.json();
        
        if (data.success) {
            exams = data.data || [];
            displayExams(exams);
        } else {
            showError(data.message || 'Failed to load exams');
        }
    } catch (error) {
        console.error('Error loading exams:', error);
        showError('Failed to load exams: ' + error.message);
    }
}

function displayExams(examsList) {
    const tbody = document.getElementById('examsTableBody');
    
    if (examsList.length === 0) {
        tbody.innerHTML = '<tr><td colspan="9" style="text-align: center;">No exams found. Create your first exam!</td></tr>';
        return;
    }

    tbody.innerHTML = examsList.map(exam => {
        const startDate = exam.startDate ? new Date(exam.startDate).toLocaleString() : 'Not set';
        const endDate = exam.endDate ? new Date(exam.endDate).toLocaleString() : 'Not set';
        const status = exam.isActive ? '<span class="status pass">Active</span>' : '<span class="status fail">Inactive</span>';
        
        return `
            <tr>
                <td>${exam.id}</td>
                <td>${exam.title}</td>
                <td>${exam.duration} min</td>
                <td>${exam.totalMarks}</td>
                <td>${startDate}</td>
                <td>${endDate}</td>
                <td>${exam.maxAttempts}</td>
                <td>${status}</td>
                <td>
                    <div class="action-buttons">
                        <button class="btn-primary btn-small" onclick="editExam(${exam.id})">Edit</button>
                        <button class="btn-secondary btn-small" onclick="manageQuestions(${exam.id})">Questions</button>
                        <button class="btn-danger btn-small" onclick="deleteExam(${exam.id})">Delete</button>
                    </div>
                </td>
            </tr>
        `;
    }).join('');
}

function openModal(exam = null) {
    const modal = document.getElementById('examModal');
    const form = document.getElementById('examForm');
    const title = document.getElementById('modalTitle');
    
    if (exam) {
        title.textContent = 'Edit Exam';
        document.getElementById('examId').value = exam.id;
        document.getElementById('title').value = exam.title || '';
        document.getElementById('description').value = exam.description || '';
        document.getElementById('duration').value = exam.duration || '';
        document.getElementById('totalMarks').value = exam.totalMarks || '';
        document.getElementById('passingMarks').value = exam.passingMarks || '';
        document.getElementById('maxAttempts').value = exam.maxAttempts || 1;
        document.getElementById('isActive').checked = exam.isActive !== false;
        
        if (exam.startDate) {
            const startDate = new Date(exam.startDate);
            document.getElementById('startDate').value = startDate.toISOString().slice(0, 16);
        }
        if (exam.endDate) {
            const endDate = new Date(exam.endDate);
            document.getElementById('endDate').value = endDate.toISOString().slice(0, 16);
        }
    } else {
        title.textContent = 'Create Exam';
        form.reset();
        document.getElementById('examId').value = '';
        document.getElementById('isActive').checked = true;
    }
    
    modal.style.display = 'block';
}

function closeModal() {
    document.getElementById('examModal').style.display = 'none';
    document.getElementById('examForm').reset();
}

async function handleExamSubmit(e) {
    e.preventDefault();
    
    const examId = document.getElementById('examId').value;
    const examData = {
        title: document.getElementById('title').value,
        description: document.getElementById('description').value,
        duration: parseInt(document.getElementById('duration').value),
        totalMarks: parseInt(document.getElementById('totalMarks').value),
        passingMarks: parseInt(document.getElementById('passingMarks').value),
        maxAttempts: parseInt(document.getElementById('maxAttempts').value),
        isActive: document.getElementById('isActive').checked,
        startDate: document.getElementById('startDate').value ? new Date(document.getElementById('startDate').value).toISOString() : null,
        endDate: document.getElementById('endDate').value ? new Date(document.getElementById('endDate').value).toISOString() : null
    };

    try {
        const url = examId ? `/api/admin/exams/${examId}` : '/api/admin/exams';
        const method = examId ? 'PUT' : 'POST';
        
        const response = await fetch(url, {
            method: method,
            headers: {
                'Content-Type': 'application/json'
            },
            credentials: 'include',
            body: JSON.stringify(examData)
        });

        if (!response.ok) {
            const errorData = await response.json().catch(() => ({ message: 'Failed to save exam' }));
            showError(errorData.message || `Error ${response.status}: Failed to save exam`);
            return;
        }

        const data = await response.json();
        
        if (!data.success) {
            showError(data.message || 'Failed to save exam');
            return;
        }
        
        closeModal();
        loadExams();
        showSuccess(examId ? 'Exam updated successfully!' : 'Exam created successfully!');
    } catch (error) {
        console.error('Error saving exam:', error);
        showError('An error occurred while saving the exam');
    }
}

function editExam(id) {
    const exam = exams.find(e => e.id === id);
    if (exam) {
        openModal(exam);
    }
}

function manageQuestions(examId) {
    window.location.href = `/admin/questions.html?examId=${examId}`;
}

async function deleteExam(id) {
    if (!confirm('Are you sure you want to delete this exam? This will also delete all questions and results associated with it.')) {
        return;
    }

    try {
        const response = await fetch(`/api/admin/exams/${id}`, {
            method: 'DELETE',
            credentials: 'include'
        });

        if (!response.ok) {
            const errorData = await response.json().catch(() => ({ message: 'Failed to delete exam' }));
            showError(errorData.message || `Error ${response.status}: Failed to delete exam`);
            return;
        }

        const data = await response.json();
        
        if (!data.success) {
            showError(data.message || 'Failed to delete exam');
            return;
        }
        
        loadExams();
        showSuccess('Exam deleted successfully!');
    } catch (error) {
        console.error('Error deleting exam:', error);
        showError('An error occurred while deleting the exam: ' + error.message);
    }
}

function showSuccess(message) {
    alert(message); // You can replace this with a better notification system
}

function showError(message) {
    alert(message); // You can replace this with a better notification system
}
