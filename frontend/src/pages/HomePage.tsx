import { Link, useNavigate } from 'react-router-dom';
import { useEffect, useState } from 'react';

function HomePage() {
    console.log('HomePage rendering...');
    const navigate = useNavigate();
    const [isAdmin, setIsAdmin] = useState(false);

    useEffect(() => {
        const token = localStorage.getItem('jwt_token');
        if (!token) {
            navigate('/');
            return;
        }

        try {
            // Декодуємо JWT вручну (друга частина токена містить дані)
            const base64Url = token.split('.')[1];
            const base64 = base64Url.replace(/-/g, '+').replace(/_/g, '/');
            const jsonPayload = decodeURIComponent(atob(base64).split('').map(function (c) {
                return '%' + ('00' + c.charCodeAt(0).toString(16)).slice(-2);
            }).join(''));

            const payload = JSON.parse(jsonPayload);
            // Перевіряємо роль (зазвичай це поле roles, role або sub залежно від налаштування Spring)
            // У Spring Security з JWT часто ролі лежать у полі "roles" або "role"
            const roles = payload.roles || payload.role || [];
            if (Array.isArray(roles)) {
                setIsAdmin(roles.includes('ROLE_ADMIN') || roles.includes('ADMIN'));
            } else {
                setIsAdmin(roles === 'ROLE_ADMIN' || roles === 'ADMIN');
            }
        } catch (e) {
            console.error("Помилка при парсингу токена", e);
        }
    }, [navigate]);

    const handleLogout = () => {
        localStorage.removeItem('jwt_token');
        navigate('/');
    };

    return (
        <div className="min-h-screen bg-gray-900 text-white flex flex-col">
            {/* Навігація */}
            <nav className="border-b border-gray-800 bg-gray-900/50 backdrop-blur-md sticky top-0 z-50">
                <div className="max-w-7xl mx-auto px-6 py-4 flex justify-between items-center">
                    <div className="text-2xl font-black bg-gradient-to-r from-emerald-400 to-blue-500 bg-clip-text text-transparent">
                        ParvusLMS
                    </div>
                    <div className="flex items-center gap-6">
                        <Link to="/profile" className="text-gray-300 hover:text-white transition-colors font-medium">
                            Особистий кабінет
                        </Link>
                        <button
                            onClick={handleLogout}
                            className="bg-red-500/10 text-red-500 hover:bg-red-500 hover:text-white px-4 py-2 rounded-lg transition-all text-sm font-bold border border-red-500/20"
                        >
                            Вийти
                        </button>
                    </div>
                </div>
            </nav>

            {/* Контент */}
            <main className="flex-grow flex items-center justify-center p-8">
                <div className="max-w-4xl w-full text-center">
                    <h1 className="text-5xl md:text-7xl font-extrabold mb-6 tracking-tight">
                        Ласкаво просимо до <span className="text-emerald-400">ParvusLMS</span>
                    </h1>
                    <p className="text-xl text-gray-400 mb-12 max-w-2xl mx-auto leading-relaxed">
                        Ваша єдина платформа для управління навчальним процесом, курсами та успіхами студентів.
                    </p>

                    <div className="flex flex-col sm:flex-row gap-6 justify-center items-center">
                        <Link
                            to="/profile"
                            className="w-full sm:w-auto px-8 py-4 bg-gray-800 hover:bg-gray-750 text-white rounded-2xl font-bold transition-all border border-gray-700 shadow-xl flex items-center justify-center gap-2"
                        >
                            👤 Перейти до профілю
                        </Link>

                        {isAdmin && (
                            <Link
                                to="/dashboard"
                                className="w-full sm:w-auto px-8 py-4 bg-emerald-600 hover:bg-emerald-500 text-white rounded-2xl font-extrabold transition-all shadow-lg shadow-emerald-900/30 flex items-center justify-center gap-2 transform hover:-translate-y-1"
                            >
                                🛡️ Панель управління
                            </Link>
                        )}
                    </div>

                    {/* Додаткові картки або інфо блоки можна додати сюди */}
                    <div className="grid grid-cols-1 md:grid-cols-3 gap-6 mt-20">
                        <Link to="/enrollments" className="block p-6 bg-gray-800/40 rounded-2xl border border-gray-800 hover:border-emerald-500/50 transition-all">
                            <div className="text-3xl mb-4">📚</div>
                            <h3 className="font-bold mb-2">Мої курси</h3>
                            <p className="text-gray-500 text-sm">Переглядайте матеріали та розклад ваших занять.</p>
                        </Link>
                        <div className="p-6 bg-gray-800/40 rounded-2xl border border-gray-800">
                            <div className="text-3xl mb-4">📊</div>
                            <h3 className="font-bold mb-2">Успішність</h3>
                            <p className="text-gray-500 text-sm">Слідкуйте за своїми оцінками та прогресом у навчанні.</p>
                        </div>
                        <div className="p-6 bg-gray-800/40 rounded-2xl border border-gray-800">
                            <div className="text-3xl mb-4">💬</div>
                            <h3 className="font-bold mb-2">Підтримка</h3>
                            <p className="text-gray-500 text-sm">Зв'яжіться з викладачами або адміністрацією.</p>
                        </div>
                    </div>
                </div>
            </main>
        </div>
    );
}

export default HomePage;
