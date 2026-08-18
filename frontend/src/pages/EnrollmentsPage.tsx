import { useEffect, useState, useCallback } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import api from '../api/axios';
import type { Enrollment, Course } from '../types';

function EnrollmentsPage() {
    const [courses, setCourses] = useState<(Enrollment | Course)[]>([]);
    const [loading, setLoading] = useState(true);
    const [error, setError] = useState<string | null>(null);
    const [role, setRole] = useState<'STUDENT' | 'TEACHER' | 'ADMIN' | null>(null);
    const navigate = useNavigate();

    const extractRole = useCallback(() => {
        const token = localStorage.getItem('jwt_token');
        if (!token) {
            navigate('/');
            return;
        }
        try {
            const base64Url = token.split('.')[1];
            const base64 = base64Url.replace(/-/g, '+').replace(/_/g, '/');
            const jsonPayload = decodeURIComponent(atob(base64).split('').map(function (c) {
                return '%' + ('00' + c.charCodeAt(0).toString(16)).slice(-2);
            }).join(''));
            const payload = JSON.parse(jsonPayload);
            const roles = payload.roles || payload.role || [];

            if (Array.isArray(roles)) {
                if (roles.includes('ROLE_TEACHER') || roles.includes('TEACHER')) setRole('TEACHER');
                else if (roles.includes('ROLE_STUDENT') || roles.includes('STUDENT')) setRole('STUDENT');
                else if (roles.includes('ROLE_ADMIN') || roles.includes('ADMIN')) setRole('ADMIN');
            } else {
                if (roles === 'ROLE_TEACHER' || roles === 'TEACHER') setRole('TEACHER');
                else if (roles === 'ROLE_STUDENT' || roles === 'STUDENT') setRole('STUDENT');
                else if (roles === 'ROLE_ADMIN' || roles === 'ADMIN') setRole('ADMIN');
            }
        } catch (e) {
            console.error("Error parsing token", e);
            navigate('/');
        }
    }, [navigate]);

    useEffect(() => {
        extractRole();
    }, [extractRole]);

    useEffect(() => {
        if (!role) return;

        let isMounted = true;
        const fetchMyCourses = async () => {
            try {
                setLoading(true);
                // Если вчитель — /courses/my/courses, адмін — /courses, студент — /enrollments/my
                const endpoint = role === 'TEACHER' ? '/courses/my/courses' : role === 'ADMIN' ? '/courses' : '/enrollments/my';
                const response = await api.get<any>(endpoint);
                
                if (isMounted) {
                    const data = response.data;
                    const actualList = Array.isArray(data) ? data : (data?.content || []);
                    setCourses(actualList);
                    setLoading(false);
                }
            } catch (err) {
                console.error('Помилка при завантаженні курсів:', err);
                if (isMounted) {
                    setError('Не вдалося завантажити ваші курси. Спробуйте пізніше.');
                    setLoading(false);
                }
            }
        };

        fetchMyCourses();
        return () => { isMounted = false; };
    }, [role]);

    if (loading) {
        return (
            <div className="min-h-screen bg-gray-900 text-white flex items-center justify-center">
                <div className="animate-spin rounded-full h-12 w-12 border-t-2 border-b-2 border-emerald-500"></div>
            </div>
        );
    }

    if (error) {
        return (
            <div className="min-h-screen bg-gray-900 text-white p-8 text-center">
                <p className="text-red-500 mb-4">{error}</p>
                <Link to="/home" className="text-emerald-400">&larr; Повернутися</Link>
            </div>
        );
    }

    return (
        <div className="min-h-screen bg-gray-900 text-white p-8">
            <div className="max-w-6xl mx-auto">
                <Link to="/home" className="text-emerald-400 hover:text-emerald-300 mb-6 inline-block">
                    &larr; Назад на головну
                </Link>
                <h1 className="text-3xl font-bold mb-8">
                    {role === 'TEACHER' ? 'Мої навчальні курси' : 'Мої курси'}
                </h1>

                {courses.length === 0 ? (
                    <div className="bg-gray-800 p-8 rounded-xl border border-gray-700 text-center">
                        <p className="text-gray-400">
                            {role === 'TEACHER' 
                                ? 'За вами поки не закріплено жодного курсу.' 
                                : 'Ви ще не записані на жоден курс.'}
                        </p>
                    </div>
                ) : (
                    <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-6">
                        {courses.map((item) => {
                            // Для студента це Enrollment (item.courseId), для вчителя Course (item.courseId)
                            const courseId = 'courseId' in item ? item.courseId : (item as Enrollment).courseId;
                            const courseName = 'courseName' in item ? item.courseName : '';
                            const uniqueKey = 'enrollmentId' in item ? item.enrollmentId : (item as Course).courseId;

                            return (
                                <div 
                                    key={uniqueKey} 
                                    className="bg-gray-800 p-6 rounded-2xl border border-gray-700 hover:border-emerald-500/50 transition-colors shadow-lg"
                                >
                                    <div className="mb-4">
                                        <h3 className="text-xl font-bold text-white">
                                            {courseName}
                                        </h3>
                                        {'description' in item && item.description && (
                                            <p className="text-gray-400 text-sm mt-2 line-clamp-2">
                                                {item.description}
                                            </p>
                                        )}
                                    </div>
                                    <Link 
                                        to={`/courses/${courseId}`}
                                        className="inline-block bg-emerald-600 hover:bg-emerald-500 text-white px-4 py-2 rounded-lg text-sm font-bold transition-all"
                                    >
                                        Перейти до курсу
                                    </Link>
                                </div>
                            );
                        })}
                    </div>
                )}
            </div>
        </div>
    );
}

export default EnrollmentsPage;
