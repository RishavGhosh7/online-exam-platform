let timeRemaining = 0;
let timerInterval = null;
let startTime = null;

function initTimer(durationInSeconds) {
    timeRemaining = durationInSeconds;
    startTime = Date.now();
    updateTimerDisplay();
    
    if (timerInterval) {
        clearInterval(timerInterval);
    }
    
    timerInterval = setInterval(() => {
        timeRemaining--;
        updateTimerDisplay();
        
        if (timeRemaining <= 0) {
            clearInterval(timerInterval);
            autoSubmitExam();
        } else if (timeRemaining <= 300) { // 5 minutes
            showWarning();
        }
    }, 1000);
}

function updateTimerDisplay() {
    const timerElement = document.getElementById('timer');
    if (!timerElement) return;
    
    const minutes = Math.floor(timeRemaining / 60);
    const seconds = timeRemaining % 60;
    
    timerElement.textContent = `Time: ${minutes.toString().padStart(2, '0')}:${seconds.toString().padStart(2, '0')}`;
    
    if (timeRemaining <= 300) {
        timerElement.style.color = '#dc3545';
        timerElement.style.fontWeight = 'bold';
    }
}

function showWarning() {
    if (timeRemaining === 300) {
        alert('Warning: 5 minutes remaining!');
    }
}

function autoSubmitExam() {
    alert('Time is up! Your exam will be submitted automatically.');
    const submitBtn = document.getElementById('submitBtn');
    if (submitBtn) {
        submitBtn.click();
    }
}

function getTimeTaken() {
    if (startTime) {
        return Math.floor((Date.now() - startTime) / 1000);
    }
    return 0;
}

// Make functions available globally
window.initTimer = initTimer;
window.getTimeTaken = getTimeTaken;
