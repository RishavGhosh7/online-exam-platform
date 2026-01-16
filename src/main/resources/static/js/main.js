// Check authentication and redirect if not logged in
async function checkAuth() {
    try {
        const response = await fetch('/api/user/profile', {
            credentials: 'include'
        });
        if (!response.ok) {
            window.location.href = '/login.html';
            return null;
        }
        const data = await response.json();
        return data.data;
    } catch (error) {
        window.location.href = '/login.html';
        return null;
    }
}

// Logout functionality
const logoutBtn = document.getElementById('logoutBtn');
if (logoutBtn) {
    logoutBtn.addEventListener('click', async (e) => {
        e.preventDefault();
        try {
            await fetch('/api/auth/logout', { method: 'POST' });
            window.location.href = '/login.html';
        } catch (error) {
            console.error('Logout error:', error);
            window.location.href = '/login.html';
        }
    });
}

// Display user info
async function displayUserInfo() {
    const user = await checkAuth();
    if (user) {
        const userInfoSpan = document.getElementById('userInfo');
        if (userInfoSpan) {
            userInfoSpan.textContent = `Welcome, ${user.username}`;
        }
        return user;
    }
    return null;
}

// Initialize on page load
document.addEventListener('DOMContentLoaded', async () => {
    // Only check auth on protected pages
    if (!window.location.pathname.includes('login.html') && 
        !window.location.pathname.includes('register.html') &&
        !window.location.pathname.includes('forgot-password.html') &&
        !window.location.pathname.includes('reset-password.html')) {
        await displayUserInfo();
    }
});
