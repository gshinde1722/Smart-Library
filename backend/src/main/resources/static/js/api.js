// Centralized API Client and Authentication Helpers

const API_BASE = '/api';

const api = {
    getToken() {
        return localStorage.getItem('smart_lib_token');
    },

    setSession(authData) {
        localStorage.setItem('smart_lib_token', authData.token);
        localStorage.setItem('smart_lib_user', JSON.stringify(authData));
    },

    getUser() {
        const u = localStorage.getItem('smart_lib_user');
        return u ? JSON.parse(u) : null;
    },

    clearSession() {
        localStorage.removeItem('smart_lib_token');
        localStorage.removeItem('smart_lib_user');
    },

    isLoggedIn() {
        return !!this.getToken();
    },

    logout() {
        this.clearSession();
        window.location.href = '/index.html';
    },

    checkAuth(allowedRoles = []) {
        if (!this.isLoggedIn()) {
            window.location.href = '/index.html?msg=Please+login+first';
            return false;
        }
        const user = this.getUser();
        if (allowedRoles.length > 0 && !allowedRoles.includes(user.role)) {
            alert('Access Denied: You do not have permission to view this page.');
            this.redirectByRole(user.role);
            return false;
        }
        return true;
    },

    redirectByRole(role) {
        switch (role) {
            case 'ROLE_STUDENT':
                window.location.href = '/pages/student-dashboard.html';
                break;
            case 'ROLE_LIBRARIAN':
                window.location.href = '/pages/librarian-dashboard.html';
                break;
            case 'ROLE_COLLEGE_ADMIN':
                window.location.href = '/pages/college-admin-dashboard.html';
                break;
            case 'ROLE_SUPER_ADMIN':
                window.location.href = '/pages/super-admin-dashboard.html';
                break;
            default:
                window.location.href = '/index.html';
        }
    },

    async request(endpoint, options = {}) {
        const url = `${API_BASE}${endpoint}`;
        const headers = {
            'Content-Type': 'application/json',
            ...(options.headers || {})
        };

        const token = this.getToken();
        if (token) {
            headers['Authorization'] = `Bearer ${token}`;
        }

        try {
            const response = await fetch(url, { ...options, headers });
            const result = await response.json().catch(() => ({}));

            if (!response.ok) {
                if (response.status === 401) {
                    this.clearSession();
                    if (!window.location.pathname.endsWith('index.html') && !window.location.pathname.endsWith('/')) {
                        window.location.href = '/index.html?msg=Session+expired';
                    }
                }
                const errorMessage = result.message || `Request failed with status ${response.status}`;
                throw new Error(errorMessage);
            }

            return result;
        } catch (error) {
            console.error(`API Error [${endpoint}]:`, error);
            throw error;
        }
    },

    get(endpoint) {
        return this.request(endpoint, { method: 'GET' });
    },

    post(endpoint, data) {
        return this.request(endpoint, {
            method: 'POST',
            body: JSON.stringify(data)
        });
    },

    put(endpoint, data) {
        return this.request(endpoint, {
            method: 'PUT',
            body: JSON.stringify(data)
        });
    },

    patch(endpoint, data = {}) {
        return this.request(endpoint, {
            method: 'PATCH',
            body: JSON.stringify(data)
        });
    },

    delete(endpoint) {
        return this.request(endpoint, { method: 'DELETE' });
    },

    showToast(message, type = 'success') {
        return showToast(message, type);
    }
};

// Global Toast notification utility
function showToast(message, type = 'success') {
    let container = document.getElementById('toast-container');
    if (!container) {
        container = document.createElement('div');
        container.id = 'toast-container';
        container.className = 'toast-container';
        document.body.appendChild(container);
    }

    const toastId = 'toast-' + Date.now();
    const bgClass = type === 'success' ? 'bg-success text-white' : 
                    type === 'danger' ? 'bg-danger text-white' :
                    type === 'warning' ? 'bg-warning text-dark' : 'bg-primary text-white';

    const toastHtml = `
        <div id="${toastId}" class="toast align-items-center ${bgClass} border-0 shadow-lg mb-2" role="alert" aria-live="assertive" aria-atomic="true">
            <div class="d-flex">
                <div class="toast-body d-flex align-items-center gap-2">
                    <i class="fa-solid ${type === 'success' ? 'fa-circle-check' : type === 'danger' ? 'fa-triangle-exclamation' : 'fa-info-circle'}"></i>
                    <span>${message}</span>
                </div>
                <button type="button" class="btn-close btn-close-white me-2 m-auto" data-bs-dismiss="toast" aria-label="Close"></button>
            </div>
        </div>
    `;

    container.insertAdjacentHTML('beforeend', toastHtml);
    const toastEl = document.getElementById(toastId);
    const bsToast = new bootstrap.Toast(toastEl, { delay: 4000 });
    bsToast.show();
    toastEl.addEventListener('hidden.bs.toast', () => toastEl.remove());
}
