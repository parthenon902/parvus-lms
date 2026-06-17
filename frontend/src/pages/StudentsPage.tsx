import { useState, useEffect, useCallback } from 'react';
import { Link } from 'react-router-dom';
import api from '../api/axios';

// 1. Змінили id на studentId в інтерфейсі, щоб збігалося з JSON від Spring
interface Student {
    id?: number;
    studentId?: number;
    firstName: string;
    lastName: string;
    phoneNumber: string;
    email: string;
}

const SortIcon = ({ field, currentField, direction }: { field: string, currentField: string, direction: 'asc' | 'desc' }) => {
    if (field !== currentField) return <span className="text-gray-600 ml-1">↕</span>;
    return direction === 'asc' ? <span className="text-emerald-400 ml-1">↑</span> : <span className="text-emerald-400 ml-1">↓</span>;
};

function StudentsPage() {
    const [students, setStudents] = useState<Student[]>([]);
    const [isLoading, setIsLoading] = useState(true);
    const [error, setError] = useState('');

    const [currentPage, setCurrentPage] = useState(0);
    const [totalPages, setTotalPages] = useState(0);
    const [totalElements, setTotalElements] = useState(0);

    const [searchInput, setSearchInput] = useState('');
    const [debouncedQuery, setDebouncedQuery] = useState('');

    // 2. Сортування за замовчуванням тепер використовує studentId
    const [sortField, setSortField] = useState<string>('studentId');
    const [sortDirection, setSortDirection] = useState<'asc' | 'desc'>('asc');

    const fetchStudents = useCallback(async () => {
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

            const response = await api.get('/students', {
                params: requestParams
            });

            setStudents(response.data.content);
            setTotalPages(response.data.totalPages);
            setTotalElements(response.data.totalElements || 0);
        } catch (err) {
            console.error('Помилка:', err);
            setError('Не вдалося завантажити список студентів.');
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
        fetchStudents();
    }, [fetchStudents]);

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

    const handleDelete = async (studentId: number) => {
        if (window.confirm('Ви впевнені, що хочете видалити цього студента?')) {
            try {
                await api.delete(`/students/${studentId}`);
                fetchStudents();
            } catch (err) {
                console.error('Помилка при видаленні:', err);
                alert('Не вдалося видалити студента.');
            }
        }
    };

    return (
        <div className="min-h-screen bg-gray-900 text-white p-8">
            <div className="max-w-6xl mx-auto">
                <Link to="/dashboard" className="text-emerald-400 hover:text-emerald-300 mb-6 inline-block font-medium">
                    &larr; Назад
                </Link>

                {/* Блок заголовка та пошуку */}
                <div className="flex flex-col md:flex-row justify-between items-start md:items-center mb-8 gap-4">
                    <div className="flex items-center gap-4">
                        <h1 className="text-3xl font-bold">Управління студентами</h1>
                        <Link to="/students/new" className="bg-emerald-500 hover:bg-emerald-600 text-white font-bold py-2 px-4 rounded-lg shadow-md transition-all">
                            + Додати студента
                        </Link>
                    </div>

                    <div className="relative w-full md:w-80">
                        <input
                            type="text"
                            placeholder="Пошук за ім'ям, прізвищем або email..."
                            value={searchInput}
                            onChange={(e) => setSearchInput(e.target.value)}
                            className="w-full pl-10 pr-10 py-2.5 bg-gray-800 border border-gray-700 rounded-lg text-white focus:outline-none focus:border-emerald-500 focus:ring-1 focus:ring-emerald-500 transition-all shadow-lg"
                        />
                        <div className="absolute left-3 top-3 text-gray-400">
                            {isLoading ? (
                                <svg className="animate-spin h-5 w-5 text-emerald-500" xmlns="http://www.w3.org/2000/svg" fill="none" viewBox="0 0 24 24">
                                    <circle className="opacity-25" cx="12" cy="12" r="10" stroke="currentColor" strokeWidth="4"></circle>
                                    <path className="opacity-75" fill="currentColor" d="M4 12a8 8 0 018-8V0C5.373 0 0 5.373 0 12h4zm2 5.291A7.962 7.962 0 014 12H0c0 3.042 1.135 5.824 3 7.938l3-2.647z"></path>
                                </svg>
                            ) : (
                                <svg className="h-5 w-5" xmlns="http://www.w3.org/2000/svg" fill="none" viewBox="0 0 24 24" stroke="currentColor">
                                    <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M21 21l-6-6m2-5a7 7 0 11-14 0 7 7 0 0114 0z" />
                                </svg>
                            )}
                        </div>
                        {searchInput && (
                            <button onClick={handleClearSearch} className="absolute right-3 top-2.5 p-1 text-gray-400 hover:text-white transition-colors" title="Очистити пошук">
                                <svg className="h-5 w-5" xmlns="http://www.w3.org/2000/svg" fill="none" viewBox="0 0 24 24" stroke="currentColor">
                                    <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M6 18L18 6M6 6l12 12" />
                                </svg>
                            </button>
                        )}
                    </div>
                </div>

                <div className="bg-gray-800 p-6 rounded-xl border border-gray-700 shadow-xl">
                    <div className="flex justify-between items-center mb-4">
                        <div className="text-gray-400">
                            {debouncedQuery ? (
                                <span>Знайдено результатів: <span className="text-emerald-400 font-bold">{totalElements}</span></span>
                            ) : (
                                <span>Всього студентів: <span className="text-emerald-400 font-bold">{totalElements}</span></span>
                            )}
                        </div>
                    </div>

                    {error && <p className="text-red-400 mb-4">{error}</p>}

                    <div>
                        {isLoading && students.length === 0 ? (
                            <div className="text-center py-16">
                                <p className="text-gray-400 text-lg">Завантаження студентів...</p>
                            </div>
                        ) : !isLoading && students.length === 0 ? (
                            <div className="text-center py-16">
                                <p className="text-gray-400 text-lg">Студенти не знайдені.</p>
                                <p className="text-gray-500">Спробуйте змінити пошуковий запит або додайте нового студента.</p>
                            </div>
                        ) : (
                            <div className="overflow-x-auto mb-6">
                                <table className="w-full text-left border-collapse">
                                    <thead>
                                        <tr className="border-b border-gray-700">
                                            {/* 3. Змінюємо поле сортування при кліку на studentId */}
                                            <th className="py-3 px-4 text-gray-400 font-medium cursor-pointer hover:text-white transition-colors"
                                                onClick={() => handleSort('studentId')}>
                                                ID <SortIcon field="studentId" currentField={sortField} direction={sortDirection} />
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
                                                onClick={() => handleSort('phoneNumber')}>
                                                Телефон <SortIcon field="phoneNumber" currentField={sortField} direction={sortDirection} />
                                            </th>
                                            <th className="py-3 px-4 text-gray-400 font-medium cursor-pointer hover:text-white transition-colors"
                                                onClick={() => handleSort('email')}>
                                                Email <SortIcon field="email" currentField={sortField} direction={sortDirection} />
                                            </th>
                                            <th className="py-3 px-4 text-gray-400 font-medium text-right">Дії</th>
                                        </tr>
                                    </thead>
                                    <tbody>
                                        {students.map((student) => {
                                            const sId = student.studentId || student.id || 0;
                                            return (
                                                <tr key={sId} className="border-b border-gray-700/50 hover:bg-gray-700/30 transition-colors">
                                                    <td className="py-4 px-4 text-gray-500 font-mono">#{sId}</td>
                                                    <td className="py-4 px-4 font-medium">{student.firstName}</td>
                                                    <td className="py-4 px-4 text-gray-300">{student.lastName}</td>
                                                    <td className="py-4 px-4 text-gray-300">{student.phoneNumber}</td>
                                                    <td className="py-4 px-4 text-gray-300">{student.email}</td>
                                                    <td className="py-4 px-4">
                                                        <div className="flex gap-4 justify-end">
                                                            <Link to={`/students/edit/${sId}`} className="text-emerald-400 hover:text-emerald-300 font-medium transition-colors">
                                                                Редагувати
                                                            </Link>
                                                            <button onClick={() => handleDelete(sId)} className="text-red-500 hover:text-red-400 font-medium transition-colors">
                                                                Видалити
                                                            </button>
                                                        </div>
                                                    </td>
                                                </tr>
                                            );
                                        })}
                                    </tbody>
                                </table>
                            </div>
                        )}

                        {totalPages > 1 && (
                            <div className="flex justify-between items-center bg-gray-900 p-4 rounded-lg mt-6">
                                <button
                                    onClick={() => setCurrentPage((prev) => prev - 1)}
                                    disabled={currentPage === 0 || isLoading}
                                    className="px-4 py-2 bg-gray-700 hover:bg-gray-600 disabled:opacity-50 disabled:cursor-not-allowed rounded-md transition-colors"
                                >
                                    &larr; Назад
                                </button>
                                <span className="text-gray-400">
                                    Сторінка {currentPage + 1} з {totalPages === 0 ? 1 : totalPages}
                                </span>
                                <button
                                    onClick={() => setCurrentPage((prev) => prev + 1)}
                                    disabled={currentPage >= totalPages - 1 || isLoading}
                                    className="px-4 py-2 bg-gray-700 hover:bg-gray-600 disabled:opacity-50 disabled:cursor-not-allowed rounded-md transition-colors"
                                >
                                    Вперед &rarr;
                                </button>
                            </div>
                        )}
                    </div>
                </div>
            </div>
        </div>
    );
}

export default StudentsPage;