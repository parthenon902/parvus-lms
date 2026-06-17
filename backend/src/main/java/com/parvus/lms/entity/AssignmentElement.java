package com.parvus.lms.entity;

import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import jakarta.persistence.OneToMany;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@DiscriminatorValue("ASSIGNMENT")
public final class AssignmentElement extends ModuleElement {

    @Column(name = "max_points")
    Integer maxPoints;

    @Column(name = "due_date")
    LocalDateTime dueDate;

    @OneToMany(mappedBy = "assignment")
    List<Submission> submissions = new ArrayList<>();
}
