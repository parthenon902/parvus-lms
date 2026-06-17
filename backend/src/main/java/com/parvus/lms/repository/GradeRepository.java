package com.parvus.lms.repository;

import com.parvus.lms.entity.Grade;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface GradeRepository extends JpaRepository<Grade, Integer> {

    @Query("SELECT g FROM Grade g WHERE g.enrollment.student.studentId = :studentId")
    List<Grade> getAllStudentGradesById(int studentId);

    @EntityGraph(attributePaths = {"enrollment", "enrollment.course"})
    @Query("SELECT g FROM Grade g WHERE g.enrollment.student.userAccount.email = :email")
    List<Grade> getAllStudentGradesByEmail(String email);

    @EntityGraph(attributePaths = {"enrollment", "enrollment.course"})
    @Query("SELECT g FROM Grade g WHERE g.enrollment.course.teacher.userAccount.email = :email")
    List<Grade> getAllTeacherGradesByEmail(String email);

    @EntityGraph(attributePaths = {"enrollment", "enrollment.course", "enrollment.student"})
    @Query("SELECT g FROM Grade g WHERE g.enrollment.course.courseId = :courseId AND g.enrollment.student.studentId = :studentId")
    Page<Grade> getStudentCourseGrades(@Param("courseId") int courseId,
                                       @Param("studentId") int studentId,
                                       Pageable pageable);
    
    @EntityGraph(attributePaths = {"enrollment", "enrollment.course"})
    @Query("SELECT g FROM Grade g WHERE g.enrollment.enrollmentId = :enrollmentId AND g.enrollment.student.studentId = :studentId")
    Page<Grade> getGradesByEnrollmentIdAndStudentId(@Param("enrollmentId") int enrollmentId,
                                                       @Param("studentId") int studentId,
                                                       Pageable pageable);

    @Query("SELECT AVG(g.value) FROM Grade g WHERE g.enrollment.student.studentId = :studentId AND g.enrollment.course.courseId = :courseId")
    Double getAverageGradeByStudentAndCourse(@Param("studentId") int studentId, @Param("courseId") int courseId);

    @Query("SELECT COUNT(g) FROM Grade g WHERE g.enrollment.student.studentId = :studentId AND g.enrollment.course.courseId = :courseId")
    Long countGradesByStudentAndCourse(@Param("studentId") int studentId, @Param("courseId") int courseId);

}
