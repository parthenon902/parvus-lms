import React, { useEffect, useState, useMemo } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import api from '../api/axios';
import type { Course } from '../types';

const AdminCoursesPage: React.FC = () => {
  const [courses, setCourses] = useState<Course[]>([]);
  const [teachers, setTeachers] = useState<Record<number, string>>({});
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);
  const [searchTerm, setSearchTerm] = useState('');
  const navigate = useNavigate();

  useEffect(() => {
    const fetchCourses = async () => {
      try {
        const response = await api.get('/admin/courses/selector');
        const coursesData = response.data.content || response.data;

        if (Array.isArray(coursesData)) {
          setCourses(coursesData);
          // Завантажуємо імена вчителів для всіх курсів
          fetchTeacherNames(coursesData);
        } else {
          setError('Отримано некоректні дані від сервера.');
        }
      } catch (err) {
        setError('Не вдалося завантажити список курсів.');
        console.error('Fetch error:', err);
      } finally {
        setLoading(false);
      }
    };

    fetchCourses();
  }, []);

  const fetchTeacherNames = async (coursesData: Course[]) => {
    const uniqueTeacherIds = Array.from(new Set(coursesData.map(c => c.teacherId).filter(id => id != null)));

    for (const id of uniqueTeacherIds) {
      if (id) {
        try {
          const res = await api.get(`/teachers/${id}`);
          const teacher = res.data;
          const displayName = teacher.fullName || teacher.name || `${teacher.firstName || ''} ${teacher.lastName || ''}`.trim() || `Вчитель #${id}`;
          setTeachers(prev => ({ ...prev, [id]: displayName }));
        } catch (err) {
          console.error(`Error fetching teacher ${id}:`, err);
          setTeachers(prev => ({ ...prev, [id]: `ID: ${id} (Помилка)` }));
        }
      }
    }
  };

  const handleDelete = async (courseId: number) => {
    if (!window.confirm('Ви впевнені, що хочете видалити цей курс?')) return;

    try {
      await api.delete(`/admin/courses/${courseId}`);
      setCourses(courses.filter(c => c.courseId !== courseId));
    } catch (err) {
      alert('Помилка при видаленні курсу.');
      console.error('Delete error:', err);
    }
  };

  const filteredCourses = useMemo(() => {
    const term = searchTerm.toLowerCase();
    return courses.filter(course => {
      const teacherName = teachers[course.teacherId]?.toLowerCase() || '';
      return (
        course.courseId.toString().includes(term) ||
        course.courseName.toLowerCase().includes(term) ||
        course.teacherId?.toString().includes(term) ||
        teacherName.includes(term)
      );
    });
  }, [courses, teachers, searchTerm]);

  if (loading) return (
    <div className="min-h-screen bg-gray-900 text-white flex items-center justify-center">
      <div className="text-xl animate-pulse">Завантаження даних...</div>
    </div>
  );

  return (
    <div className="min-h-screen bg-gray-900 text-white p-8 font-sans">
      <div className="max-w-7xl mx-auto">
        <div className="flex justify-between items-center mb-8">
          <div>
            <Link to="/dashboard" className="text-gray-400 hover:text-white transition-colors mb-2 inline-block">
              &larr; Назад до панелі
            </Link>
            <h1 className="text-4xl font-extrabold text-white tracking-tight">Управління курсами</h1>
          </div>
          <Link
            to="/courses/new"
            className="bg-emerald-600 hover:bg-emerald-500 text-white px-6 py-3 rounded-xl font-bold transition-all shadow-lg shadow-emerald-900/20"
          >
            + Створити курс
          </Link>
        </div>

        {/* Пошук */}
        <div className="mb-8 relative">
          <input
            type="text"
            placeholder="Пошук за назвою, ID курсу, ID або ім'ям вчителя..."
            className="w-full bg-gray-800 border border-gray-700 rounded-2xl px-6 py-4 text-lg focus:outline-none focus:ring-2 focus:ring-emerald-500/50 transition-all"
            value={searchTerm}
            onChange={(e) => setSearchTerm(e.target.value)}
          />
          <div className="absolute right-4 top-1/2 -translate-y-1/2 text-gray-500 text-2xl">🔍</div>
        </div>

        {error && (
          <div className="bg-red-500/10 border border-red-500/50 text-red-500 p-4 rounded-xl mb-8">
            {error}
          </div>
        )}

        <div className="bg-gray-800 rounded-2xl border border-gray-700 overflow-hidden shadow-2xl">
          <div className="overflow-x-auto">
            <table className="w-full text-left border-collapse">
              <thead>
                <tr className="bg-gray-750 border-b border-gray-700">
                  <th className="p-5 text-gray-400 font-semibold uppercase text-xs tracking-wider">ID Курсу</th>
                  <th className="p-5 text-gray-400 font-semibold uppercase text-xs tracking-wider">Назва</th>
                  <th className="p-5 text-gray-400 font-semibold uppercase text-xs tracking-wider">Вчитель (ID)</th>
                  <th className="p-5 text-gray-400 font-semibold uppercase text-xs tracking-wider">Ім'я Вчителя</th>
                  <th className="p-5 text-gray-400 font-semibold uppercase text-xs tracking-wider text-right">Дії</th>
                </tr>
              </thead>
              <tbody className="divide-y divide-gray-700">
                {filteredCourses.map((course) => (
                  <tr key={course.courseId} className="hover:bg-gray-700/50 transition-colors group">
                    <td className="p-5 font-mono text-emerald-500">#{course.courseId}</td>
                    <td className="p-5">
                      <Link 
                        to={`/admin/courses/${course.courseId}`}
                        className="font-bold text-white hover:text-emerald-400 transition-colors"
                      >
                        {course.courseName}
                      </Link>
                    </td>
                    <td className="p-5 text-gray-400">{course.teacherId || '—'}</td>
                    <td className="p-5">
                      {course.teacherId ? (
                        <span className={teachers[course.teacherId] ? 'text-purple-400' : 'text-gray-600 animate-pulse'}>
                          {teachers[course.teacherId] || 'Завантаження...'}
                        </span>
                      ) : (
                        <span className="text-gray-600 italic">Не призначений</span>
                      )}
                    </td>
                    <td className="p-5 text-right space-x-3">
                      <button
                        onClick={() => navigate(`/admin/courses/edit/${course.courseId}`)}
                        className="text-blue-400 hover:text-blue-300 font-medium transition-colors"
                      >
                        Редагувати
                      </button>
                      <button
                        onClick={() => handleDelete(course.courseId)}
                        className="text-red-500 hover:text-red-400 font-medium transition-colors"
                      >
                        Видалити
                      </button>
                    </td>
                  </tr>
                ))}
                {filteredCourses.length === 0 && (
                  <tr>
                    <td colSpan={5} className="p-10 text-center text-gray-500 italic">
                      Курси не знайдені за вашим запитом.
                    </td>
                  </tr>
                )}
              </tbody>
            </table>
          </div>
        </div>
      </div>
    </div>
  );
};

export default AdminCoursesPage;
