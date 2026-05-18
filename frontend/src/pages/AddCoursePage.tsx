import React, { useState, useEffect } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import api from '../api/axios';
import type { Teacher } from '../types';

const AddCoursePage: React.FC = () => {
    const navigate = useNavigate();
    const [isLoading, setIsLoading] = useState(false);
    const [error, setError] = useState('');
    const [teachers, setTeachers] = useState<Teacher[]>([]);

    const [formData, setFormData] = useState({
        courseName: '',
        description: '',
        teacherId: 0
    });

    useEffect(() => {
        const fetchTeachers = async () => {
            try {
                const response = await api.get('/teachers');
                const teachersData = response.data.content || response.data;
                if (Array.isArray(teachersData)) {
                    setTeachers(teachersData);
                }
            } catch (err) {
                console.error('Помилка при завантаженні викладачів:', err);
            }
        };

        fetchTeachers();
    }, []);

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

        if (formData.teacherId === 0) {
            setError('Будь ласка, оберіть викладача.');
            setIsLoading(false);
            return;
        }

        try {
            await api.post('/admin/courses', formData);
            navigate('/admin/courses');
        } catch (err: any) {
            console.error('Помилка при створенні курсу:', err);
            setError(err.response?.data?.message || 'Не вдалося створити курс.');
        } finally {
            setIsLoading(false);
        }
    };

    const getTeacherDisplayName = (teacher: Teacher) => {
        if (teacher.fullName) return teacher.fullName;
        if (teacher.name) return teacher.name;
        if (teacher.firstName || teacher.lastName) {
            return `${teacher.firstName || ''} ${teacher.lastName || ''}`.trim();
        }
        return `Викладач #${teacher.teacherId}`;
    };

    return (
        <div className="min-h-screen bg-gray-900 text-white p-8 font-sans">
            <div className="max-w-2xl mx-auto">
                <Link to="/admin/courses" className="text-gray-400 hover:text-blue-400 mb-6 inline-block transition-colors font-medium">
                    &larr; Назад до списку курсів
                </Link>

                <div className="bg-gray-800 p-10 rounded-3xl border border-gray-700 shadow-2xl relative overflow-hidden">
                    <div className="absolute top-0 left-0 w-2 h-full bg-blue-500"></div>

                    <div className="mb-10">
                        <h1 className="text-3xl font-extrabold text-white tracking-tight">Створення нового курсу</h1>
                        <p className="text-gray-400 mt-2">Заповніть дані для реєстрації нової навчальної програми.</p>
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
                                placeholder="Наприклад: Основи Python"
                                className="w-full px-5 py-4 bg-gray-900 border border-gray-700 rounded-xl focus:outline-none focus:ring-2 focus:ring-blue-500/40 focus:border-blue-500 transition-all text-lg"
                            />
                        </div>

                        <div>
                            <label className="block text-sm font-semibold text-gray-400 mb-3 uppercase tracking-widest">Опис</label>
                            <textarea
                                name="description"
                                rows={4}
                                value={formData.description}
                                onChange={handleChange}
                                placeholder="Про що цей курс, які навички отримають студенти..."
                                className="w-full px-5 py-4 bg-gray-900 border border-gray-700 rounded-xl focus:outline-none focus:ring-2 focus:ring-blue-500/40 focus:border-blue-500 transition-all text-lg resize-none"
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
                                    className="w-full px-5 py-4 bg-gray-900 border border-gray-700 rounded-xl focus:outline-none focus:ring-2 focus:ring-blue-500/40 focus:border-blue-500 transition-all text-lg appearance-none cursor-pointer"
                                >
                                    <option value={0} disabled>Оберіть викладача</option>
                                    {teachers.map(teacher => (
                                        <option key={teacher.teacherId} value={teacher.teacherId}>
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
                                className="w-full bg-blue-600 hover:bg-blue-500 disabled:bg-gray-700 text-white font-black py-5 rounded-2xl shadow-xl shadow-blue-900/20 transition-all transform hover:-translate-y-1 active:scale-95 flex justify-center items-center gap-3 text-xl"
                            >
                                {isLoading ? (
                                    <>
                                        <div className="w-6 h-6 border-4 border-white/30 border-t-white rounded-full animate-spin"></div>
                                        Створення...
                                    </>
                                ) : (
                                    'Створити курс'
                                )}
                            </button>
                        </div>
                    </form>
                </div>
            </div>
        </div>
    );
};

export default AddCoursePage;
