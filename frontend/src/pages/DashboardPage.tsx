import { Link, useNavigate } from 'react-router-dom';

function DashboardPage() {
    const navigate = useNavigate();

    const handleLogout = () => {
        localStorage.removeItem('jwt_token');
        navigate('/');
    };

    return (
        <div className="min-h-screen bg-gray-900 text-white p-8">
            <div className="max-w-6xl mx-auto">
                <div className="flex justify-between items-center mb-12">
                    <h1 className="text-3xl font-bold">Панель адміністратора</h1>
                    <button
                        onClick={handleLogout}
                        className="bg-red-500/10 text-red-500 border border-red-500/20 hover:bg-red-500 hover:text-white px-4 py-2 rounded-lg font-medium transition-all"
                    >
                        Вийти
                    </button>
                </div>

                {/* Сітка з 3 панелей */}
                <div className="grid grid-cols-1 md:grid-cols-3 gap-8">

                    {/* Панель Студенти */}
                    <div className="bg-gray-800 p-8 rounded-2xl border border-gray-700 hover:border-emerald-500 hover:shadow-[0_0_20px_rgba(16,185,129,0.2)] transition-all group relative">
                        <Link to="/students" className="block">
                            <div className="text-4xl mb-4">👨‍🎓</div>
                            <h2 className="text-2xl font-semibold mb-2 group-hover:text-emerald-400 transition-colors">Студенти</h2>
                            <p className="text-gray-400">Перегляд та управління базою студентів.</p>
                        </Link>
                        <Link 
                            to="/students/new" 
                            className="mt-4 inline-block text-emerald-500 hover:text-emerald-400 font-medium text-sm border-t border-gray-700 pt-4 w-full"
                        >
                            + Додати студента
                        </Link>
                    </div>

                    {/* Панель Вчителі */}
                    <div className="bg-gray-800 p-8 rounded-2xl border border-gray-700 hover:border-purple-500 hover:shadow-[0_0_20px_rgba(168,85,247,0.2)] transition-all group relative">
                        <Link to="/teachers" className="block">
                            <div className="text-4xl mb-4">👨‍🏫</div>
                            <h2 className="text-2xl font-semibold mb-2 group-hover:text-purple-400 transition-colors">Вчителі</h2>
                            <p className="text-gray-400">Список викладачів та управління штатом.</p>
                        </Link>
                        <Link 
                            to="/teachers/new" 
                            className="mt-4 inline-block text-purple-500 hover:text-purple-400 font-medium text-sm border-t border-gray-700 pt-4 w-full"
                        >
                            + Додати вчителя
                        </Link>
                    </div>

                    {/* Панель Курси */}
                    <div className="bg-gray-800 p-8 rounded-2xl border border-gray-700 hover:border-blue-500 hover:shadow-[0_0_20px_rgba(59,130,246,0.2)] transition-all group relative">
                        <Link to="/admin/courses" className="block">
                            <div className="text-4xl mb-4">📚</div>
                            <h2 className="text-2xl font-semibold mb-2 group-hover:text-blue-400 transition-colors">Курси</h2>
                            <p className="text-gray-400">Управління навчальними програмами та зарахуваннями.</p>
                        </Link>
                        <Link 
                            to="/courses/new" 
                            className="mt-4 inline-block text-blue-500 hover:text-blue-400 font-medium text-sm border-t border-gray-700 pt-4 w-full"
                        >
                            + Додати курс
                        </Link>
                    </div>

                </div>
            </div>
        </div>
    );
}

export default DashboardPage;
