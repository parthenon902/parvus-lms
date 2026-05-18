package com.pipoprojects.Petlms.service;

import com.pipoprojects.Petlms.dto.enrollment.EnrollmentDto;
import com.pipoprojects.Petlms.dto.enrollment.EnrollmentRegistrationDto;
import com.pipoprojects.Petlms.dto.enrollment.EnrollmentUpdateDto;
import com.pipoprojects.Petlms.entity.Enrollment;
import com.pipoprojects.Petlms.mapper.EnrollmentMapper;
import com.pipoprojects.Petlms.repository.CourseRepository;
import com.pipoprojects.Petlms.repository.EnrollmentRepository;
import com.pipoprojects.Petlms.repository.StudentRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.AllArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.data.domain.Pageable;

import java.util.List;

@AllArgsConstructor
@Service
public class EnrollmentService {

    private final StudentRepository studentRepository;
    private final EnrollmentRepository enrollmentRepository;
    private final CourseRepository courseRepository;
    private final EnrollmentMapper enrollmentMapper;

    @Transactional
    public void registerNewEnrollment(EnrollmentRegistrationDto enrollmentDto) {

        var student = studentRepository.findById(enrollmentDto.getStudentId())
                .orElseThrow(() -> new EntityNotFoundException("Student with id " + enrollmentDto.getStudentId() + " not found"));

        var course = courseRepository.findById(enrollmentDto.getCourseId())
                .orElseThrow(() -> new EntityNotFoundException("Course with id " + enrollmentDto.getCourseId() + " not found"));

        if (enrollmentRepository.existsByStudentAndCourse(student, course)) {
            throw new IllegalStateException("Student is already enrolled in this course.");
        }

        Enrollment enrollment = new Enrollment();
        enrollment.setCourse(course);
        enrollment.setStudent(student);

        enrollmentRepository.save(enrollment);
    }

    @Transactional
    public void update(EnrollmentUpdateDto enrollmentUpdateDto) {
        Enrollment enrollment = enrollmentRepository.findById(enrollmentUpdateDto.getEnrollmentId()).orElseThrow(
                () -> new EntityNotFoundException("Запис не знайдено")
        );

        if (enrollmentUpdateDto.getCourseId() != 0) {
            enrollment.setCourse(courseRepository.findById(enrollmentUpdateDto.getCourseId()).orElseThrow(
                    () -> new EntityNotFoundException("Курс не знайдено"))
            );
        }
        if (enrollmentUpdateDto.getStudentId() != 0) {
            enrollment.setStudent(studentRepository.findById(enrollmentUpdateDto.getStudentId()).orElseThrow(
                    () -> new EntityNotFoundException("Студента не знайдено"))
            );
        }

    }

    @Transactional
    public void deleteById(int id) {
        enrollmentRepository.deleteById(id);
    }

    public Page<EnrollmentDto> getAllEnrollments(Pageable pageable) {
        return enrollmentRepository.findAll(pageable).map(enrollmentMapper::ToDto);
    }

    public Page<EnrollmentDto> getAllByStudentId(int id, Pageable pageable) {

        return enrollmentRepository.getStudentEnrollmentsById(id, pageable).map(enrollmentMapper::ToDto);
    }

    public List<EnrollmentDto> getAllByStudentEmail(String email) {
       return enrollmentRepository.findAllByStudent_UserAccount_Email(email).stream()
               .map(enrollmentMapper::ToDto)
               .toList();
    }

    public List<EnrollmentDto> getTeacherEnrollmentsByEmail(String email) {
        return enrollmentRepository.getEnrollmentsByTeacherEmail(email).stream()
                .map(enrollmentMapper::ToDto)
                .toList();
    }

    public Page<EnrollmentDto> getEnrollmentsByTeacherEmailAndCourseId(String email, int courseId, Pageable pageable) {
        return enrollmentRepository.getByTeacherEmailAndCourseId(email, courseId, pageable).map(enrollmentMapper::ToDto);
    }
}
