function toggleAuth(mode) {
    if (mode === 'signup') {
        document.getElementById('login-box').style.display = 'none';
        document.getElementById('signup-box').style.display = 'block';
    } else {
        document.getElementById('signup-box').style.display = 'none';
        document.getElementById('login-box').style.display = 'block';
    }
}

document.getElementById('login-form').addEventListener('submit', async (e) => {
    e.preventDefault();
    const username = document.getElementById('login-username').value;
    const password = document.getElementById('login-password').value;
    const errorDiv = document.getElementById('login-error');

    try {
        const response = await api.post('/auth/login', { username, password });
        localStorage.setItem('user', JSON.stringify(response));

        if (response.roles.includes('ROLE_ADMIN')) {
            window.location.href = 'admin.html';
        } else {
            window.location.href = 'dashboard.html';
        }
    } catch (err) {
        errorDiv.textContent = err.message || 'Login failed';
    }
});

document.getElementById('signup-form').addEventListener('submit', async (e) => {
    e.preventDefault();
    const username = document.getElementById('signup-username').value;
    const email = document.getElementById('signup-email').value;
    const password = document.getElementById('signup-password').value;
    const errorDiv = document.getElementById('signup-error');

    try {
        await api.post('/auth/signup', { username, email, password });
        alert('Signup successful! Please login.');
        toggleAuth('login');
    } catch (err) {
        errorDiv.textContent = err.message || 'Signup failed';
    }
});
