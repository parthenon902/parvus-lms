package com.parvus.lms.repository;

import com.parvus.lms.entity.Course;
import com.parvus.lms.entity.CourseModule;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface CourseModuleRepository extends JpaRepository<CourseModule, Long> {

    List<CourseModule> findByCourse_CourseIdOrderByOrderIndexAsc(Integer courseId);

    @Query("SELECT m.course.courseId FROM CourseModule m WHERE m.moduleId = :moduleId")
    Optional<Integer> findCourseIdByModuleId(@Param("moduleId") Long moduleId);
}
