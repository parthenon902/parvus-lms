package com.pipoprojects.Petlms.repository;

import com.pipoprojects.Petlms.entity.Student;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface StudentRepository extends JpaRepository<Student, Integer> {

    @EntityGraph(attributePaths = {"userAccount"})
    Optional<Student> findByUserAccount_Email(String email);

    @Query("SELECT s FROM Student s " +
            "LEFT JOIN FETCH s.userAccount " +
            "LEFT JOIN FETCH s.enrollments e " +
            "LEFT JOIN FETCH e.grades " +
            "WHERE s.userAccount.email = :email")
    Optional<Student> findByEmailWithEverything(@Param("email") String email);

    @EntityGraph(attributePaths = {"userAccount"})
    @Query("SELECT s FROM Student s WHERE " +
            "LOWER(s.firstName) LIKE LOWER(CONCAT('%', :query, '%')) OR " +
            "LOWER(s.lastName) LIKE LOWER(CONCAT('%', :query, '%')) OR " +
            "LOWER(s.userAccount.email) LIKE LOWER(CONCAT('%', :query, '%'))")
    Page<Student> searchStudents(@Param("query") String query, Pageable pageable);

    // Исправленный запрос!
    @EntityGraph(attributePaths = {"userAccount"})
    @Query("SELECT e.student FROM Enrollment e WHERE e.course.courseId = :courseId")
    Page<Student> getClassmates(@Param("courseId") int courseId, Pageable pageable);
}
