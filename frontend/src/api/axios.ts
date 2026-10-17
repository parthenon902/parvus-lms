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

// 3. Налаштовуємо перехоплювач для відповідей з автоматичним Refresh токеном
api.interceptors.response.use(
    (response) => response,
    async (error) => {
        const originalRequest = error.config;

        // Якщо 401 Unauthorized і ми ще не пробували оновити токен для цього запиту
        if (error.response && error.response.status === 401 && originalRequest && !originalRequest._retry) {
            originalRequest._retry = true;
            const refreshToken = localStorage.getItem('refresh_token');

            if (refreshToken) {
                try {
                    // Звертаємося до окремого екземпляра axios щоб уникнути циклічних перехоплень
                    const response = await axios.post('http://localhost:8080/api/auth/refresh', {
                        refreshToken: refreshToken,
                    });

                    const newAccessToken = response.data.token;
                    const newRefreshToken = response.data.refreshToken;

                    localStorage.setItem('jwt_token', newAccessToken);
                    if (newRefreshToken) {
                        localStorage.setItem('refresh_token', newRefreshToken);
                    }

                    // Повторюємо первинний запит з новим токеном
                    originalRequest.headers.Authorization = `Bearer ${newAccessToken}`;
                    return api(originalRequest);
                } catch (refreshError) {
                    console.warn('Сесія застаріла або токен відкликано. Перенаправлення на вхід...', refreshError);
                    localStorage.removeItem('jwt_token');
                    localStorage.removeItem('refresh_token');
                    if (window.location.pathname !== '/') {
                        window.location.href = '/';
                    }
                    return Promise.reject(refreshError);
                }
            }
        }

        // Якщо помилка 403 Forbidden або refresh не допоміг
        if (error.response && (error.response.status === 401 || error.response.status === 403)) {
            console.warn('Доступ заборонено або сесія завершена.');
            localStorage.removeItem('jwt_token');
            localStorage.removeItem('refresh_token');
            if (window.location.pathname !== '/') {
                window.location.href = '/';
            }
        }

        return Promise.reject(error);
    }
);

export default api;