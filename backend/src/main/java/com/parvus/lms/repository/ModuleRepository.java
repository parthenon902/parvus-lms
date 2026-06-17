package com.parvus.lms.repository;

import com.parvus.lms.entity.ModuleElement;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ModuleRepository extends JpaRepository<Long, ModuleElement> {

    List<ModuleElement> findByModuleIdOrderByOrderIndexAsc(Long moduleId);
}
