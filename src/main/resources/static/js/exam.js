let questions = [];
let currentQuestionIndex = 0;
let answers = {};
let examId = null;
let examData = null;

document.addEventListener('DOMContentLoaded', async () => {
    const user = await checkAuth();
    if (!user) return;

    // Get exam ID from URL
    const urlParams = new URLSearchParams(window.location.search);
    examId = urlParams.get('id');

    if (!examId) {
        alert('No exam ID provided');
        window.location.href = '/dashboard.html';
        return;
    }

    await loadExam();
    await loadQuestions();
    initializeExam();
});

async function loadExam() {
    try {
        const response = await fetch(`/api/exams/${examId}`, {
            credentials: 'include'
        });
        const data = await response.json();
        
        if (data.success) {
            examData = data.data;
            document.getElementById('examTitle').textContent = examData.title;
            document.getElementById('examDescription').textContent = examData.description || '';
            
            // Initialize timer
            if (window.initTimer) {
                window.initTimer(examData.duration * 60); // Convert minutes to seconds
            }
        }
    } catch (error) {
        console.error('Error loading exam:', error);
    }
}

async function loadQuestions() {
    try {
        const response = await fetch(`/api/exams/${examId}/questions`, {
            credentials: 'include'
        });
        const data = await response.json();
        
        if (data.success) {
            questions = data.data;
            createQuestionNumbers();
            displayQuestion(0);
        }
    } catch (error) {
        console.error('Error loading questions:', error);
        alert('Failed to load questions. Please try again.');
    }
}

function createQuestionNumbers() {
    const container = document.getElementById('questionNumbers');
    container.innerHTML = questions.map((q, index) => {
        return `<div class="question-number" data-index="${index}">${index + 1}</div>`;
    }).join('');

    // Add click handlers
    container.querySelectorAll('.question-number').forEach(btn => {
        btn.addEventListener('click', () => {
            const index = parseInt(btn.dataset.index);
            displayQuestion(index);
        });
    });
}

function displayQuestion(index) {
    if (index < 0 || index >= questions.length) return;
    
    currentQuestionIndex = index;
    const question = questions[index];
    
    // Update question numbers
    document.querySelectorAll('.question-number').forEach((btn, i) => {
        btn.classList.remove('active');
        if (i === index) btn.classList.add('active');
        if (answers[question.id]) btn.classList.add('answered');
    });

    // Display question
    const questionArea = document.getElementById('questionArea');
    const options = question.options;
    
    questionArea.innerHTML = `
        <div class="question-area">
            <div class="question-text">${currentQuestionIndex + 1}. ${question.questionText}</div>
            ${question.imageUrl ? `<img src="${question.imageUrl}" alt="Question Image" class="question-image">` : ''}
            <div class="options">
                ${Object.entries(options).map(([key, value]) => `
                    <label class="option ${answers[question.id] === key ? 'selected' : ''}">
                        <input type="radio" name="answer" value="${key}" ${answers[question.id] === key ? 'checked' : ''}>
                        <strong>${key}:</strong> ${value}
                    </label>
                `).join('')}
            </div>
        </div>
    `;

    // Add event listeners for options
    questionArea.querySelectorAll('input[type="radio"]').forEach(radio => {
        radio.addEventListener('change', (e) => {
            answers[question.id] = e.target.value;
            updateQuestionNumbers();
        });
    });

    // Update navigation buttons
    document.getElementById('prevBtn').style.display = index === 0 ? 'none' : 'inline-block';
    document.getElementById('nextBtn').style.display = index === questions.length - 1 ? 'none' : 'inline-block';
    document.getElementById('submitBtn').style.display = index === questions.length - 1 ? 'inline-block' : 'none';
}

function updateQuestionNumbers() {
    document.querySelectorAll('.question-number').forEach((btn, i) => {
        const question = questions[i];
        if (answers[question.id]) {
            btn.classList.add('answered');
        } else {
            btn.classList.remove('answered');
        }
    });
}

document.getElementById('prevBtn').addEventListener('click', () => {
    if (currentQuestionIndex > 0) {
        displayQuestion(currentQuestionIndex - 1);
    }
});

document.getElementById('nextBtn').addEventListener('click', () => {
    if (currentQuestionIndex < questions.length - 1) {
        displayQuestion(currentQuestionIndex + 1);
    }
});

document.getElementById('submitBtn').addEventListener('click', async () => {
    if (!confirm('Are you sure you want to submit the exam? You cannot change your answers after submission.')) {
        return;
    }

    const timeTaken = window.getTimeTaken ? window.getTimeTaken() : 0;
    
    const submissionData = {
        examId: parseInt(examId),
        answers: answers,
        timeTaken: timeTaken
    };

    try {
        const response = await fetch(`/api/exams/${examId}/submit`, {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json'
            },
            credentials: 'include',
            body: JSON.stringify(submissionData)
        });

        const data = await response.json();
        
        if (data.success) {
            window.location.href = `/results.html?id=${data.data.id}`;
        } else {
            alert('Failed to submit exam: ' + data.message);
        }
    } catch (error) {
        console.error('Error submitting exam:', error);
        alert('An error occurred while submitting the exam.');
    }
});
