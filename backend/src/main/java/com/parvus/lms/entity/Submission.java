package com.parvus.lms.entity;

import jakarta.persistence.*;

import java.time.LocalDateTime;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "submission", uniqueConstraints = {
    @UniqueConstraint(name = "uq_student_assignment", columnNames = {"student_id", "assignment_id"})
})
public class Submission {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "submission_id")
    private Long submissionId;

    @JoinColumn(name = "student_id")
    @OneToOne(fetch = FetchType.LAZY)
    private Student student;

    @JoinColumn(name = "assignment_id")
    @ManyToOne(fetch = FetchType.LAZY)
    private AssignmentElement assignment;

    @Column(name = "file_url")
    private String fileUrl;

    @Column(name = "submitted_at")
    private LocalDateTime submittedAt;
}
