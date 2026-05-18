import axios from 'axios';

// 1. Створюємо базовий клієнт, щоб не писати http://localhost:8080 щоразу
const api = axios.create({
    baseURL: 'http://localhost:8080/api', // Переконайся, що це базовий шлях твого Spring
});

// 2. Налаштовуємо перехоплювач (Interceptor)
api.interceptors.request.use(
    (config) => {
        // Перед кожним запитом ліземо в пам'ять браузера за токеном
        const token = localStorage.getItem('jwt_token');

        // Якщо токен є, чіпляємо його в заголовок Authorization за стандартом Bearer
        if (token) {
            config.headers.Authorization = `Bearer ${token}`;
        }

        return config; // Відправляємо запит далі на сервер
    },
    (error) => {
        return Promise.reject(error);
    }
);

export default api;