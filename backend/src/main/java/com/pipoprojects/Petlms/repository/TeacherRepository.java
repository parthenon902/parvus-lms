package com.pipoprojects.Petlms.repository;

import com.pipoprojects.Petlms.entity.Teacher;
import com.pipoprojects.Petlms.entity.UserAccount;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface TeacherRepository extends JpaRepository<Teacher, Integer> {
    Optional<Teacher> findByUserAccount(UserAccount userAccount);
    Optional<Teacher> findByUserAccount_Email(String email);

    // Удален isCourseOwner, так как это логика CourseRepository

    @Query("SELECT t FROM Teacher t WHERE " +
            "LOWER(t.firstName) LIKE LOWER(CONCAT('%', :query, '%')) OR " +
            "LOWER(t.lastName) LIKE LOWER(CONCAT('%', :query, '%')) OR " +
            "CAST(t.teacherId AS string) LIKE CONCAT('%', :query, '%')")
    Page<Teacher> searchTeachers(@Param("query")  String query, Pageable pageable);

}
