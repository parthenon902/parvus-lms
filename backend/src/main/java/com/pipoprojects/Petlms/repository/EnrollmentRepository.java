package com.pipoprojects.Petlms.repository;

import com.pipoprojects.Petlms.entity.Course;
import com.pipoprojects.Petlms.entity.Enrollment;
import com.pipoprojects.Petlms.entity.Student;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface EnrollmentRepository extends JpaRepository<Enrollment, Integer> {
    
    // Проверка, записан ли студент на курс (используется в GradeSecurity)
    boolean existsByStudent_StudentIdAndCourse_CourseId(int studentId, int courseId);
    
    boolean existsByStudentAndCourse(Student student, Course course);
    
    List<Enrollment> findAllByStudent_StudentId(int id);

    @Query("SELECT e FROM Enrollment e WHERE e.student.studentId = :studentId")
    Page<Enrollment> getStudentEnrollmentsById(@Param("studentId") int studentId, Pageable pageable);

    @EntityGraph(attributePaths = {"course", "student"})
    List<Enrollment> findAllByStudent_UserAccount_Email(String email);

    @EntityGraph(attributePaths = {"course", "student"})
    @Query("SELECT e FROM Enrollment e WHERE e.course.teacher.userAccount.email = :email")
    List<Enrollment> getEnrollmentsByTeacherEmail(@Param("email") String email);

    @EntityGraph(attributePaths = {"course"})
    @Query("SELECT e FROM Enrollment e WHERE e.student.studentId = :studentId AND e.course.teacher.teacherId = :teacherId")
    List<Enrollment> findByStudentAndTeacher(
            @Param("studentId") int studentId,
            @Param("teacherId") int teacherId
    );

    @EntityGraph(attributePaths = {"course"})
    @Query("SELECT e FROM Enrollment e WHERE e.course.teacher.userAccount.email = :email AND e.course.courseId = :courseId")
    Page<Enrollment> getByTeacherEmailAndCourseId(
            @Param("email")String email,
            @Param("courseId") int courseId,
            Pageable pageable);
    
    @EntityGraph(attributePaths = {"course"})
    @Query("SELECT e FROM Enrollment e WHERE e.student.studentId = :studentId AND e.course.courseId = :courseId")
    Enrollment getEnrollmentByStudentAndCourse(@Param("studentId") int studentId, 
                                               @Param("courseId") int courseId);
}
