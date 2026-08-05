ALTER TABLE submission
ADD CONSTRAINT uq_student_assignment UNIQUE (student_id, assignment_id);
