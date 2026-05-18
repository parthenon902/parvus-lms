import { useState, useEffect } from 'react';
import { Link, useNavigate, useParams } from 'react-router-dom';
import api from '../api/axios';

function EditTeacherPage() {
    const { id } = useParams();
    const navigate = useNavigate();
    const [isLoading, setIsLoading] = useState(false);
    const [isFetching, setIsFetching] = useState(true);
    const [error, setError] = useState('');

    const [formData, setFormData] = useState({
        id: Number(id), // Використовуємо 'id', оскільки це стандарт для TeacherUpdateDto
        firstName: '',
        lastName: '',
        phoneNumber: '',
        email: ''
    });

    useEffect(() => {
        const fetchTeacher = async () => {
            try {
                const response = await api.get(`/teachers/${id}`);
                const teacher = response.data;
                setFormData({
                    id: teacher.teacherId || Number(id),
                    firstName: teacher.firstName || '',
                    lastName: teacher.lastName || '',
                    phoneNumber: teacher.phoneNumber || '',
                    email: teacher.email || ''
                });
            } catch (err: any) {
                console.error('Помилка при завантаженні даних вчителя:', err);
                setError('Не вдалося завантажити дані викладача для редагування.');
            } finally {
                setIsFetching(false);
            }
        };

        fetchTeacher();
    }, [id]);

    const handleChange = (e: React.ChangeEvent<HTMLInputElement>) => {
        const { name, value } = e.target;
        setFormData(prev => ({
            ...prev,
            [name]: value
        }));
    };

    const handleSubmit = async (e: React.FormEvent) => {
        e.preventDefault();
        setIsLoading(true);
        setError('');

        try {
            // ВАЖЛИВО: У контролері @PatchMapping без {id}, тому відправляємо на корінь /teachers
            // а ID передаємо всередині formData (у полі 'id')
            await api.patch('/teachers', formData);
            navigate('/teachers');
        } catch (err: any) {
            console.error('Помилка при оновленні вчителя:', err);
            setError(err.response?.data?.message || 'Не вдалося оновити дані викладача.');
        } finally {
            setIsLoading(false);
        }
    };

    if (isFetching) {
        return (
            <div className="min-h-screen bg-gray-900 text-white flex items-center justify-center">
                <div className="text-center">
                    <div className="animate-spin h-10 w-10 border-4 border-purple-500 border-t-transparent rounded-full mx-auto mb-4"></div>
                    <p className="text-gray-400">Завантаження даних...</p>
                </div>
            </div>
        );
    }

    return (
        <div className="min-h-screen bg-gray-900 text-white p-8">
            <div className="max-w-2xl mx-auto">
                <Link to="/teachers" className="text-purple-400 hover:text-purple-300 mb-6 inline-block font-medium transition-colors font-medium">
                    &larr; Назад до списку
                </Link>

                <div className="bg-gray-800 p-8 rounded-2xl border border-gray-700 shadow-2xl relative overflow-hidden">
                    <div className="absolute top-0 left-0 w-2 h-full bg-purple-500"></div>
                    
                    <div className="flex justify-between items-center mb-8">
                        <h1 className="text-3xl font-bold tracking-tight">Редагування вчителя</h1>
                        <span className="bg-gray-700/50 px-4 py-1 rounded-full text-purple-400 font-mono text-sm border border-purple-500/20">ID: #{id}</span>
                    </div>

                    {error && (
                        <div className="bg-red-500/10 border border-red-500/50 text-red-400 p-4 rounded-xl mb-6 flex items-center gap-3">
                            <span className="text-xl">⚠️</span> {error}
                        </div>
                    )}

                    <form onSubmit={handleSubmit} className="space-y-6">
                        <div className="grid grid-cols-1 md:grid-cols-2 gap-6">
                            <div>
                                <label className="block text-sm font-medium text-gray-400 mb-2 uppercase tracking-wider">Ім'я</label>
                                <input
                                    required
                                    type="text"
                                    name="firstName"
                                    value={formData.firstName}
                                    onChange={handleChange}
                                    placeholder="Іван"
                                    className="w-full px-4 py-3 bg-gray-900 border border-gray-700 rounded-lg focus:outline-none focus:border-purple-500 transition-all text-white"
                                />
                            </div>
                            <div>
                                <label className="block text-sm font-medium text-gray-400 mb-2 uppercase tracking-wider">Прізвище</label>
                                <input
                                    required
                                    type="text"
                                    name="lastName"
                                    value={formData.lastName}
                                    onChange={handleChange}
                                    placeholder="Іванов"
                                    className="w-full px-4 py-3 bg-gray-900 border border-gray-700 rounded-lg focus:outline-none focus:border-purple-500 transition-all text-white"
                                />
                            </div>
                        </div>

                        <div>
                            <label className="block text-sm font-medium text-gray-400 mb-2 uppercase tracking-wider">Телефон</label>
                            <input
                                required
                                type="tel"
                                name="phoneNumber"
                                value={formData.phoneNumber}
                                onChange={handleChange}
                                placeholder="+380 (99) 000-00-00"
                                className="w-full px-4 py-3 bg-gray-900 border border-gray-700 rounded-lg focus:outline-none focus:border-purple-500 transition-all text-white"
                            />
                        </div>

                        <div>
                            <label className="block text-sm font-medium text-gray-400 mb-2 uppercase tracking-wider">Email (Логін)</label>
                            <input
                                required
                                type="email"
                                name="email"
                                value={formData.email}
                                onChange={handleChange}
                                placeholder="ivanov@example.com"
                                className="w-full px-4 py-3 bg-gray-900 border border-gray-700 rounded-lg focus:outline-none focus:border-purple-500 transition-all text-white"
                            />
                        </div>

                        <div className="pt-4">
                            <button
                                type="submit"
                                disabled={isLoading}
                                className="w-full bg-purple-600 hover:bg-purple-500 disabled:bg-gray-700 text-white font-bold py-4 rounded-xl shadow-lg transition-all transform hover:-translate-y-1 active:scale-95 flex justify-center items-center gap-2 text-lg"
                            >
                                {isLoading ? (
                                    <>
                                        <div className="w-5 h-5 border-2 border-white/30 border-t-white rounded-full animate-spin"></div>
                                        Збереження...
                                    </>
                                ) : (
                                    'Оновити дані вчителя'
                                )}
                            </button>
                        </div>
                    </form>
                </div>
            </div>
        </div>
    );
}

export default EditTeacherPage;
