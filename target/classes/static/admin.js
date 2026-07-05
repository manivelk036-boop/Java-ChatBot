/**
 * AI Assistant Chatbot — Admin Panel JavaScript
 * Handles admin login, FAQ CRUD, chat history, stats, and bot training.
 */

const API_BASE = '';
let allFaqs = [];
let currentCategory = 'all';

// ============================================
// Initialize
// ============================================
document.addEventListener('DOMContentLoaded', () => {
    loadTheme();
    checkAuth();
});

// ============================================
// Theme
// ============================================
function loadTheme() {
    const savedTheme = localStorage.getItem('chatbot-theme') || 'dark';
    document.documentElement.setAttribute('data-theme', savedTheme);
}

// ============================================
// Authentication
// ============================================
function checkAuth() {
    const isLoggedIn = sessionStorage.getItem('admin-logged-in');
    if (isLoggedIn) {
        showDashboard();
    }
}

async function handleLogin(event) {
    event.preventDefault();
    const email = document.getElementById('loginEmail').value;
    const password = document.getElementById('loginPassword').value;
    const errorEl = document.getElementById('loginError');

    try {
        const response = await fetch(`${API_BASE}/api/auth/login`, {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({ email, password })
        });

        const data = await response.json();

        if (response.ok) {
            if (data.role === 'ADMIN') {
                sessionStorage.setItem('admin-logged-in', 'true');
                sessionStorage.setItem('admin-name', data.name);
                showDashboard();
            } else {
                errorEl.textContent = 'Access denied. Admin role required.';
                errorEl.style.display = 'block';
            }
        } else {
            errorEl.textContent = data.error || 'Login failed';
            errorEl.style.display = 'block';
        }
    } catch (e) {
        errorEl.textContent = 'Cannot connect to server. Is Spring Boot running?';
        errorEl.style.display = 'block';
    }
}

function handleLogout() {
    sessionStorage.removeItem('admin-logged-in');
    sessionStorage.removeItem('admin-name');
    document.getElementById('loginScreen').style.display = '';
    document.getElementById('adminDashboard').style.display = 'none';
}

function showDashboard() {
    document.getElementById('loginScreen').style.display = 'none';
    document.getElementById('adminDashboard').style.display = 'block';
    loadStats();
    loadFaqs();
}

// ============================================
// Dashboard Stats
// ============================================
async function loadStats() {
    try {
        const response = await fetch(`${API_BASE}/api/admin/stats`);
        const stats = await response.json();

        document.getElementById('statFaqs').textContent = stats.totalFaqs || 0;
        document.getElementById('statCategories').textContent = stats.totalCategories || 0;
        document.getElementById('statChats').textContent = stats.totalChats || 0;
        document.getElementById('statUsers').textContent = stats.totalUsers || 0;
    } catch (e) {
        console.error('Failed to load stats:', e);
    }
}

// ============================================
// Section Navigation
// ============================================
function showSection(section) {
    document.getElementById('faqSection').style.display = section === 'faqs' ? 'block' : 'none';
    document.getElementById('historySection').style.display = section === 'history' ? 'block' : 'none';

    // Update nav buttons
    document.querySelectorAll('.admin-nav .admin-nav-btn').forEach(btn => btn.classList.remove('active'));
    event.target.classList.add('active');

    if (section === 'history') {
        loadHistory();
    }
}

// ============================================
// FAQ Management
// ============================================
async function loadFaqs() {
    try {
        const response = await fetch(`${API_BASE}/api/faq`);
        allFaqs = await response.json();
        renderFaqs(allFaqs);
    } catch (e) {
        console.error('Failed to load FAQs:', e);
    }
}

function renderFaqs(faqs) {
    const tbody = document.getElementById('faqTableBody');

    if (faqs.length === 0) {
        tbody.innerHTML = `
            <tr><td colspan="5">
                <div class="empty-state">
                    <div class="empty-icon">📭</div>
                    <p>No FAQs found</p>
                </div>
            </td></tr>`;
        return;
    }

    tbody.innerHTML = faqs.map(faq => `
        <tr>
            <td>${faq.id}</td>
            <td title="${escapeHtml(faq.question)}">${escapeHtml(faq.question)}</td>
            <td title="${escapeHtml(faq.answer)}">${escapeHtml(faq.answer).substring(0, 80)}...</td>
            <td><span class="category-badge ${faq.category.toLowerCase()}">${faq.category}</span></td>
            <td>
                <div class="actions">
                    <button class="btn btn-secondary" onclick="editFaq(${faq.id})">✏️</button>
                    <button class="btn btn-danger" onclick="deleteFaq(${faq.id})">🗑️</button>
                </div>
            </td>
        </tr>
    `).join('');
}

function filterCategory(category, btn) {
    currentCategory = category;

    // Update active button
    document.querySelectorAll('#faqSection .admin-nav-btn').forEach(b => b.classList.remove('active'));
    if (btn) btn.classList.add('active');

    if (category === 'all') {
        renderFaqs(allFaqs);
    } else {
        renderFaqs(allFaqs.filter(f => f.category === category));
    }
}

// ============================================
// Add/Edit FAQ Modal
// ============================================
function openAddModal() {
    document.getElementById('modalTitle').textContent = 'Add New FAQ';
    document.getElementById('faqId').value = '';
    document.getElementById('faqQuestion').value = '';
    document.getElementById('faqAnswer').value = '';
    document.getElementById('faqCategory').value = 'Programming';
    document.getElementById('faqModal').classList.add('visible');
}

function editFaq(id) {
    const faq = allFaqs.find(f => f.id === id);
    if (!faq) return;

    document.getElementById('modalTitle').textContent = 'Edit FAQ';
    document.getElementById('faqId').value = faq.id;
    document.getElementById('faqQuestion').value = faq.question;
    document.getElementById('faqAnswer').value = faq.answer;
    document.getElementById('faqCategory').value = faq.category;
    document.getElementById('faqModal').classList.add('visible');
}

function closeModal() {
    document.getElementById('faqModal').classList.remove('visible');
}

async function handleFaqSubmit(event) {
    event.preventDefault();

    const id = document.getElementById('faqId').value;
    const faqData = {
        question: document.getElementById('faqQuestion').value,
        answer: document.getElementById('faqAnswer').value,
        category: document.getElementById('faqCategory').value
    };

    try {
        const url = id ? `${API_BASE}/api/faq/${id}` : `${API_BASE}/api/faq`;
        const method = id ? 'PUT' : 'POST';

        const response = await fetch(url, {
            method: method,
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify(faqData)
        });

        if (response.ok) {
            closeModal();
            showToast(id ? 'FAQ updated successfully! ✏️' : 'FAQ added successfully! ✅', 'success');
            loadFaqs();
            loadStats();
        } else {
            showToast('Failed to save FAQ', 'error');
        }
    } catch (e) {
        showToast('Server error. Check connection.', 'error');
    }
}

async function deleteFaq(id) {
    if (!confirm('Are you sure you want to delete this FAQ?')) return;

    try {
        const response = await fetch(`${API_BASE}/api/faq/${id}`, { method: 'DELETE' });
        if (response.ok) {
            showToast('FAQ deleted successfully! 🗑️', 'success');
            loadFaqs();
            loadStats();
        }
    } catch (e) {
        showToast('Failed to delete FAQ', 'error');
    }
}

// ============================================
// Train Bot
// ============================================
async function retrainBot() {
    showToast('Training bot... 🧠', 'info');

    try {
        const response = await fetch(`${API_BASE}/api/faq/retrain`, { method: 'POST' });
        const data = await response.json();
        showToast(data.message || 'Bot trained successfully! 🎉', 'success');
        loadFaqs();
    } catch (e) {
        showToast('Training failed', 'error');
    }
}

// ============================================
// Chat History
// ============================================
async function loadHistory() {
    try {
        const response = await fetch(`${API_BASE}/api/admin/history`);
        const history = await response.json();

        const tbody = document.getElementById('historyTableBody');

        if (history.length === 0) {
            tbody.innerHTML = `
                <tr><td colspan="6">
                    <div class="empty-state">
                        <div class="empty-icon">💬</div>
                        <p>No chat history yet</p>
                    </div>
                </td></tr>`;
            return;
        }

        tbody.innerHTML = history.map(item => `
            <tr>
                <td>${escapeHtml(item.username)}</td>
                <td title="${escapeHtml(item.message)}">${escapeHtml(item.message)}</td>
                <td title="${escapeHtml(item.response)}">${escapeHtml(item.response).substring(0, 60)}...</td>
                <td><span class="category-badge ${(item.intent || '').toLowerCase()}">${item.intent || 'N/A'}</span></td>
                <td><span class="sentiment-badge ${item.sentiment || ''}">${item.sentiment || 'N/A'}</span></td>
                <td>${formatDate(item.createdAt)}</td>
            </tr>
        `).join('');
    } catch (e) {
        console.error('Failed to load history:', e);
    }
}

async function clearAllHistory() {
    if (!confirm('Are you sure you want to clear ALL chat history? This cannot be undone.')) return;

    try {
        await fetch(`${API_BASE}/api/admin/history`, { method: 'DELETE' });
        showToast('Chat history cleared 🗑️', 'success');
        loadHistory();
        loadStats();
    } catch (e) {
        showToast('Failed to clear history', 'error');
    }
}

async function exportAllHistory() {
    try {
        const response = await fetch(`${API_BASE}/api/admin/export`);
        const history = await response.json();

        let content = `<html><head><title>Chat History Export</title>
            <style>
                body { font-family: Arial, sans-serif; padding: 40px; max-width: 800px; margin: 0 auto; }
                h1 { color: #6366f1; }
                table { width: 100%; border-collapse: collapse; margin-top: 20px; }
                th { background: #6366f1; color: white; padding: 10px; text-align: left; }
                td { padding: 10px; border-bottom: 1px solid #eee; }
                tr:nth-child(even) { background: #f8fafc; }
            </style></head><body>
            <h1>🤖 Chat History Export</h1>
            <p>Exported on: ${new Date().toLocaleString()}</p>
            <table><thead><tr><th>User</th><th>Message</th><th>Response</th><th>Intent</th><th>Date</th></tr></thead><tbody>`;

        history.forEach(item => {
            content += `<tr>
                <td>${escapeHtml(item.username)}</td>
                <td>${escapeHtml(item.message)}</td>
                <td>${escapeHtml(item.response)}</td>
                <td>${item.intent || 'N/A'}</td>
                <td>${formatDate(item.createdAt)}</td>
            </tr>`;
        });

        content += '</tbody></table></body></html>';

        const printWindow = window.open('', '_blank');
        printWindow.document.write(content);
        printWindow.document.close();
        printWindow.print();

        showToast('History exported! Use Print > Save as PDF 📥', 'success');
    } catch (e) {
        showToast('Export failed', 'error');
    }
}

// ============================================
// Utilities
// ============================================
function formatDate(dateStr) {
    if (!dateStr) return 'N/A';
    const date = new Date(dateStr);
    return date.toLocaleDateString() + ' ' + date.toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' });
}

function escapeHtml(text) {
    if (!text) return '';
    const div = document.createElement('div');
    div.textContent = text;
    return div.innerHTML;
}

function showToast(message, type = 'info') {
    const container = document.getElementById('toastContainer');
    const toast = document.createElement('div');
    toast.className = `toast ${type}`;
    toast.textContent = message;
    container.appendChild(toast);

    setTimeout(() => {
        toast.style.opacity = '0';
        toast.style.transform = 'translateX(100%)';
        toast.style.transition = 'all 0.3s ease';
        setTimeout(() => toast.remove(), 300);
    }, 3000);
}
