// Код для CoursesPage.tsx (для EnrollmentsPage зроби те саме, просто зміни назви)
import { Link } from 'react-router-dom';

function CoursesPage() {
    return (
        <div className="min-h-screen bg-gray-900 text-white p-8">
            <div className="max-w-6xl mx-auto">
                <Link to="/dashboard" className="text-emerald-400 hover:text-emerald-300 mb-6 inline-block">
                    &larr; Назад до панелі
                </Link>
                <h1 className="text-3xl font-bold mb-8">Управління курсами</h1>
                <div className="bg-gray-800 p-6 rounded-xl border border-gray-700">
                    <p className="text-gray-400"></p>
                </div>
            </div>
        </div>
    );
}

export default CoursesPage;
