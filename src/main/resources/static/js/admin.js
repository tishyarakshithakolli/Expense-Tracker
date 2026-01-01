// Check auth
const currentUser = localStorage.getItem('user');
if (!currentUser) {
    window.location.href = 'index.html';
}

const userObj = JSON.parse(currentUser);
// Verify admin role
const roles = userObj.roles || [];
if (!roles.includes('ROLE_ADMIN')) {
    alert('Access Denied. Admins only.');
    window.location.href = 'dashboard.html';
}

function logout() {
    localStorage.removeItem('user');
    window.location.href = 'index.html';
}

document.addEventListener('DOMContentLoaded', () => {
    loadStats();
    loadUsers();
});

async function loadStats() {
    try {
        const data = await api.get('/admin/stats');
        document.getElementById('total-users').textContent = data.totalUsers;
        document.getElementById('locked-users').textContent = data.lockedUsers;
    } catch (error) {
        console.error('Error loading stats:', error);
    }
}

async function loadUsers() {
    try {
        const users = await api.get('/admin/users');
        renderUsers(users);
    } catch (error) {
        console.error('Error loading users:', error);
    }
}

function renderUsers(users) {
    const tbody = document.getElementById('users-table-body');
    tbody.innerHTML = '';

    users.forEach(user => {
        const tr = document.createElement('tr');

        // Status determination
        const isLocked = !user.enabled || (user.lockTime && new Date(user.lockTime) > new Date());
        const statusBadge = isLocked
            ? '<span style="background:#fee2e2; color:#ef4444; padding:4px 8px; border-radius:12px; font-size:0.8rem;">Locked/Disabled</span>'
            : '<span style="background:#dcfce7; color:#22c55e; padding:4px 8px; border-radius:12px; font-size:0.8rem;">Active</span>';

        const actionBtnLabel = isLocked ? 'Activate' : 'Deactivate';
        const actionBtnClass = isLocked ? 'btn-primary' : 'btn-danger';

        tr.innerHTML = `
            <td>#${user.id}</td>
            <td>${user.username}</td>
            <td>${user.email}</td>
            <td>${user.failedLoginAttempts || 0}</td>
            <td>${statusBadge}</td>
            <td>
                ${user.username === 'admin' ? '<span class="text-muted">No Action</span>' :
                `<button class="btn ${actionBtnClass}" style="padding: 5px 10px; font-size: 0.8rem;" 
                    onclick="toggleUserStatus(${user.id})">${actionBtnLabel}</button>`}
            </td>
        `;
        tbody.appendChild(tr);
    });
}

async function toggleUserStatus(userId) {
    if (!confirm('Are you sure you want to change this user\'s status?')) return;

    try {
        await api.request(`/admin/users/${userId}/status`, 'PUT');
        loadUsers();
        loadStats();
    } catch (error) {
        console.error('Error updating status:', error);
        alert('Error updating status');
    }
}
