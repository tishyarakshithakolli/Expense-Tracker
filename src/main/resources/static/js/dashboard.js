const user = JSON.parse(localStorage.getItem('user'));

if (!user) {
    window.location.href = 'index.html';
}

// Check for admin role
if (user.roles && user.roles.includes('ROLE_ADMIN')) {
    const adminLink = document.getElementById('admin-link');
    if (adminLink) {
        adminLink.style.display = 'inline-block';
    }
}

document.getElementById('user-display').textContent = user.username;

async function logout() {
    await api.post('/auth/logout');
    localStorage.removeItem('user');
    window.location.href = 'index.html';
}

async function loadCategories() {
    try {
        const categories = await api.get('/categories');
        const filterSelect = document.getElementById('filter-category');
        const modalSelect = document.getElementById('ex-category');

        categories.forEach(cat => {
            // Filter Dropdown
            const opt1 = document.createElement('option');
            opt1.value = cat.id;
            opt1.textContent = cat.name;
            filterSelect.appendChild(opt1);

            // Modal Dropdown
            const opt2 = document.createElement('option');
            opt2.value = cat.id;
            opt2.textContent = cat.name;
            modalSelect.appendChild(opt2);
        });
    } catch (err) {
        console.error('Failed to load categories', err);
    }
}

async function loadExpenses() {
    const categoryId = document.getElementById('filter-category').value;
    const yearVal = document.getElementById('filter-year').value;
    const monthVal = document.getElementById('filter-month').value;

    // Default endpoint
    let endpoint = '/expenses?';

    // Add Category Filter
    if (categoryId) endpoint += `categoryId=${categoryId}&`;

    // Add Date Filter
    if (yearVal) {
        let startDate, endDate;

        if (monthVal !== "") {
            // Specific Month (monthVal is 0-11)
            const monthIndex = parseInt(monthVal);
            const year = parseInt(yearVal);

            // Construct dates properly
            // Start Date: YYYY-MM-01
            const formatMonth = String(monthIndex + 1).padStart(2, '0');
            startDate = `${year}-${formatMonth}-01`;

            // End Date: Last day of month
            const lastDayDate = new Date(year, monthIndex + 1, 0);
            const formatDay = String(lastDayDate.getDate()).padStart(2, '0');
            endDate = `${year}-${formatMonth}-${formatDay}`;

        } else {
            // Full Year
            startDate = `${yearVal}-01-01`;
            endDate = `${yearVal}-12-31`;
        }

        endpoint += `startDate=${startDate}&endDate=${endDate}&`;
    }

    try {
        const expenses = await api.get(endpoint);
        const tbody = document.getElementById('expense-table-body');
        tbody.innerHTML = '';

        let total = 0;
        let visibleTotal = 0;

        expenses.forEach(ex => {
            total += ex.amount;
            visibleTotal += ex.amount;

            const tr = document.createElement('tr');
            tr.innerHTML = `
                <td>${ex.date}</td>
                <td>${ex.category.name}</td>
                <td>${ex.description || '-'}</td>
                <td>₹${ex.amount.toFixed(2)}</td>
                <td>
                    <button class="btn-danger" style="padding: 5px 10px; font-size: 0.8em;" onclick="deleteExpense(${ex.id})">Delete</button>
                </td>
            `;
            tbody.appendChild(tr);
        });

        document.getElementById('total-expenses').textContent = `₹${visibleTotal.toFixed(2)}`;
        document.getElementById('month-expenses').textContent = `₹${visibleTotal.toFixed(2)}`;

        // Update label to reflect view
        const monthCardTitle = document.querySelector('#month-expenses').previousElementSibling;
        if (monthCardTitle) {
            monthCardTitle.textContent = monthVal !== "" ? "Selected Month" : "Selected Year";
        }

    } catch (err) {
        console.error(err);
    }
}

async function deleteExpense(id) {
    if (!confirm('Are you sure?')) return;
    try {
        await api.delete(`/expenses/${id}`);
        loadExpenses();
    } catch (err) {
        alert(err.message);
    }
}

// Modal Functions
const modal = document.getElementById('add-modal');
function showAddModal() {
    modal.style.display = 'flex';
    document.getElementById('ex-date').valueAsDate = new Date();
}
function closeAddModal() {
    modal.style.display = 'none';
}

document.getElementById('add-expense-form').addEventListener('submit', async (e) => {
    e.preventDefault();
    const amount = document.getElementById('ex-amount').value;
    const description = document.getElementById('ex-desc').value;
    const date = document.getElementById('ex-date').value;
    const categoryId = document.getElementById('ex-category').value;

    try {
        await api.post('/expenses', {
            amount: parseFloat(amount),
            description,
            date,
            categoryId: parseInt(categoryId)
        });
        closeAddModal();
        loadExpenses();
        e.target.reset();
    } catch (err) {
        alert(err.message);
    }
});

// Initial Load
// Analytics
let categoryChartFn = null;
let trendChartFn = null;

async function loadAnalytics() {
    try {
        const data = await api.get('/analytics/dashboard');

        // Insights
        const insightsList = document.getElementById('insights-list');
        if (insightsList && data.insights) {
            insightsList.innerHTML = data.insights.map(i => {
                let icon = '💡';
                if (i.toLowerCase().includes('alert')) icon = '⚠️';
                if (i.toLowerCase().includes('great') || i.toLowerCase().includes('lower')) icon = '✅';
                return `<li style="margin-bottom: 8px; font-size: 0.9em;">${icon} ${i}</li>`;
            }).join('');
        }

        // Charts
        const catCtx = document.getElementById('categoryChart')?.getContext('2d');
        if (catCtx && data.categoryStats) {
            if (categoryChartFn) categoryChartFn.destroy();
            categoryChartFn = new Chart(catCtx, {
                type: 'doughnut',
                data: {
                    labels: data.categoryStats.map(c => c.categoryName),
                    datasets: [{
                        data: data.categoryStats.map(c => c.amount),
                        backgroundColor: ['#4e73df', '#1cc88a', '#36b9cc', '#f6c23e', '#e74a3b', '#858796']
                    }]
                }
            });
        }

        const trendCtx = document.getElementById('trendChart')?.getContext('2d');
        if (trendCtx && data.monthlyStats) {
            if (trendChartFn) trendChartFn.destroy();
            trendChartFn = new Chart(trendCtx, {
                type: 'bar',
                data: {
                    labels: Object.keys(data.monthlyStats),
                    datasets: [{
                        label: 'Monthly Expense',
                        data: Object.values(data.monthlyStats),
                        backgroundColor: '#4e73df'
                    }]
                }
            });
        }

    } catch (err) {
        console.error('Analytics Error', err);
    }
}

// Initial Load
(async function init() {
    await loadCategories();

    // Populate Years (Current - 5 to Current + 1)
    const yearSelect = document.getElementById('filter-year');
    if (yearSelect) {
        const currentYear = new Date().getFullYear();
        for (let i = currentYear + 1; i >= currentYear - 5; i--) {
            const opt = document.createElement('option');
            opt.value = i;
            opt.textContent = i;
            yearSelect.appendChild(opt);
        }
        yearSelect.value = currentYear;
    }

    // Set default month to current month
    const monthSelect = document.getElementById('filter-month');
    if (monthSelect) {
        monthSelect.value = new Date().getMonth();
    }
    // Modal Functions



    loadExpenses();
    await loadAnalytics();
})();
