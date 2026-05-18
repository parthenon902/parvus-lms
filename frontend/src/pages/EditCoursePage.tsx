import React, { useState, useEffect } from 'react';
import { Link, useNavigate, useParams } from 'react-router-dom';
import api from '../api/axios';
import type { Teacher } from '../types';

const EditCoursePage: React.FC = () => {
    const { id } = useParams<{ id: string }>();
    const navigate = useNavigate();
    const [isLoading, setIsLoading] = useState(false);
    const [isFetching, setIsFetching] = useState(true);
    const [error, setError] = useState('');
    const [teachers, setTeachers] = useState<Teacher[]>([]);

    const [formData, setFormData] = useState({
        courseId: Number(id),
        courseName: '',
        description: '',
        teacherId: 0
    });

    useEffect(() => {
        const fetchData = async () => {
            try {
                // Завантажуємо дані курсу
                const courseRes = await api.get(`/courses/${id}`);
                const course = courseRes.data;

                setFormData({
                    courseId: course.courseId,
                    courseName: course.courseName,
                    description: course.description || '',
                    teacherId: course.teacherId || 0
                });

                // Завантажуємо список вчителів для вибору
                const teachersRes = await api.get('/teachers');
                // Перевіряємо, чи прийшов масив безпосередньо або об'єкт з полем content
                const teachersData = teachersRes.data.content || teachersRes.data;

                if (Array.isArray(teachersData)) {
                    setTeachers(teachersData);
                } else {
                    console.error('Expected array of teachers, but got:', teachersRes.data);
                }
            } catch (err: any) {
                console.error('Помилка при завантаженні даних:', err);
                setError('Не вдалося завантажити дані для редагування.');
            } finally {
                setIsFetching(false);
            }
        };

        fetchData();
    }, [id]);

    const handleChange = (e: React.ChangeEvent<HTMLInputElement | HTMLTextAreaElement | HTMLSelectElement>) => {
        const { name, value } = e.target;
        setFormData(prev => ({
            ...prev,
            [name]: name === 'teacherId' ? Number(value) : value
        }));
    };

    const handleSubmit = async (e: React.FormEvent) => {
        e.preventDefault();
        setIsLoading(true);
        setError('');

        try {
            await api.patch('/courses', formData);
            navigate('/admin/courses');
        } catch (err: any) {
            console.error('Помилка при оновленні курсу:', err);
            setError(err.response?.data?.message || 'Не вдалося оновити курс.');
        } finally {
            setIsLoading(false);
        }
    };

    // Функція для отримання імені вчителя, що відображається
    const getTeacherDisplayName = (teacher: Teacher) => {
        if (teacher.fullName) return teacher.fullName;
        if (teacher.name) return teacher.name;
        if (teacher.firstName || teacher.lastName) {
            return `${teacher.firstName || ''} ${teacher.lastName || ''}`.trim();
        }
        return `Вчитель #${teacher.teacherId}`;
    };

    if (isFetching) {
        return (
            <div className="min-h-screen bg-gray-900 text-white flex items-center justify-center">
                <div className="text-xl animate-pulse text-emerald-500">Завантаження даних курсу...</div>
            </div>
        );
    }

    return (
        <div className="min-h-screen bg-gray-900 text-white p-8 font-sans">
            <div className="max-w-2xl mx-auto">
                <Link to="/admin/courses" className="text-gray-400 hover:text-emerald-400 mb-6 inline-block transition-colors font-medium">
                    &larr; Назад до списку курсів
                </Link>

                <div className="bg-gray-800 p-10 rounded-3xl border border-gray-700 shadow-2xl relative overflow-hidden">
                    <div className="absolute top-0 left-0 w-2 h-full bg-emerald-500"></div>

                    <div className="flex justify-between items-center mb-10">
                        <h1 className="text-3xl font-extrabold text-white tracking-tight">Редагування курсу</h1>
                        <span className="bg-gray-700/50 px-4 py-1 rounded-full text-emerald-400 font-mono text-sm border border-emerald-500/20">ID: #{id}</span>
                    </div>

                    {error && (
                        <div className="bg-red-500/10 border border-red-500/50 text-red-400 p-4 rounded-xl mb-8 flex items-center gap-3">
                            <span className="text-2xl">⚠️</span> {error}
                        </div>
                    )}

                    <form onSubmit={handleSubmit} className="space-y-8">
                        <div>
                            <label className="block text-sm font-semibold text-gray-400 mb-3 uppercase tracking-widest">Назва курсу</label>
                            <input
                                required
                                type="text"
                                name="courseName"
                                value={formData.courseName}
                                onChange={handleChange}
                                placeholder="Наприклад: Програмування на Java"
                                className="w-full px-5 py-4 bg-gray-900 border border-gray-700 rounded-xl focus:outline-none focus:ring-2 focus:ring-emerald-500/40 focus:border-emerald-500 transition-all text-lg text-white"
                            />
                        </div>

                        <div>
                            <label className="block text-sm font-semibold text-gray-400 mb-3 uppercase tracking-widest">Опис</label>
                            <textarea
                                name="description"
                                rows={4}
                                value={formData.description}
                                onChange={handleChange}
                                placeholder="Короткий опис навчальної програми..."
                                className="w-full px-5 py-4 bg-gray-900 border border-gray-700 rounded-xl focus:outline-none focus:ring-2 focus:ring-emerald-500/40 focus:border-emerald-500 transition-all text-lg resize-none text-white"
                            />
                        </div>

                        <div>
                            <label className="block text-sm font-semibold text-gray-400 mb-3 uppercase tracking-widest">Викладач</label>
                            <div className="relative">
                                <select
                                    required
                                    name="teacherId"
                                    value={formData.teacherId}
                                    onChange={handleChange}
                                    className="w-full px-5 py-4 bg-gray-900 border border-gray-700 rounded-xl focus:outline-none focus:ring-2 focus:ring-emerald-500/40 focus:border-emerald-500 transition-all text-lg appearance-none cursor-pointer text-white"
                                >
                                    <option value={0} disabled className="text-gray-500">Оберіть викладача</option>
                                    {teachers.map(teacher => (
                                        <option key={teacher.teacherId} value={teacher.teacherId} className="bg-gray-900 text-white">
                                            {getTeacherDisplayName(teacher)} (ID: {teacher.teacherId})
                                        </option>
                                    ))}
                                </select>
                                <div className="absolute right-5 top-1/2 -translate-y-1/2 pointer-events-none text-gray-500">
                                    ▼
                                </div>
                            </div>
                        </div>

                        <div className="pt-6">
                            <button
                                type="submit"
                                disabled={isLoading}
                                className="w-full bg-emerald-600 hover:bg-emerald-500 disabled:bg-gray-700 text-white font-black py-5 rounded-2xl shadow-xl shadow-emerald-900/20 transition-all transform hover:-translate-y-1 active:scale-95 flex justify-center items-center gap-3 text-xl"
                            >
                                {isLoading ? (
                                    <>
                                        <div className="w-6 h-6 border-4 border-white/30 border-t-white rounded-full animate-spin"></div>
                                        Збереження...
                                    </>
                                ) : (
                                    'Оновити курс'
                                )}
                            </button>
                        </div>
                    </form>
                </div>
            </div>
        </div>
    );
};

export default EditCoursePage;
