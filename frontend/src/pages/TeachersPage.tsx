import { useState, useEffect, useCallback } from 'react';
import { Link } from 'react-router-dom';
import api from '../api/axios';
import type { Teacher } from '../types';

const SortIcon = ({ field, currentField, direction }: { field: string, currentField: string, direction: 'asc' | 'desc' }) => {
    if (field !== currentField) return <span className="text-gray-600 ml-1">↕</span>;
    return direction === 'asc' ? <span className="text-purple-400 ml-1">↑</span> : <span className="text-purple-400 ml-1">↓</span>;
};

function TeachersPage() {
    const [teachers, setTeachers] = useState<Teacher[]>([]);
    const [isLoading, setIsLoading] = useState(true);
    const [error, setError] = useState('');

    const [currentPage, setCurrentPage] = useState(0);
    const [totalPages, setTotalPages] = useState(0);
    const [totalElements, setTotalElements] = useState(0);

    const [searchInput, setSearchInput] = useState('');
    const [debouncedQuery, setDebouncedQuery] = useState('');

    const [sortField, setSortField] = useState<string>('teacherId');
    const [sortDirection, setSortDirection] = useState<'asc' | 'desc'>('asc');

    const fetchTeachers = useCallback(async () => {
        setIsLoading(true);
        try {
            const requestParams: Record<string, any> = {
                page: currentPage,
                size: 10,
                sort: `${sortField},${sortDirection}`
            };

            if (debouncedQuery.trim() !== '') {
                requestParams.search = debouncedQuery;
            }

            const response = await api.get('/teachers', {
                params: requestParams
            });

            // Обробка Pageable відповіді або звичайного масиву
            const data = response.data.content || response.data;
            setTeachers(Array.isArray(data) ? data : []);
            setTotalPages(response.data.totalPages || 1);
            setTotalElements(response.data.totalElements || (Array.isArray(data) ? data.length : 0));
        } catch (err) {
            console.error('Помилка:', err);
            setError('Не вдалося завантажити список викладачів.');
        } finally {
            setIsLoading(false);
        }
    }, [currentPage, debouncedQuery, sortField, sortDirection]);

    useEffect(() => {
        const timer = setTimeout(() => {
            setDebouncedQuery(searchInput);
            setCurrentPage(0);
        }, 300);

        return () => clearTimeout(timer);
    }, [searchInput]);

    useEffect(() => {
        fetchTeachers();
    }, [fetchTeachers]);

    const handleSort = (field: string) => {
        if (sortField === field) {
            setSortDirection(sortDirection === 'asc' ? 'desc' : 'asc');
        } else {
            setSortField(field);
            setSortDirection('asc');
        }
        setCurrentPage(0);
    };

    const handleClearSearch = () => {
        setSearchInput('');
    };

    const handleDelete = async (teacherId: number) => {
        if (window.confirm('Ви впевнені, що хочете видалити цього викладача?')) {
            try {
                await api.delete(`/teachers/${teacherId}`);
                fetchTeachers();
            } catch (err) {
                console.error('Помилка при видаленні:', err);
                alert('Не вдалося видалити викладача.');
            }
        }
    };



    return (
        <div className="min-h-screen bg-gray-900 text-white p-8">
            <div className="max-w-6xl mx-auto">
                <Link to="/dashboard" className="text-purple-400 hover:text-purple-300 mb-6 inline-block font-medium transition-colors">
                    &larr; Назад до панелі
                </Link>

                {/* Блок заголовка та пошуку */}
                <div className="flex flex-col md:flex-row justify-between items-start md:items-center mb-8 gap-4">
                    <div className="flex items-center gap-4">
                        <h1 className="text-3xl font-bold">Управління вчителями</h1>
                        <Link to="/teachers/new" className="bg-purple-600 hover:bg-purple-500 text-white font-bold py-2 px-4 rounded-lg shadow-lg transition-all">
                            + Додати вчителя
                        </Link>
                    </div>

                    <div className="relative w-full md:w-80">
                        <input
                            type="text"
                            placeholder="Пошук за ім'ям або email..."
                            value={searchInput}
                            onChange={(e) => setSearchInput(e.target.value)}
                            className="w-full pl-10 pr-10 py-2.5 bg-gray-800 border border-gray-700 rounded-lg text-white focus:outline-none focus:border-purple-500 focus:ring-1 focus:ring-purple-500 transition-all shadow-lg"
                        />
                        <div className="absolute left-3 top-3 text-gray-400">
                            {isLoading ? (
                                <div className="animate-spin h-5 w-5 border-2 border-purple-500 border-t-transparent rounded-full"></div>
                            ) : (
                                <svg className="h-5 w-5" xmlns="http://www.w3.org/2000/svg" fill="none" viewBox="0 0 24 24" stroke="currentColor">
                                    <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M21 21l-6-6m2-5a7 7 0 11-14 0 7 7 0 0114 0z" />
                                </svg>
                            )}
                        </div>
                        {searchInput && (
                            <button onClick={handleClearSearch} className="absolute right-3 top-2.5 p-1 text-gray-400 hover:text-white transition-colors">
                                <svg className="h-5 w-5" xmlns="http://www.w3.org/2000/svg" fill="none" viewBox="0 0 24 24" stroke="currentColor">
                                    <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M6 18L18 6M6 6l12 12" />
                                </svg>
                            </button>
                        )}
                    </div>
                </div>

                <div className="bg-gray-800 p-6 rounded-xl border border-gray-700 shadow-xl overflow-hidden">
                    <div className="flex justify-between items-center mb-4 text-sm">
                        <div className="text-gray-400">
                            {debouncedQuery ? (
                                <span>Знайдено результатів: <span className="text-purple-400 font-bold">{totalElements}</span></span>
                            ) : (
                                <span>Всього вчителів: <span className="text-purple-400 font-bold">{totalElements}</span></span>
                            )}
                        </div>
                    </div>

                    {error && <p className="text-red-400 mb-4 bg-red-400/10 p-3 rounded-lg border border-red-400/20">{error}</p>}

                    <div className="overflow-x-auto">
                        <table className="w-full text-left border-collapse">
                            <thead>
                                <tr className="border-b border-gray-700">
                                    <th className="py-3 px-4 text-gray-400 font-medium cursor-pointer hover:text-white transition-colors"
                                        onClick={() => handleSort('teacherId')}>
                                        ID <SortIcon field="teacherId" currentField={sortField} direction={sortDirection} />
                                    </th>
                                    <th className="py-3 px-4 text-gray-400 font-medium cursor-pointer hover:text-white transition-colors"
                                        onClick={() => handleSort('firstName')}>
                                        Ім'я <SortIcon field="firstName" currentField={sortField} direction={sortDirection} />
                                    </th>
                                    <th className="py-3 px-4 text-gray-400 font-medium cursor-pointer hover:text-white transition-colors"
                                        onClick={() => handleSort('lastName')}>
                                        Прізвище <SortIcon field="lastName" currentField={sortField} direction={sortDirection} />
                                    </th>
                                    <th className="py-3 px-4 text-gray-400 font-medium cursor-pointer hover:text-white transition-colors"
                                        onClick={() => handleSort('email')}>
                                        Email <SortIcon field="email" currentField={sortField} direction={sortDirection} />
                                    </th>
                                    <th className="py-3 px-4 text-gray-400 font-medium cursor-pointer hover:text-white transition-colors"
                                        onClick={() => handleSort('phoneNumber')}>
                                        Телефон <SortIcon field="phoneNumber" currentField={sortField} direction={sortDirection} />
                                    </th>
                                    <th className="py-3 px-4 text-gray-400 font-medium text-right">Дії</th>
                                </tr>
                            </thead>
                            <tbody>
                                {teachers.map((teacher) => (
                                    <tr key={teacher.teacherId} className="border-b border-gray-700/50 hover:bg-gray-700/30 transition-colors group">
                                        <td className="py-4 px-4 text-gray-500 font-mono text-sm">#{teacher.teacherId}</td>
                                        <td className="py-4 px-4 font-medium text-purple-400 group-hover:text-purple-300 transition-colors">
                                            {teacher.firstName || '—'}
                                        </td>
                                        <td className="py-4 px-4 text-gray-300">{teacher.lastName || '—'}</td>
                                        <td className="py-4 px-4 text-gray-300">{teacher.email || '—'}</td>
                                        <td className="py-4 px-4 text-gray-300">{teacher.phoneNumber || '—'}</td>
                                        <td className="py-4 px-4">
                                            <div className="flex gap-4 justify-end">
                                                <Link to={`/teachers/edit/${teacher.teacherId}`} className="text-blue-400 hover:text-blue-300 font-medium transition-colors">
                                                    Редагувати
                                                </Link>
                                                <button onClick={() => handleDelete(teacher.teacherId)} className="text-red-500 hover:text-red-400 font-medium transition-colors">
                                                    Видалити
                                                </button>
                                            </div>
                                        </td>
                                    </tr>
                                ))}
                            </tbody>
                        </table>

                        {!isLoading && teachers.length === 0 && (
                            <div className="text-center py-16">
                                <p className="text-gray-500 text-lg">Вчителі не знайдені.</p>
                            </div>
                        )}
                    </div>

                    {totalPages > 1 && (
                        <div className="flex justify-between items-center bg-gray-900/50 p-4 rounded-lg mt-6 border border-gray-700">
                            <button
                                onClick={() => setCurrentPage((prev) => prev - 1)}
                                disabled={currentPage === 0 || isLoading}
                                className="px-4 py-2 bg-gray-800 hover:bg-gray-700 disabled:opacity-30 disabled:cursor-not-allowed rounded-md transition-all text-sm font-medium"
                            >
                                &larr; Назад
                            </button>
                            <span className="text-gray-400 text-sm">
                                Сторінка {currentPage + 1} з {totalPages}
                            </span>
                            <button
                                onClick={() => setCurrentPage((prev) => prev + 1)}
                                disabled={currentPage >= totalPages - 1 || isLoading}
                                className="px-4 py-2 bg-gray-800 hover:bg-gray-700 disabled:opacity-30 disabled:cursor-not-allowed rounded-md transition-all text-sm font-medium"
                            >
                                Вперед &rarr;
                            </button>
                        </div>
                    )}
                </div>
            </div>
        </div>
    );
}

export default TeachersPage;
