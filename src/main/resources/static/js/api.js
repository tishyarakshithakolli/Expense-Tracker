const API_BASE_URL = '/api';

const api = {
    async request(endpoint, method = 'GET', body = null) {
        const headers = {
            'Content-Type': 'application/json',
            'Accept': 'application/json'
        };

        const config = {
            method,
            headers,
            credentials: 'include' // Ensure cookies (JSESSIONID) are sent with requests
        };

        if (body) {
            config.body = JSON.stringify(body);
        }

        try {
            const response = await fetch(`${API_BASE_URL}${endpoint}`, config);

            // Handle unauthorized globally
            if (response.status === 401 || response.status === 403) {
                if (!window.location.pathname.includes('index.html')) {
                    window.location.href = '/index.html';
                }
                throw new Error('Unauthorized');
            }

            if (!response.ok) {
                const errorData = await response.json().catch(() => ({}));
                throw new Error(errorData.message || 'API Error');
            }

            // Return empty object for 204 No Content or simple OKs without body
            const contentType = response.headers.get("content-type");
            if (contentType && contentType.indexOf("application/json") !== -1) {
                return await response.json();
            } else {
                return {};
            }
        } catch (error) {
            console.error('API Request Failed:', error);
            throw error;
        }
    },

    get(endpoint) {
        return this.request(endpoint, 'GET');
    },

    post(endpoint, body) {
        return this.request(endpoint, 'POST', body);
    },

    delete(endpoint) {
        return this.request(endpoint, 'DELETE');
    }
};
