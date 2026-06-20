package com.parvus.lms.repository;

import com.parvus.lms.entity.ModuleElement;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ModuleRepository extends JpaRepository<ModuleElement, Long> {

    List<ModuleElement> findByModule_ModuleIdOrderByOrderIndexAsc(Long moduleId);
}
