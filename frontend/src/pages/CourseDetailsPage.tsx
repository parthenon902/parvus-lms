import React, { useEffect, useState, useCallback } from 'react';
import { useParams, Link, useNavigate } from 'react-router-dom';
import api from '../api/axios';
import type { CourseDetails, Grade, Classmate, Teacher, StudentStatistics } from '../types';

const CourseDetailsPage: React.FC = () => {
  const { id } = useParams<{ id: string }>();
  const navigate = useNavigate();

  const [role, setRole] = useState<'STUDENT' | 'TEACHER' | 'ADMIN' | null>(null);
  const [course, setCourse] = useState<CourseDetails | null>(null);
  const [teacher, setTeacher] = useState<Teacher | null>(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  // Стан для студента
  const [myGrades, setMyGrades] = useState<Grade[]>([]);
  const [studentStats, setStudentStats] = useState<StudentStatistics | null>(null);
  const [classmates, setClassmates] = useState<Classmate[]>([]);
  const [gradesPage, setGradesPage] = useState(0);
  const [totalGradesPages, setTotalGradesPages] = useState(0);

  // Стан для Вчителя/Адміна
  const [selectedStudent, setSelectedStudent] = useState<Classmate | null>(null);
  const [studentGrades, setStudentGrades] = useState<Grade[]>([]);
  const [showGradeModal, setShowGradeModal] = useState(false);
  const [newGrade, setNewGrade] = useState({ description: '', score: 100 });
  const [submittingGrade, setSubmittingGrade] = useState(false);
  const [activeTab, setActiveTab] = useState<'stream' | 'grades' | 'people'>('stream');

  // Стан для запису студента (Адмін)
  const [showEnrollModal, setShowEnrollModal] = useState(false);
  const [availableStudents, setAvailableStudents] = useState<any[]>([]);
  const [enrollSearch, setEnrollSearch] = useState('');
  const [isSearchingStudents, setIsSearchingStudents] = useState(false);
  const [enrollmentLoading, setEnrollmentLoading] = useState<number | null>(null);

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
      const rolesArray = Array.isArray(roles) ? roles : [roles];

      if (rolesArray.some(r => r === 'ROLE_TEACHER' || r === 'TEACHER')) setRole('TEACHER');
      else if (rolesArray.some(r => r === 'ROLE_STUDENT' || r === 'STUDENT')) setRole('STUDENT');
      else if (rolesArray.some(r => r === 'ROLE_ADMIN' || r === 'ADMIN')) setRole('ADMIN');
    } catch (e) {
      console.error("Error parsing token", e);
      navigate('/');
    }
  }, [navigate]);

  const fetchData = useCallback(async () => {
    if (!id || !role) return;
    setLoading(true);
    try {
      // 1. Отримуємо загальну інформацію про курс
      const courseRes = await api.get<CourseDetails>(`/courses/${id}`);
      setCourse(courseRes.data);

      // 2. Намагаємося отримати інформацію про вчителя
      if (courseRes.data.teacherId) {
        try {
          const teacherRes = await api.get<Teacher>(`/teachers/${courseRes.data.teacherId}`);
          setTeacher(teacherRes.data);
        } catch (e) {
          console.error("Error fetching teacher", e);
        }
      }

      // 3. Отримуємо список студентів (classmates) - доступно всім для перегляду, але для адміна/вчителя це список для управління
      try {
        const classmatesRes = await api.get<Classmate[] | { content: Classmate[] }>(`/courses/${id}/classmates`);
        const classmatesData = classmatesRes.data;
        setClassmates(Array.isArray(classmatesData) ? classmatesData : (classmatesData?.content || []));
      } catch (e) {
        console.error("Error fetching classmates", e);
      }

      if (role === 'STUDENT') {
        // 4. Отримуємо оцінки студента (API: /courses/{id}/my/grades) з пагінацією
        try {
          const gradesRes = await api.get<any>(`/courses/${id}/my/grades?page=${gradesPage}&size=10`);
          const gradesData = gradesRes.data;
          if (Array.isArray(gradesData)) {
            setMyGrades(gradesData);
            setTotalGradesPages(1);
          } else {
            setMyGrades(gradesData.content || []);
            setTotalGradesPages(gradesData.totalPages || 1);
          }
        } catch (e) {
          console.error("Error fetching grades", e);
        }

        // 5. Отримуємо статистику студента (API: /courses/{id}/my/statistics)
        try {
          const statsRes = await api.get<StudentStatistics>(`/courses/${id}/my/statistics`);
          setStudentStats(statsRes.data);
        } catch (e) {
          console.error("Error fetching statistics", e);
        }
      }
    } catch (err) {
      setError('Не вдалося завантажити дані курсу.');
      console.error(err);
    } finally {
      setLoading(false);
    }
  }, [id, role, gradesPage]);

  const fetchStudentGrades = async (student: Classmate) => {
    setSelectedStudent(student);
    setShowGradeModal(true);
    try {
      const res = await api.get(`/courses/${id}/classmates/${student.studentId}/grades`);
      setStudentGrades(Array.isArray(res.data) ? res.data : (res.data.content || []));
    } catch (e) {
      console.error("Error fetching student grades", e);
      setStudentGrades([]);
    }
  };

  const handleAddGrade = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!selectedStudent || !id) return;
    setSubmittingGrade(true);
    try {
      await api.post(`/courses/${id}/classmates/${selectedStudent.studentId}/grades`, {
        studentId: selectedStudent.studentId,
        courseId: Number(id),
        description: newGrade.description,
        value: newGrade.score
      });
      // Оновлюємо список оцінок
      const res = await api.get(`/courses/${id}/classmates/${selectedStudent.studentId}/grades`);
      setStudentGrades(Array.isArray(res.data) ? res.data : (res.data.content || []));
      setNewGrade({ description: '', score: 100 });
    } catch (e) {
      console.error("Error adding grade", e);
      alert("Не вдалося виставити оцінку");
    } finally {
      setSubmittingGrade(false);
    }
  };

  const handleEnrollStudent = async (studentId: number) => {
    if (!id) return;
    setEnrollmentLoading(studentId);
    try {
      await api.post(`/courses/${id}/enrollments`, {
        studentId: studentId,
        courseId: Number(id)
      });
      // Оновлюємо список учасників
      const classmatesRes = await api.get<Classmate[] | { content: Classmate[] }>(`/courses/${id}/classmates`);
      const classmatesData = classmatesRes.data;
      setClassmates(Array.isArray(classmatesData) ? classmatesData : (classmatesData?.content || []));
    } catch (e: any) {
      console.error("Error enrolling student", e);
      alert(e.response?.data?.message || "Не вдалося записати студента на курс");
    } finally {
      setEnrollmentLoading(null);
    }
  };

  useEffect(() => {
    if (showEnrollModal) {
      const searchStudents = async () => {
        setIsSearchingStudents(true);
        try {
          const res = await api.get('/students', {
            params: { search: enrollSearch, size: 5 }
          });
          setAvailableStudents(res.data.content || []);
        } catch (e) {
          console.error("Error searching students", e);
        } finally {
          setIsSearchingStudents(false);
        }
      };

      const timer = setTimeout(searchStudents, 300);
      return () => clearTimeout(timer);
    }
  }, [enrollSearch, showEnrollModal]);

  useEffect(() => {
    extractRole();
  }, [extractRole]);

  useEffect(() => {
    if (role) {
      fetchData();
    }
  }, [role, fetchData]);

  if (loading) return (
    <div className="min-h-screen bg-gray-900 text-white flex items-center justify-center">
      <div className="animate-spin rounded-full h-12 w-12 border-t-2 border-b-2 border-emerald-500"></div>
    </div>
  );
  
  if (error) return <div className="min-h-screen bg-gray-900 text-red-500 p-8">{error}</div>;
  if (!course) return <div className="min-h-screen bg-gray-900 text-white p-8">Курс не знайдено.</div>;

  return (
    <div className="min-h-screen bg-gray-900 text-white p-4 md:p-8">
      <div className="max-w-[1400px] mx-auto">
        <Link 
          to={role === 'ADMIN' ? "/admin/courses" : "/enrollments"} 
          className="text-emerald-400 hover:text-emerald-300 mb-6 inline-block"
        >
          &larr; {role === 'ADMIN' ? 'До управління курсами' : 'До моїх курсів'}
        </Link>

        {/* Шапка курсу */}
        <div className="bg-gray-800 p-8 rounded-3xl border border-gray-700 mb-6 shadow-2xl relative overflow-hidden">
          <div className="absolute top-0 right-0 p-6 opacity-10 text-9xl">📚</div>
          <div className="relative z-10">
            <h1 className="text-5xl font-black mb-4 tracking-tight">{course.courseName}</h1>
            <p className="text-xl text-gray-400 max-w-3xl leading-relaxed">{course.description}</p>
          </div>
        </div>

        {/* Навігаційна панель (Таби) */}
        <div className="flex bg-gray-900/30 p-1 rounded-2xl border border-gray-800 mb-8 backdrop-blur-sm w-fit">
          {[
            { id: 'stream', label: 'Стрічка', icon: '🎞️' },
            { id: 'grades', label: role === 'STUDENT' ? 'Мої оцінки' : 'Журнал', icon: '📊' },
            { id: 'people', label: 'Учасники', icon: '👥' },
          ].map((tab) => (
            <button
              key={tab.id}
              onClick={() => setActiveTab(tab.id as any)}
              className={`flex items-center gap-2 px-6 py-2.5 rounded-xl font-bold transition-all ${
                activeTab === tab.id 
                  ? 'bg-emerald-600 text-white shadow-lg' 
                  : 'text-gray-500 hover:text-gray-300 hover:bg-gray-800/50'
              }`}
            >
              <span>{tab.icon}</span>
              {tab.label}
            </button>
          ))}
        </div>

        {/* Контент вкладок */}
        <div className="min-h-[400px]">
          {activeTab === 'stream' && (
            <div className="grid grid-cols-1 lg:grid-cols-4 gap-8 animate-in fade-in slide-in-from-bottom-4 duration-500">
              {/* Основна частина стрічки */}
              <div className="lg:col-span-3 space-y-6">
                <div className="bg-gray-800 rounded-3xl border border-gray-700 overflow-hidden shadow-xl">
                  <div className="p-5 border-b border-gray-700 bg-gray-800/50 flex justify-between items-center">
                    <h2 className="text-xl font-bold flex items-center gap-3">
                      <span className="text-blue-500 text-xl">🎞️</span>
                      Стрічка курса
                    </h2>
                    <span className="px-3 py-1 bg-gray-900 rounded-full text-xs text-gray-500 border border-gray-700">0 модулів</span>
                  </div>
                  <div className="p-24 text-center">
                    <div className="w-20 h-20 bg-gray-900 rounded-2xl flex items-center justify-center text-3xl mx-auto mb-4 border border-gray-700">
                      🏗️
                    </div>
                    <h3 className="text-xl font-bold mb-2">Стрічка порожня</h3>
                    <p className="text-sm text-gray-500 max-w-xs mx-auto">
                      Наразі тут немає нових публікацій або матеріалів.
                    </p>
                  </div>
                </div>
              </div>

              {/* Сайдбар стрічки */}
              <div className="space-y-6">
                <div className="bg-gray-800 p-6 rounded-3xl border border-gray-700 shadow-xl">
                  <p className="text-[10px] text-gray-500 uppercase font-black tracking-[0.2em] mb-4">Викладач</p>
                  <div className="flex items-center gap-4">
                    <div className="w-12 h-12 rounded-xl bg-emerald-500/10 flex items-center justify-center text-2xl border border-emerald-500/20">
                      👨‍🏫
                    </div>
                    <div className="min-w-0">
                      <p className="font-bold text-emerald-400 text-sm truncate">
                        {teacher ? (teacher.fullName || `${teacher.firstName || ''} ${teacher.lastName || ''}`.trim() || `Викладач #${teacher.teacherId}`) : 'Завантаження...'}
                      </p>
                      <p className="text-[10px] text-gray-500 mt-0.5">Основний викладач</p>
                    </div>
                  </div>
                </div>
                
                <div className="bg-gray-800 p-6 rounded-3xl border border-gray-700 shadow-xl">
                  <p className="text-[10px] text-gray-500 uppercase font-black tracking-[0.2em] mb-4">Статистика</p>
                  <div className="space-y-3">
                    <div className="flex justify-between text-xs">
                      <span className="text-gray-500">Учасників</span>
                      <span className="text-white font-bold">{classmates.length}</span>
                    </div>
                    <div className="flex justify-between text-xs">
                      <span className="text-gray-500">Модулів</span>
                      <span className="text-white font-bold">0</span>
                    </div>
                  </div>
                </div>
              </div>
            </div>
          )}

          {activeTab === 'grades' && (
            <div className={`${role === 'STUDENT' ? 'max-w-[1400px]' : 'max-w-[1400px]'} mx-auto animate-in fade-in slide-in-from-bottom-4 duration-500`}>
              {role === 'STUDENT' ? (
                <div className="grid grid-cols-1 lg:grid-cols-4 gap-8">
                  {/* Основна частина: Список оцінок */}
                  <div className="lg:col-span-3">
                    <div className="bg-gray-800 rounded-3xl border border-gray-700 overflow-hidden shadow-xl">
                      <div className="p-5 border-b border-gray-700 bg-gray-800/50 flex justify-between items-center">
                        <h2 className="text-xl font-bold flex items-center gap-3">
                          <span className="bg-emerald-500/20 p-2 rounded-lg text-emerald-500 text-lg">📊</span>
                          Мої оцінки
                        </h2>
                        <div className="text-xs text-gray-400">
                          Всього в журналі: <span className="text-emerald-400 font-bold">{myGrades.length}</span>
                        </div>
                      </div>
                      <div className="p-4">
                        {myGrades.length === 0 ? (
                          <div className="text-center py-12">
                            <p className="text-gray-500 italic">Оцінок поки немає.</p>
                          </div>
                        ) : (
                          <div className="space-y-2">
                            {myGrades.map((grade) => (
                              <div key={grade.gradeId} className="bg-gray-900/40 p-4 rounded-2xl border border-gray-700/50 flex justify-between items-center hover:bg-gray-700/20 transition-all group">
                                <div className="flex-1">
                                  <h4 className="font-bold text-gray-200 text-base mb-1 group-hover:text-white transition-colors">
                                    {grade.description || 'Робота по курсу'}
                                  </h4>
                                  <p className="text-xs text-gray-600 font-mono flex items-center gap-2">
                                    <span className="w-1.5 h-1.5 rounded-full bg-gray-700"></span>
                                    {new Date(grade.dateOfGiven).toLocaleDateString('uk-UA', { day: 'numeric', month: 'long', year: 'numeric' })}
                                  </p>
                                </div>
                                <div className={`text-xl font-black w-12 h-12 rounded-xl flex items-center justify-center shadow-lg transform group-hover:scale-110 transition-all ${
                                  grade.score >= 90 ? 'bg-emerald-500/10 text-emerald-500 border border-emerald-500/20' : 
                                  grade.score >= 70 ? 'bg-yellow-500/10 text-yellow-500 border border-yellow-500/20' : 'bg-red-500/10 text-red-500 border border-red-500/20'
                                }`}>
                                  {grade.score}
                                </div>
                              </div>
                            ))}
                          </div>
                        )}
                      </div>
                      
                      {/* Пагінація */}
                      {totalGradesPages > 1 && (
                        <div className="p-4 border-t border-gray-700 bg-gray-800/30 flex justify-center items-center gap-4">
                          <button
                            disabled={gradesPage === 0}
                            onClick={() => setGradesPage(prev => prev - 1)}
                            className="px-4 py-2 rounded-xl bg-gray-900 border border-gray-700 text-gray-400 hover:text-white hover:border-emerald-500 disabled:opacity-30 disabled:hover:border-gray-700 transition-all font-bold text-sm"
                          >
                            &larr; Назад
                          </button>
                          <span className="text-sm font-bold text-gray-500">
                            Сторінка <span className="text-emerald-500">{gradesPage + 1}</span> з {totalGradesPages}
                          </span>
                          <button
                            disabled={gradesPage >= totalGradesPages - 1}
                            onClick={() => setGradesPage(prev => prev + 1)}
                            className="px-4 py-2 rounded-xl bg-gray-900 border border-gray-700 text-gray-400 hover:text-white hover:border-emerald-500 disabled:opacity-30 disabled:hover:border-gray-700 transition-all font-bold text-sm"
                          >
                            Вперед &rarr;
                          </button>
                        </div>
                      )}
                    </div>
                  </div>

                  {/* Сайдбар: Статистика */}
                  <div className="space-y-6">
                    {studentStats && (
                      <div className="bg-gray-800 p-6 rounded-3xl border border-gray-700 shadow-xl overflow-hidden relative">
                        <div className="absolute top-0 right-0 p-4 opacity-5 text-6xl">📈</div>
                        <p className="text-[10px] text-gray-500 uppercase font-black tracking-[0.2em] mb-6 flex items-center gap-2">
                          <span className="w-6 h-px bg-gray-700"></span>
                          Статистика успішності
                        </p>
                        
                        <div className="space-y-6">
                          <div className="flex flex-col items-center p-6 bg-gray-900/50 rounded-2xl border border-gray-700/50 relative group">
                            <p className="text-[9px] text-gray-500 uppercase font-bold mb-2">Середній бал</p>
                            <p className="text-5xl font-black text-emerald-400 drop-shadow-[0_0_15px_rgba(52,211,153,0.3)]">
                              {studentStats.studentAverageGrade !== null ? studentStats.studentAverageGrade.toFixed(1) : '—'}
                            </p>
                            <div className="absolute bottom-0 left-0 w-full h-1 bg-emerald-500 scale-x-0 group-hover:scale-x-100 transition-transform duration-500 rounded-b-2xl"></div>
                          </div>

                          <div className="flex flex-col items-center p-6 bg-gray-900/50 rounded-2xl border border-gray-700/50 relative group">
                            <p className="text-[9px] text-gray-500 uppercase font-bold mb-2">Отримано оцінок</p>
                            <p className="text-5xl font-black text-blue-400 drop-shadow-[0_0_15px_rgba(96,165,250,0.3)]">
                              {studentStats.totalGradesInCourse}
                            </p>
                            <div className="absolute bottom-0 left-0 w-full h-1 bg-blue-500 scale-x-0 group-hover:scale-x-100 transition-transform duration-500 rounded-b-2xl"></div>
                          </div>
                        </div>

                        <div className="mt-8 pt-6 border-t border-gray-700/50">
                          <p className="text-[9px] text-gray-600 leading-relaxed text-center italic">
                            Статистика оновлюється автоматично після виставлення нових оцінок викладачем.
                          </p>
                        </div>
                      </div>
                    )}
                  </div>
                </div>
              ) : (
                <div className="grid grid-cols-1 lg:grid-cols-3 gap-6">
                  {/* Журнал (Список студентів) */}
                  <div className="lg:col-span-2 bg-gray-800 rounded-3xl border border-gray-700 overflow-hidden shadow-xl">
                    <div className="p-5 border-b border-gray-700 bg-gray-800/50 flex justify-between items-center">
                      <h2 className="text-xl font-bold flex items-center gap-3">
                        <span className="bg-emerald-500/20 p-2 rounded-lg text-emerald-500 text-lg">📊</span>
                        Журнал
                      </h2>
                    </div>
                    <div className="p-6">
                      <div className="grid grid-cols-1 md:grid-cols-2 gap-3">
                        {classmates.map((student) => (
                          <div 
                            key={student.studentId} 
                            onClick={() => fetchStudentGrades(student)}
                            className="bg-gray-900/50 p-3 rounded-xl border border-gray-700/50 flex items-center gap-3 hover:border-emerald-500/50 hover:bg-gray-700/30 transition-all cursor-pointer group"
                          >
                            <div className="w-10 h-10 rounded-lg bg-gray-800 flex items-center justify-center text-emerald-500 font-bold border border-gray-700 group-hover:scale-105 transition-transform">
                              {student.firstName[0]}{student.lastName[0]}
                            </div>
                            <div className="flex-1 min-w-0">
                              <p className="font-bold text-gray-300 text-xs truncate">
                                {student.firstName} {student.lastName}
                              </p>
                              <p className="text-[9px] text-gray-600">ID: #{student.studentId}</p>
                            </div>
                            <div className="text-gray-700 group-hover:text-emerald-500 transition-colors text-xs">
                              📊
                            </div>
                          </div>
                        ))}
                      </div>
                    </div>
                  </div>

                  {/* Статистика (Placeholder) */}
                  <div className="bg-gray-800 rounded-3xl border border-gray-700 overflow-hidden shadow-xl h-fit">
                    <div className="p-5 border-b border-gray-700 bg-gray-800/50">
                      <h2 className="text-xl font-bold flex items-center gap-3">
                        <span className="bg-blue-500/20 p-2 rounded-lg text-blue-500 text-lg">📈</span>
                        Статистика
                      </h2>
                    </div>
                    <div className="p-12 text-center">
                      <div className="w-16 h-16 bg-gray-900 rounded-2xl flex items-center justify-center text-2xl mx-auto mb-4 border border-gray-700 text-gray-500 animate-pulse">
                        ⚙️
                      </div>
                      <h3 className="text-lg font-bold text-gray-300 mb-2">В розробці</h3>
                      <p className="text-xs text-gray-500 leading-relaxed">
                        Детальна аналітика успішності та активності студентів з'явиться незабаром.
                      </p>
                    </div>
                  </div>
                </div>
              )}
            </div>
          )}

          {activeTab === 'people' && (
            <div className="max-w-[1400px] mx-auto animate-in fade-in slide-in-from-bottom-4 duration-500">
               <div className="bg-gray-800 rounded-3xl border border-gray-700 overflow-hidden shadow-xl">
                  <div className="p-5 border-b border-gray-700 bg-gray-800/50 flex justify-between items-center">
                    <h2 className="text-xl font-bold flex items-center gap-3">
                      <span className="bg-blue-500/20 p-2 rounded-lg text-blue-500 text-lg">👥</span>
                      Учасники
                    </h2>
                    <div className="flex items-center gap-4">
                      <div className="text-xs text-gray-400">
                        Всього: <span className="text-blue-400 font-bold">{classmates.length}</span>
                      </div>
                      {role === 'ADMIN' && (
                        <button 
                          onClick={() => setShowEnrollModal(true)}
                          className="bg-emerald-600 hover:bg-emerald-500 text-white px-4 py-2 rounded-xl text-sm font-bold transition-all flex items-center gap-2 shadow-lg shadow-emerald-900/20"
                        >
                          <span className="text-lg">+</span> Додати учня
                        </button>
                      )}
                    </div>
                  </div>
                  
                  <div className="p-6">
                    <div className="mb-12">
                      <p className="text-xs text-gray-500 uppercase font-black tracking-[0.3em] mb-6 flex items-center gap-2">
                        <span className="w-8 h-px bg-gray-700"></span>
                        Викладач
                      </p>
                      <div className="flex items-center gap-6 p-6 rounded-3xl bg-emerald-500/5 border border-emerald-500/10 shadow-lg group hover:bg-emerald-500/10 transition-all duration-300">
                        <div className="w-16 h-16 rounded-2xl bg-emerald-500/20 flex items-center justify-center text-3xl border border-emerald-500/20 group-hover:scale-110 transition-transform">
                          👨‍🏫
                        </div>
                        <div className="flex-1">
                          <p className="text-2xl font-black text-emerald-400 mb-1">
                            {teacher ? (teacher.fullName || `${teacher.firstName || ''} ${teacher.lastName || ''}`.trim() || `Викладач #${teacher.teacherId}`) : 'Завантаження...'}
                          </p>
                          <div className="flex flex-wrap gap-4 mt-2">
                             <p className="text-sm text-gray-400 flex items-center gap-2">
                               <span className="text-emerald-500/50">📧</span> {teacher?.email || 'email не вказано'}
                             </p>
                             {teacher?.phoneNumber && (
                               <p className="text-sm text-gray-400 flex items-center gap-2">
                                 <span className="text-emerald-500/50">📞</span> {teacher.phoneNumber}
                               </p>
                             )}
                          </div>
                        </div>
                      </div>
                    </div>

                    <p className="text-[10px] text-gray-500 uppercase font-black tracking-[0.3em] mb-4 flex items-center gap-2">
                      <span className="w-6 h-px bg-gray-700"></span>
                      Студенти
                    </p>
                    <div className="space-y-1">
                      {classmates.map((student) => (
                        <div key={student.studentId} className="group flex items-center gap-4 p-2 rounded-xl hover:bg-gray-700/30 transition-all duration-200 border border-transparent hover:border-gray-700/50">
                          {/* Маленька аватарка */}
                          <div className="w-8 h-8 rounded-lg bg-gray-800 flex items-center justify-center text-[11px] font-black border border-gray-700 text-emerald-500 group-hover:bg-emerald-500/10 transition-colors flex-shrink-0">
                            {student.firstName[0]}{student.lastName[0]}
                          </div>
                          
                          {/* ПІБ та ID */}
                          <div className="flex-1 min-w-0 flex items-center gap-3">
                            <p className="text-sm font-bold text-gray-300 group-hover:text-white transition-colors truncate">
                              {student.firstName} {student.lastName}
                            </p>
                            <span className="text-[9px] text-gray-600 font-mono bg-gray-900/50 px-1.5 py-0.5 rounded border border-gray-800/50">
                              ID: {student.studentId}
                            </span>
                          </div>
                          
                          {/* Контакти - компактно в рядок */}
                          <div className="hidden md:flex items-center gap-6 text-[11px] text-gray-500 mr-4">
                            {student.email && (
                              <div className="flex items-center gap-1.5 min-w-[150px]">
                                <span className="opacity-40">📧</span>
                                <span className="truncate">{student.email}</span>
                              </div>
                            )}
                            {student.phoneNumber && (
                              <div className="flex items-center gap-1.5 min-w-[120px]">
                                <span className="opacity-40">📞</span>
                                <span>{student.phoneNumber}</span>
                              </div>
                            )}
                          </div>
                          
                          {/* Кнопки дій - з'являються при наведенні */}
                          {(role === 'ADMIN' || role === 'TEACHER') && (
                            <div className="flex items-center gap-2 opacity-0 group-hover:opacity-100 transition-opacity">
                               <button 
                                 onClick={() => fetchStudentGrades(student)}
                                 title="Журнал оцінок"
                                 className="p-1.5 rounded-lg hover:bg-emerald-500/20 text-emerald-500 transition-colors"
                               >
                                 📊
                               </button>
                               {role === 'ADMIN' && (
                                 <Link 
                                   to={`/students/edit/${student.studentId}`}
                                   title="Редагувати"
                                   className="p-1.5 rounded-lg hover:bg-gray-700 text-gray-400 hover:text-white transition-colors"
                                 >
                                   ✏️
                                 </Link>
                               )}
                            </div>
                          )}
                        </div>
                      ))}
                    </div>
                  </div>
               </div>
            </div>
          )}
        </div>

        {/* Модальне вікно управління оцінками */}
        {showGradeModal && selectedStudent && (
          <div className="fixed inset-0 z-[100] flex items-center justify-center p-4">
            <div className="absolute inset-0 bg-black/80 backdrop-blur-sm" onClick={() => setShowGradeModal(false)}></div>
            <div className="relative bg-gray-800 border border-gray-700 w-full max-w-2xl rounded-3xl shadow-2xl overflow-hidden flex flex-col max-h-[90vh]">
              {/* Шапка модалки */}
              <div className="p-6 border-b border-gray-700 flex justify-between items-center bg-gray-800/50">
                <div>
                  <h3 className="text-xl font-bold text-white">{selectedStudent.firstName} {selectedStudent.lastName}</h3>
                  <p className="text-xs text-emerald-500 font-mono">Управління оцінками • ID: #{selectedStudent.studentId}</p>
                </div>
                <button onClick={() => setShowGradeModal(false)} className="text-gray-500 hover:text-white text-2xl transition-colors">
                  &times;
                </button>
              </div>

              {/* Контент модалки */}
              <div className="p-6 overflow-y-auto flex-1 space-y-8">
                {/* Форма додавання оцінки */}
                <div className="bg-gray-900/50 p-6 rounded-2xl border border-gray-700">
                  <h4 className="text-sm font-bold text-gray-400 uppercase tracking-widest mb-4">Виставити нову оцінку</h4>
                  <form onSubmit={handleAddGrade} className="space-y-4">
                    <div className="grid grid-cols-1 md:grid-cols-4 gap-4">
                      <div className="md:col-span-2">
                        <input
                          required
                          type="text"
                          placeholder="Опис (наприклад, Тест 1)"
                          className="w-full bg-gray-800 border border-gray-700 rounded-xl px-4 py-2 text-white focus:outline-none focus:border-emerald-500"
                          value={newGrade.description}
                          onChange={(e) => setNewGrade({ ...newGrade, description: e.target.value })}
                        />
                      </div>
                      <div>
                        <input
                          type="number"
                          min="1"
                          max="100"
                          required
                          className="w-full bg-gray-800 border border-gray-700 rounded-xl px-4 py-2 text-white focus:outline-none focus:border-emerald-500"
                          value={newGrade.score}
                          onChange={(e) => setNewGrade({ ...newGrade, score: Number(e.target.value) })}
                        />
                      </div>
                      <button
                        type="submit"
                        disabled={submittingGrade}
                        className="bg-emerald-600 hover:bg-emerald-500 disabled:opacity-50 text-white font-bold rounded-xl px-4 py-2 transition-all"
                      >
                        {submittingGrade ? '...' : 'ОК'}
                      </button>
                    </div>
                  </form>
                </div>

                {/* Список поточних оцінок */}
                <div>
                  <h4 className="text-sm font-bold text-gray-400 uppercase tracking-widest mb-4">Історія оцінок</h4>
                  {studentGrades.length === 0 ? (
                    <p className="text-gray-600 italic text-center py-4 text-sm">Оцінок поки немає.</p>
                  ) : (
                    <div className="space-y-3">
                      {studentGrades.map((grade) => (
                        <div key={grade.gradeId} className="flex justify-between items-center p-4 bg-gray-900/30 border border-gray-700/50 rounded-xl">
                          <div>
                            <p className="font-bold text-gray-200">{grade.description}</p>
                            <p className="text-[10px] text-gray-500 font-mono">
                              {new Date(grade.dateOfGiven).toLocaleDateString('uk-UA')}
                            </p>
                          </div>
                          <div className={`text-xl font-black ${
                            grade.score >= 90 ? 'text-emerald-500' : 
                            grade.score >= 70 ? 'text-yellow-500' : 'text-red-500'
                          }`}>
                            {grade.score}
                          </div>
                        </div>
                      ))}
                    </div>
                  )}
                </div>
              </div>
            </div>
          </div>
        )}

        {/* Модальне вікно запису студента на курс (Адмін) */}
        {showEnrollModal && (
          <div className="fixed inset-0 z-[100] flex items-center justify-center p-4">
            <div className="absolute inset-0 bg-black/80 backdrop-blur-sm" onClick={() => setShowEnrollModal(false)}></div>
            <div className="relative bg-gray-800 border border-gray-700 w-full max-w-xl rounded-3xl shadow-2xl overflow-hidden flex flex-col max-h-[90vh]">
              <div className="p-6 border-b border-gray-700 flex justify-between items-center bg-gray-800/50">
                <div>
                  <h3 className="text-xl font-bold text-white">Додати учня до курсу</h3>
                  <p className="text-xs text-emerald-500 font-mono">Виберіть студента для запису</p>
                </div>
                <button onClick={() => setShowEnrollModal(false)} className="text-gray-500 hover:text-white text-2xl transition-colors">
                  &times;
                </button>
              </div>

              <div className="p-6 space-y-4">
                <div className="relative">
                  <input
                    type="text"
                    placeholder="Пошук за ім'ям або email..."
                    className="w-full bg-gray-900 border border-gray-700 rounded-xl px-4 py-3 text-white focus:outline-none focus:border-emerald-500 pl-10"
                    value={enrollSearch}
                    onChange={(e) => setEnrollSearch(e.target.value)}
                  />
                  <span className="absolute left-4 top-3.5 opacity-40">🔍</span>
                  {isSearchingStudents && (
                    <div className="absolute right-4 top-3.5">
                      <div className="animate-spin h-5 w-5 border-2 border-emerald-500 border-t-transparent rounded-full"></div>
                    </div>
                  )}
                </div>

                <div className="space-y-2 max-h-[400px] overflow-y-auto pr-2">
                  {availableStudents.length === 0 ? (
                    <p className="text-center py-8 text-gray-500 italic text-sm">
                      {enrollSearch ? 'Нічого не знайдено' : 'Почніть вводити ім\'я для пошуку'}
                    </p>
                  ) : (
                    availableStudents.map((student) => {
                      const sId = student.studentId || student.id;
                      const isEnrolled = classmates.some(c => c.studentId === sId);
                      
                      return (
                        <div key={sId} className="flex justify-between items-center p-4 bg-gray-900/30 border border-gray-700/50 rounded-2xl hover:bg-gray-700/20 transition-all">
                          <div>
                            <p className="font-bold text-gray-200 text-sm">{student.firstName} {student.lastName}</p>
                            <p className="text-[10px] text-gray-500">{student.email}</p>
                          </div>
                          <button
                            disabled={isEnrolled || enrollmentLoading === sId}
                            onClick={() => handleEnrollStudent(sId)}
                            className={`px-4 py-1.5 rounded-lg text-xs font-bold transition-all ${
                              isEnrolled 
                                ? 'bg-gray-800 text-gray-600 border border-gray-700 cursor-not-allowed'
                                : 'bg-emerald-600 hover:bg-emerald-500 text-white shadow-lg'
                            }`}
                          >
                            {enrollmentLoading === sId ? '...' : isEnrolled ? 'Вже записаний' : 'Додати'}
                          </button>
                        </div>
                      );
                    })
                  )}
                </div>
              </div>
            </div>
          </div>
        )}
      </div>
    </div>
  );
};

export default CourseDetailsPage;
