package com.parvus.lms.repository;

import com.parvus.lms.entity.CourseModule;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CourseModuleRepository extends JpaRepository<CourseModule, Long> {

    List<CourseModule> findByCourse_CourseIdOrderByOrderIndexAsc(Integer courseId);
}
