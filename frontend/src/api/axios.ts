import axios from 'axios';

// 1. Створюємо базовий клієнт
const api = axios.create({
    baseURL: 'http://localhost:8080/api',
});

// 2. Налаштовуємо перехоплювач для запитів (автоматично додаємо Bearer token)
api.interceptors.request.use(
    (config) => {
        const token = localStorage.getItem('jwt_token');
        if (token) {
            config.headers.Authorization = `Bearer ${token}`;
        }
        return config;
    },
    (error) => Promise.reject(error)
);

// 3. Налаштовуємо перехоплювач для відповідей (автоматичне розлогінювання при 401/403)
api.interceptors.response.use(
    (response) => response,
    (error) => {
        if (error.response && (error.response.status === 401 || error.response.status === 403)) {
            console.warn('Токен застарів або доступ заборонено. Перенаправлення на вхід...');
            localStorage.removeItem('jwt_token');
            if (window.location.pathname !== '/') {
                window.location.href = '/';
            }
        }
        return Promise.reject(error);
    }
);

export default api;