export interface StudentProfile {
  id: number;
  firstName: string;
  lastName: string;
  email?: string;
  phoneNumber?: string;
}

export interface Classmate {
  studentId: number;
  firstName: string;
  lastName: string;
}

export interface Grade {
  gradeId: number;
  courseName?: string;
  description: string;
  dateOfGiven: string;
  score: number;
}

export interface Teacher {
  teacherId: number;
  name?: string;
  firstName?: string;
  lastName?: string;
  fullName?: string;
  email?: string;
  phoneNumber?: string;
}

export interface Course {
  courseId: number;
  courseName: string;
  description: string;
  teacherId: number;
}

export interface Enrollment {
  enrollmentId: number;
  studentId: number;
  studentFullName: string;
  courseId: number;
  courseName: string;
}

export interface CourseDetails extends Course {
  enrollments?: Enrollment[];
}

export interface StudentStatistics {
  studentAverageGrade: number | null;
  totalGradesInCourse: number;
}
