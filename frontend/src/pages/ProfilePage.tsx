import React, { useState, useEffect, useCallback } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import api from '../api/axios';
import type { StudentProfile, Enrollment, Grade } from '../types';

const ProfilePage: React.FC = () => {
    const navigate = useNavigate();
    const [activeTab, setActiveTab] = useState<'info' | 'enrollments'>('info');
    const [profile, setProfile] = useState<StudentProfile | null>(null);
    const [enrollments, setEnrollments] = useState<Enrollment[]>([]);
    const [isLoading, setIsLoading] = useState(true);
    const [error, setError] = useState('');

    // Стан для модального вікна оцінок
    const [selectedEnrollment, setSelectedEnrollment] = useState<number | null>(null);
    const [selectedCourseName, setSelectedCourseName] = useState('');
    const [grades, setGrades] = useState<Grade[]>([]);
    const [isLoadingGrades, setIsLoadingGrades] = useState(false);

    const [currentPage, setCurrentPage] = useState(0);
    const [totalPages, setTotalPages] = useState(0);

    const fetchProfile = useCallback(async () => {
        try {
            const response = await api.get('/my-profile/student');
            setProfile(response.data);
        } catch (err: any) {
            console.error('Помилка профілю:', err);
            setError('Не вдалося завантажити дані профілю.');
        }
    }, []);

    const fetchEnrollments = useCallback(async (page: number) => {
        setIsLoading(true);
        try {
            const response = await api.get('/my-profile/student/enrollments', {
                params: { page, size: 10 }
            });
            const data = response.data.content || response.data;
            setEnrollments(Array.isArray(data) ? data : []);
            setTotalPages(response.data.totalPages || 1);
        } catch (err) {
            console.error('Помилка записів:', err);
            setError('Не вдалося завантажити ваші курси.');
        } finally {
            setIsLoading(false);
        }
    }, []);

    useEffect(() => {
        const token = localStorage.getItem('jwt_token');
        if (!token) {
            navigate('/');
            return;
        }
        fetchProfile();
    }, [navigate, fetchProfile]);

    useEffect(() => {
        if (activeTab === 'enrollments') {
            fetchEnrollments(currentPage);
        }
    }, [activeTab, currentPage, fetchEnrollments]);

    const fetchGrades = async (enrollmentId: number, courseName: string) => {
        setSelectedEnrollment(enrollmentId);
        setSelectedCourseName(courseName);
        setIsLoadingGrades(true);
        setGrades([]);
        try {
            const response = await api.get(`/my-profile/student/enrollments/${enrollmentId}/grades`);
            const data = response.data;
            // Перевіряємо, чи прийшов масив безпосередньо або об'єкт Page з полем content
            const actualGrades = Array.isArray(data) ? data : (data?.content || []);
            setGrades(actualGrades);
        } catch (err) {
            console.error('Помилка оцінок:', err);
            setGrades([]);
        } finally {
            setIsLoadingGrades(false);
        }
    };

    const closeGradesModal = () => {
        setSelectedEnrollment(null);
        setGrades([]);
    };

    if (isLoading && activeTab === 'info' && !profile) {
        return (
            <div className="min-h-screen bg-gray-900 text-white flex items-center justify-center">
                <div className="animate-pulse text-emerald-400 text-xl font-bold">Завантаження профілю...</div>
            </div>
        );
    }

    return (
        <div className="min-h-screen bg-gray-900 text-white p-4 md:p-8 font-sans">
            <div className="max-w-4xl mx-auto">
                <Link to="/home" className="text-gray-400 hover:text-white mb-8 inline-block transition-colors font-medium">
                    &larr; На головну
                </Link>

                <div className="flex flex-col md:flex-row items-center gap-8 mb-12">
                    <div className="w-32 h-32 rounded-3xl overflow-hidden shadow-2xl shadow-emerald-500/20 border-2 border-emerald-500/20 bg-gray-800">
                        <img 
                            src="/student-default.png" 
                            alt="Profile" 
                            className="w-full h-full object-cover"
                            onError={(e) => {
                                // Якщо файлу ще немає, покажемо гарний градієнт як заплатку
                                (e.target as HTMLImageElement).src = "https://ui-avatars.com/api/?name=" + (profile?.firstName || 'S') + "&background=10b981&color=fff&size=128";
                            }}
                        />
                    </div>
                    <div>
                        <h1 className="text-4xl font-black tracking-tight mb-2">
                            {profile?.firstName} {profile?.lastName}
                        </h1>
                        <p className="text-gray-400 font-mono">ID студента: #{profile?.id}</p>
                    </div>
                </div>

                {/* Вкладки */}
                <div className="flex border-b border-gray-800 mb-8 overflow-x-auto no-scrollbar">
                    <button
                        onClick={() => setActiveTab('info')}
                        className={`px-8 py-4 font-bold text-sm uppercase tracking-widest transition-all relative ${
                            activeTab === 'info' ? 'text-emerald-400' : 'text-gray-500 hover:text-gray-300'
                        }`}
                    >
                        Особисті дані
                        {activeTab === 'info' && <div className="absolute bottom-0 left-0 w-full h-1 bg-emerald-400 rounded-t-full"></div>}
                    </button>
                    <button
                        onClick={() => setActiveTab('enrollments')}
                        className={`px-8 py-4 font-bold text-sm uppercase tracking-widest transition-all relative ${
                            activeTab === 'enrollments' ? 'text-emerald-400' : 'text-gray-500 hover:text-gray-300'
                        }`}
                    >
                        Моє навчання
                        {activeTab === 'enrollments' && <div className="absolute bottom-0 left-0 w-full h-1 bg-emerald-400 rounded-t-full"></div>}
                    </button>
                </div>

                {error && (
                    <div className="bg-red-500/10 border border-red-500/50 text-red-400 p-4 rounded-xl mb-8 flex items-center gap-3">
                        <span className="text-xl">⚠️</span> {error}
                    </div>
                )}

                {/* Вміст вкладок */}
                <div className="transition-all duration-300">
                    {activeTab === 'info' && profile && (
                        <div className="grid grid-cols-1 md:grid-cols-2 gap-6">
                            <div className="bg-gray-800 p-8 rounded-2xl border border-gray-700 shadow-xl group hover:border-emerald-500/50 transition-all">
                                <label className="text-xs font-black uppercase text-gray-500 tracking-widest block mb-1">Email</label>
                                <p className="text-xl font-medium text-white">{profile.email}</p>
                            </div>
                            <div className="bg-gray-800 p-8 rounded-2xl border border-gray-700 shadow-xl group hover:border-emerald-500/50 transition-all">
                                <label className="text-xs font-black uppercase text-gray-500 tracking-widest block mb-1">Телефон</label>
                                <p className="text-xl font-medium text-white">{profile.phoneNumber || 'Не вказано'}</p>
                            </div>
                        </div>
                    )}

                    {activeTab === 'enrollments' && (
                        <div className="space-y-4">
                            {isLoading ? (
                                <div className="text-center py-12 text-gray-500 italic">Завантаження списку курсів...</div>
                            ) : enrollments.length === 0 ? (
                                <div className="bg-gray-800 p-12 rounded-2xl border border-gray-700 text-center">
                                    <p className="text-gray-400">У вас поки немає активних записів на курси.</p>
                                </div>
                            ) : (
                                enrollments.map((enr) => (
                                    <div 
                                        key={enr.enrollmentId}
                                        onClick={() => fetchGrades(enr.enrollmentId, enr.courseName)}
                                        className="bg-gray-800 p-6 rounded-2xl border border-gray-700 hover:border-emerald-500 hover:shadow-lg hover:shadow-emerald-500/5 transition-all cursor-pointer group flex justify-between items-center"
                                    >
                                        <div>
                                            <h3 className="text-xl font-bold text-white group-hover:text-emerald-400 transition-colors">
                                                {enr.courseName}
                                            </h3>
                                            <p className="text-sm text-gray-500 mt-1 font-mono">ID запису: #{enr.enrollmentId}</p>
                                        </div>
                                        <div className="text-emerald-400 font-bold flex items-center gap-2">
                                            Успішність <span className="text-xl group-hover:translate-x-1 transition-transform">→</span>
                                        </div>
                                    </div>
                                ))
                            )}

                            {totalPages > 1 && (
                                <div className="flex justify-center gap-4 mt-8">
                                    <button 
                                        disabled={currentPage === 0}
                                        onClick={() => setCurrentPage(p => p - 1)}
                                        className="px-6 py-2 bg-gray-800 hover:bg-gray-700 disabled:opacity-30 rounded-lg transition-colors border border-gray-700"
                                    >
                                        Назад
                                    </button>
                                    <button 
                                        disabled={currentPage >= totalPages - 1}
                                        onClick={() => setCurrentPage(p => p + 1)}
                                        className="px-6 py-2 bg-gray-800 hover:bg-gray-700 disabled:opacity-30 rounded-lg transition-colors border border-gray-700"
                                    >
                                        Вперед
                                    </button>
                                </div>
                            )}
                        </div>
                    )}
                </div>
            </div>

            {/* Модальне вікно оцінок */}
            {selectedEnrollment && (
                <div className="fixed inset-0 z-[100] flex items-center justify-center p-4 backdrop-blur-sm bg-black/60 transition-opacity">
                    <div className="bg-gray-800 w-full max-w-2xl rounded-3xl border border-gray-700 shadow-2xl overflow-hidden animate-in fade-in zoom-in duration-200">
                        <div className="p-8 border-b border-gray-700 flex justify-between items-center bg-gray-800/50">
                            <div>
                                <h2 className="text-2xl font-black text-white">{selectedCourseName}</h2>
                                <p className="text-emerald-400 text-sm font-bold uppercase tracking-widest mt-1">Журнал успішності</p>
                            </div>
                            <button 
                                onClick={closeGradesModal}
                                className="text-gray-400 hover:text-white p-2 hover:bg-gray-700 rounded-xl transition-all"
                            >
                                <svg className="w-6 h-6" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                                    <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M6 18L18 6M6 6l12 12" />
                                </svg>
                            </button>
                        </div>

                        <div className="p-8 max-h-[60vh] overflow-y-auto custom-scrollbar">
                            {isLoadingGrades ? (
                                <div className="text-center py-12 animate-pulse text-emerald-400">Завантаження даних про оцінки...</div>
                            ) : grades.length === 0 ? (
                                <div className="text-center py-12 text-gray-500 italic">Поки не виставлено жодної оцінки за цей курс.</div>
                            ) : (
                                <div className="space-y-4">
                                    {grades.map(grade => (
                                        <div key={grade.gradeId} className="bg-gray-900/50 p-6 rounded-2xl border border-gray-700/50 flex justify-between items-center hover:bg-gray-900 transition-colors">
                                            <div className="flex-grow">
                                                <h4 className="font-bold text-white text-lg mb-1">{grade.description || 'Без опису'}</h4>
                                                <p className="text-gray-500 text-sm font-mono">Дата: {new Date(grade.dateOfGiven).toLocaleDateString()}</p>
                                            </div>
                                            <div className={`text-3xl font-black px-6 py-2 rounded-2xl ${
                                                grade.score >= 90 ? 'text-emerald-400 bg-emerald-400/10' : 
                                                grade.score >= 70 ? 'text-yellow-400 bg-yellow-400/10' : 'text-red-400 bg-red-400/10'
                                            }`}>
                                                {grade.score}
                                            </div>
                                        </div>
                                    ))}
                                </div>
                            )}
                        </div>

                        <div className="p-6 bg-gray-900/30 text-center">
                            <button 
                                onClick={closeGradesModal}
                                className="w-full bg-gray-700 hover:bg-gray-600 text-white font-bold py-4 rounded-xl transition-all"
                            >
                                Закрити
                            </button>
                        </div>
                    </div>
                </div>
            )}
        </div>
    );
};

export default ProfilePage;
