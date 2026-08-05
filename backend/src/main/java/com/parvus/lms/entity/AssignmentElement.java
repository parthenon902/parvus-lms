package com.parvus.lms.entity;

import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import jakarta.persistence.OneToMany;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@DiscriminatorValue("ASSIGNMENT")
public class AssignmentElement extends ModuleElement {

    @Column(name = "max_points")
    private Integer maxPoints;

    @Column(name = "due_date")
    private LocalDateTime dueDate;

    @OneToMany(mappedBy = "assignment")
    private List<Submission> submissions = new ArrayList<>();
}
