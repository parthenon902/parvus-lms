package com.pipoprojects.Petlms.repository;

import com.pipoprojects.Petlms.entity.Course;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface CourseRepository extends JpaRepository<Course, Integer> {

    boolean existsByCourseName(String courseName);
    
    // Добавленный метод для TeacherSecurity
    boolean existsByCourseIdAndTeacher_TeacherId(int courseId, int teacherId);

    @EntityGraph(attributePaths = {"teacher"})
    @Query("SELECT c FROM Enrollment e " +
            "JOIN e.course c " +
            "WHERE e.student.studentId = :studentId")
    Page<Course> findStudentCoursesById(@Param("studentId") int studentId,
                                        Pageable pageable);
    
    @EntityGraph(attributePaths = {"teacher"})
    @Query("SELECT c FROM Course c WHERE " + 
            "LOWER(c.courseName) LIKE LOWER(CONCAT('%', :query, '%')) OR " + 
            "CAST(c.courseId AS string) LIKE CONCAT('%', :query, '%') OR " + 
            "LOWER(c.teacher.firstName) LIKE LOWER(CONCAT('%', :query, '%')) OR " +
            "LOWER(c.teacher.lastName) LIKE LOWER(CONCAT('%', :query, '%')) OR " + 
            "CAST(c.teacher.teacherId AS string) LIKE CONCAT('%', :query, '%') ")
    Page<Course> searchCourses(Pageable pageable, @Param("query") String query);

    @EntityGraph(attributePaths = {"teacher"})
    @Query("SELECT c FROM Course c WHERE c.teacher.teacherId = :teacherId")
    Page<Course> findTeacherCoursesById(@Param("teacherId") int teacherId,
                                       Pageable pageable);
    
}
