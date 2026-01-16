let questions = [];
let examId = null;
let currentUser = null;

document.addEventListener('DOMContentLoaded', async () => {
    currentUser = await checkAuth();
    if (!currentUser || currentUser.role !== 'ADMIN') {
        window.location.href = '/dashboard.html';
        return;
    }

    // Get examId from URL
    const urlParams = new URLSearchParams(window.location.search);
    examId = urlParams.get('examId');

    if (!examId) {
        alert('No exam ID provided');
        window.location.href = '/admin/exams.html';
        return;
    }

    await loadExamDetails();
    await loadQuestions();
    setupEventListeners();
});

function setupEventListeners() {
    document.getElementById('addQuestionBtn').addEventListener('click', () => {
        openModal();
    });

    document.querySelector('.close').addEventListener('click', closeModal);
    
    document.getElementById('questionForm').addEventListener('submit', handleQuestionSubmit);

    window.onclick = function(event) {
        const modal = document.getElementById('questionModal');
        if (event.target === modal) {
            closeModal();
        }
    }
}

async function loadExamDetails() {
    try {
        const response = await fetch(`/api/exams/${examId}`, {
            credentials: 'include'
        });
        const data = await response.json();
        
        if (data.success) {
            document.getElementById('examTitle').textContent = `Manage Questions - ${data.data.title}`;
        }
    } catch (error) {
        console.error('Error loading exam details:', error);
    }
}

async function loadQuestions() {
    try {
        const response = await fetch(`/api/admin/questions/exam/${examId}`, {
            credentials: 'include'
        });
        
        if (!response.ok) {
            const errorData = await response.json().catch(() => ({ message: 'Failed to load questions' }));
            showError(errorData.message || `Error ${response.status}: Failed to load questions`);
            return;
        }
        
        const data = await response.json();
        
        if (data.success) {
            questions = data.data || [];
            displayQuestions(questions);
        } else {
            showError(data.message || 'Failed to load questions');
        }
    } catch (error) {
        console.error('Error loading questions:', error);
        showError('Failed to load questions: ' + error.message);
    }
}

function displayQuestions(questionsList) {
    const tbody = document.getElementById('questionsTableBody');
    
    if (questionsList.length === 0) {
        tbody.innerHTML = '<tr><td colspan="6" style="text-align: center;">No questions found. Add your first question!</td></tr>';
        return;
    }

    tbody.innerHTML = questionsList.map(question => {
        const questionPreview = question.questionText.length > 50 
            ? question.questionText.substring(0, 50) + '...' 
            : question.questionText;
        
        return `
            <tr>
                <td>${question.id}</td>
                <td>${questionPreview}</td>
                <td>${question.category || 'N/A'}</td>
                <td>${question.marks}</td>
                <td>${question.correctAnswer}</td>
                <td>
                    <div class="action-buttons">
                        <button class="btn-primary btn-small" onclick="editQuestion(${question.id})">Edit</button>
                        <button class="btn-danger btn-small" onclick="deleteQuestion(${question.id})">Delete</button>
                    </div>
                </td>
            </tr>
        `;
    }).join('');
}

function openModal(question = null) {
    const modal = document.getElementById('questionModal');
    const form = document.getElementById('questionForm');
    const title = document.getElementById('modalTitle');
    
    document.getElementById('examId').value = examId;
    
    if (question) {
        title.textContent = 'Edit Question';
        document.getElementById('questionId').value = question.id;
        document.getElementById('questionText').value = question.questionText || '';
        document.getElementById('optionA').value = question.optionA || '';
        document.getElementById('optionB').value = question.optionB || '';
        document.getElementById('optionC').value = question.optionC || '';
        document.getElementById('optionD').value = question.optionD || '';
        document.getElementById('correctAnswer').value = question.correctAnswer || '';
        document.getElementById('marks').value = question.marks || 1;
        document.getElementById('category').value = question.category || '';
        document.getElementById('tags').value = question.tags || '';
    } else {
        title.textContent = 'Add Question';
        form.reset();
        document.getElementById('questionId').value = '';
        document.getElementById('examId').value = examId;
        document.getElementById('marks').value = 1;
    }
    
    modal.style.display = 'block';
}

function closeModal() {
    document.getElementById('questionModal').style.display = 'none';
    document.getElementById('questionForm').reset();
}

async function handleQuestionSubmit(e) {
    e.preventDefault();
    
    const questionId = document.getElementById('questionId').value;
    const questionData = {
        examId: parseInt(document.getElementById('examId').value),
        questionText: document.getElementById('questionText').value,
        optionA: document.getElementById('optionA').value,
        optionB: document.getElementById('optionB').value,
        optionC: document.getElementById('optionC').value,
        optionD: document.getElementById('optionD').value,
        correctAnswer: document.getElementById('correctAnswer').value,
        marks: parseInt(document.getElementById('marks').value),
        category: document.getElementById('category').value || null,
        tags: document.getElementById('tags').value || null
    };

    try {
        const url = questionId ? `/api/admin/questions/${questionId}` : '/api/admin/questions';
        const method = questionId ? 'PUT' : 'POST';
        
        const response = await fetch(url, {
            method: method,
            headers: {
                'Content-Type': 'application/json'
            },
            credentials: 'include',
            body: JSON.stringify(questionData)
        });

        const data = await response.json();
        
        if (!response.ok || !data.success) {
            showError(data.message || `Error ${response.status}: Failed to save question`);
            return;
        }
        
        closeModal();
        loadQuestions();
        showSuccess(questionId ? 'Question updated successfully!' : 'Question added successfully!');
    } catch (error) {
        console.error('Error saving question:', error);
        showError('An error occurred while saving the question: ' + error.message);
    }
}

function editQuestion(id) {
    const question = questions.find(q => q.id === id);
    if (question) {
        openModal(question);
    }
}

async function deleteQuestion(id) {
    if (!confirm('Are you sure you want to delete this question?')) {
        return;
    }

    try {
        const response = await fetch(`/api/admin/questions/${id}`, {
            method: 'DELETE',
            credentials: 'include'
        });

        const data = await response.json();
        
        if (data.success) {
            loadQuestions();
            showSuccess('Question deleted successfully!');
        } else {
            showError(data.message || 'Failed to delete question');
        }
    } catch (error) {
        console.error('Error deleting question:', error);
        showError('An error occurred while deleting the question');
    }
}

function showSuccess(message) {
    alert(message);
}

function showError(message) {
    alert(message);
}
