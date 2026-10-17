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
  email?: string;
  phoneNumber?: string;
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

export interface CourseModuleSummary {
  moduleId: number;
  title: string;
  description: string;
  orderIndex: number;
  elementsCount: number;
}

export interface ModuleElementHeader {
  id: number;
  type: 'MATERIAL' | 'ASSIGNMENT';
  title: string;
  orderIndex: number;
  itemType?: 'LECTURE' | 'PDF' | 'LINK' | 'VIDEO';
  maxPoints?: number;
  dueDate?: string;
  submissionStatus?: string;
}

export interface MaterialElementDetail {
  id: number;
  title: string;
  orderIndex: number;
  itemType: string;
  contentPath?: string;
  textBody?: string;
  downloadUrl?: string;
}

export interface AssignmentElementDetail {
  id: number;
  title: string;
  orderIndex: number;
  maxPoints: number;
  dueDate: string;
  submitted: boolean;
  submissionFileUrl?: string;
  submittedAt?: string;
}
