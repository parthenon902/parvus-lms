import './App.css';
import { BrowserRouter, Routes, Route } from 'react-router-dom';
import LoginPage from './pages/LoginPage';
import DashboardPage from './pages/DashboardPage';
import StudentsPage from './pages/StudentsPage';
import AddStudentPage from './pages/AddStudentPage';
import EditStudentPage from './pages/EditStudentPage';
import CoursesPage from './pages/CoursesPage';
import EnrollmentsPage from './pages/EnrollmentsPage';
import AdminCoursesPage from './pages/AdminCoursesPage';
import CourseDetailsPage from './pages/CourseDetailsPage';
import AddCoursePage from './pages/AddCoursePage';
import EditCoursePage from './pages/EditCoursePage';
import TeachersPage from './pages/TeachersPage';
import AddTeacherPage from './pages/AddTeacherPage';
import EditTeacherPage from './pages/EditTeacherPage';
import HomePage from './pages/HomePage';
import ProfilePage from './pages/ProfilePage';
import EnrollStudentToCoursePage from './pages/EnrollStudentToCoursePage';

function App() {
  return (
    <BrowserRouter>
      <Routes>
        <Route path="/" element={<LoginPage />} />
        <Route path="/home" element={<HomePage />} />
        <Route path="/profile" element={<ProfilePage />} />
        <Route path="/dashboard" element={<DashboardPage />} />

        {/* Студенти */}
        <Route path="/students" element={<StudentsPage />} />
        <Route path="/students/new" element={<AddStudentPage />} />
        <Route path="/students/edit/:id" element={<EditStudentPage />} />
        
        {/* Вчителі */}
        <Route path="/teachers" element={<TeachersPage />} />
        <Route path="/teachers/new" element={<AddTeacherPage />} />
        <Route path="/teachers/edit/:id" element={<EditTeacherPage />} />
        
        {/* Курси */}
        <Route path="/courses" element={<CoursesPage />} />
        <Route path="/courses/:id" element={<CourseDetailsPage />} />
        <Route path="/course/:id" element={<CourseDetailsPage />} />
        <Route path="/courses/new" element={<AddCoursePage />} />
        <Route path="/enrollments" element={<EnrollmentsPage />} />
        
        {/* Адмінські маршрути для управління курсами */}
        <Route path="/admin/courses" element={<AdminCoursesPage />} />
        <Route path="/admin/courses/:id" element={<CourseDetailsPage />} />
        <Route path="/admin/courses/:id/enroll" element={<EnrollStudentToCoursePage />} />
        <Route path="/admin/courses/edit/:id" element={<EditCoursePage />} />
      </Routes>
    </BrowserRouter>
  );
}

export default App;
