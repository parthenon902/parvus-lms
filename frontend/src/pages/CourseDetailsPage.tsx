import React, { useEffect, useState, useCallback } from 'react';
import { useParams, Link, useNavigate } from 'react-router-dom';
import api from '../api/axios';
import type { CourseDetails, Grade, Classmate, Teacher } from '../types';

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
  const [classmates, setClassmates] = useState<Classmate[]>([]);

  // Стан для Вчителя/Адміна
  const [selectedStudent, setSelectedStudent] = useState<Classmate | null>(null);
  const [studentGrades, setStudentGrades] = useState<Grade[]>([]);
  const [showGradeModal, setShowGradeModal] = useState(false);
  const [newGrade, setNewGrade] = useState({ description: '', score: 5 });
  const [submittingGrade, setSubmittingGrade] = useState(false);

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
        const classmatesRes = await api.get<any>(`/courses/${id}/classmates`);
        const classmatesData = classmatesRes.data;
        setClassmates(Array.isArray(classmatesData) ? classmatesData : (classmatesData?.content || []));
      } catch (e) {
        console.error("Error fetching classmates", e);
      }

      if (role === 'STUDENT') {
        // 4. Отримуємо оцінки студента (API: /courses/{id}/my/grades)
        try {
          const gradesRes = await api.get<any>(`/courses/${id}/my/grades`);
          const gradesData = gradesRes.data;
          setMyGrades(Array.isArray(gradesData) ? gradesData : (gradesData?.content || []));
        } catch (e) {
          console.error("Error fetching grades", e);
        }
      }
    } catch (err) {
      setError('Не вдалося завантажити дані курсу.');
      console.error(err);
    } finally {
      setLoading(false);
    }
  }, [id, role]);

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
      setNewGrade({ description: '', score: 5 });
    } catch (e) {
      console.error("Error adding grade", e);
      alert("Не вдалося виставити оцінку");
    } finally {
      setSubmittingGrade(false);
    }
  };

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
      <div className="max-w-5xl mx-auto">
        <Link 
          to={role === 'ADMIN' ? "/admin/courses" : "/enrollments"} 
          className="text-emerald-400 hover:text-emerald-300 mb-6 inline-block"
        >
          &larr; {role === 'ADMIN' ? 'До управління курсами' : 'До моїх курсів'}
        </Link>

        {/* Шапка курсу */}
        <div className="bg-gray-800 p-8 rounded-3xl border border-gray-700 mb-8 shadow-2xl relative overflow-hidden">
          <div className="absolute top-0 right-0 p-6 opacity-10 text-9xl">📚</div>
          <div className="relative z-10">
            <h1 className="text-4xl font-black mb-4">{course.courseName}</h1>
            <p className="text-xl text-gray-400 mb-6 max-w-2xl">{course.description}</p>
            
            <div className="flex flex-wrap gap-4">
              <div className="bg-gray-900/50 px-4 py-2 rounded-xl border border-gray-700 flex items-center gap-3">
                <span className="text-2xl">👨‍🏫</span>
                <div>
                  <p className="text-xs text-gray-500 uppercase font-bold tracking-widest">Викладач</p>
                  <p className="font-bold text-emerald-400">
                    {teacher 
                      ? (teacher.fullName || teacher.name || `${teacher.firstName || ''} ${teacher.lastName || ''}`.trim() || `Вчитель #${course.teacherId}`) 
                      : `Завантаження... (ID: ${course.teacherId})`}
                  </p>
                </div>
              </div>
            </div>
          </div>
        </div>

        {role === 'STUDENT' && (
          <div className="grid grid-cols-1 lg:grid-cols-3 gap-8">
            {/* Оцінки */}
            <div className="lg:col-span-2 space-y-8">
              <div className="bg-gray-800 rounded-3xl border border-gray-700 overflow-hidden shadow-xl">
                <div className="p-6 border-b border-gray-700 bg-gray-800/50 flex justify-between items-center">
                  <h2 className="text-2xl font-bold flex items-center gap-3">
                    <span className="bg-emerald-500/20 p-2 rounded-lg text-emerald-500 text-xl">📊</span>
                    Мої оцінки
                  </h2>
                </div>
                <div className="p-6">
                  {myGrades.length === 0 ? (
                    <div className="text-center py-12">
                      <p className="text-gray-500 italic">Оцінок з цього курсу поки немає.</p>
                    </div>
                  ) : (
                    <div className="space-y-4">
                      {myGrades.map((grade) => (
                        <div key={grade.gradeId} className="bg-gray-900/50 p-4 rounded-2xl border border-gray-700/50 flex justify-between items-center hover:border-emerald-500/30 transition-colors">
                          <div className="flex-1">
                            <h4 className="font-bold text-white text-lg">{grade.description || 'Робота по курсу'}</h4>
                            <div className="flex items-center gap-4 mt-1">
                              <span className="text-xs text-gray-500 font-mono">
                                {new Date(grade.dateOfGiven).toLocaleDateString('uk-UA', { day: 'numeric', month: 'long', year: 'numeric' })}
                              </span>
                            </div>
                          </div>
                          <div className={`text-3xl font-black w-16 h-16 rounded-2xl flex items-center justify-center shadow-inner ${
                            grade.score >= 4 ? 'bg-emerald-500/10 text-emerald-500' : 
                            grade.score >= 3 ? 'bg-yellow-500/10 text-yellow-500' : 'bg-red-500/10 text-red-500'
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

            {/* Одногрупники */}
            <div className="space-y-8">
              <div className="bg-gray-800 rounded-3xl border border-gray-700 overflow-hidden shadow-xl">
                <div className="p-6 border-b border-gray-700 bg-gray-800/50">
                  <h2 className="text-xl font-bold flex items-center gap-3">
                    <span className="bg-blue-500/20 p-2 rounded-lg text-blue-500 text-lg">👥</span>
                    Одногрупники
                  </h2>
                </div>
                <div className="p-6">
                  {classmates.length === 0 ? (
                    <p className="text-gray-500 italic text-center py-4">Список порожній.</p>
                  ) : (
                    <div className="space-y-3">
                      {classmates.map((student) => (
                        <div key={student.studentId} className="flex items-center gap-4 p-3 rounded-xl bg-gray-900/30 border border-gray-700/30">
                          <div className="w-10 h-10 rounded-full bg-gradient-to-br from-gray-700 to-gray-800 flex items-center justify-center text-sm font-bold border border-gray-600">
                            {student.firstName[0]}{student.lastName[0]}
                          </div>
                          <div>
                            <p className="font-bold text-sm text-gray-200">{student.firstName} {student.lastName}</p>
                            <p className="text-[10px] text-gray-600 font-mono">ID: #{student.studentId}</p>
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

        {(role === 'TEACHER' || role === 'ADMIN') && (
           <div className="space-y-8">
             <div className="bg-gray-800 rounded-3xl border border-gray-700 overflow-hidden shadow-xl">
               <div className="p-6 border-b border-gray-700 bg-gray-800/50 flex justify-between items-center">
                 <h2 className="text-2xl font-bold flex items-center gap-3">
                   <span className="bg-emerald-500/20 p-2 rounded-lg text-emerald-500 text-xl">👥</span>
                   Список студентів
                 </h2>
                 <div className="text-sm text-gray-400">
                   Всього студентів: <span className="text-emerald-400 font-bold">{classmates.length}</span>
                 </div>
               </div>
               <div className="p-6">
                 {classmates.length === 0 ? (
                   <div className="text-center py-12">
                     <p className="text-gray-500 italic">На цей курс поки ніхто не записаний.</p>
                   </div>
                 ) : (
                   <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-4">
                     {classmates.map((student) => (
                       <div 
                         key={student.studentId} 
                         onClick={() => fetchStudentGrades(student)}
                         className="bg-gray-900/50 p-4 rounded-2xl border border-gray-700/50 flex items-center gap-4 hover:border-emerald-500/50 hover:bg-gray-700/30 transition-all cursor-pointer group"
                       >
                         <div className="w-12 h-12 rounded-full bg-gradient-to-br from-emerald-500/20 to-blue-500/20 flex items-center justify-center text-emerald-500 font-bold border border-emerald-500/20 group-hover:scale-110 transition-transform">
                           {student.firstName[0]}{student.lastName[0]}
                         </div>
                         <div className="flex-1">
                           <p className="font-bold text-gray-200 group-hover:text-white transition-colors">
                             {student.firstName} {student.lastName}
                           </p>
                           <p className="text-xs text-gray-500 font-mono">ID: #{student.studentId}</p>
                         </div>
                         <div className="text-gray-600 group-hover:text-emerald-500 transition-colors">
                           📊
                         </div>
                       </div>
                     ))}
                   </div>
                 )}
               </div>
             </div>
           </div>
        )}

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
                        <select
                          className="w-full bg-gray-800 border border-gray-700 rounded-xl px-4 py-2 text-white focus:outline-none focus:border-emerald-500"
                          value={newGrade.score}
                          onChange={(e) => setNewGrade({ ...newGrade, score: Number(e.target.value) })}
                        >
                          {[5, 4, 3, 2, 1].map(n => (
                            <option key={n} value={n}>{n}</option>
                          ))}
                        </select>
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
                            grade.score >= 4 ? 'text-emerald-500' : 
                            grade.score >= 3 ? 'text-yellow-500' : 'text-red-500'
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
      </div>
    </div>
  );
};

export default CourseDetailsPage;
