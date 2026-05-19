package com.parvus.lms.service;

import com.parvus.lms.dto.grade.GradeDto;
import com.parvus.lms.dto.grade.GradeRegistrationByStudentIdDto;
import com.parvus.lms.dto.grade.GradeRegistrationDto;
import com.parvus.lms.entity.Course;
import com.parvus.lms.entity.Enrollment;
import com.parvus.lms.entity.Grade;
import com.parvus.lms.entity.Teacher;
import com.parvus.lms.repository.*;
import com.parvus.lms.mapper.GradeMapper;
import jakarta.persistence.EntityNotFoundException;
import lombok.AllArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
@AllArgsConstructor
public class GradeService {

    private final GradeRepository gradeRepository;

    private final StudentRepository studentRepository;

    private final EnrollmentRepository enrollmentRepository;

    private final TeacherRepository teacherRepository;

    private final UserAccountRepository userAccountRepository;

    private final CourseRepository courseRepository;

    private GradeMapper gradeMapper;

    @Transactional
    public void registerNewGrade(GradeRegistrationDto dto, String loggedInTeacherEmail) {

        Enrollment enrollment = enrollmentRepository.findById(dto.getEnrollmentId())
                .orElseThrow(() -> new EntityNotFoundException("Enrollment with id " + dto.getEnrollmentId() + " not found"));


        Teacher loggedInTeacher = teacherRepository.findByUserAccount_Email(loggedInTeacherEmail)
                .orElseThrow(() -> new RuntimeException("Critical: Teacher not found for email from security context: " + loggedInTeacherEmail));

        Course course = enrollment.getCourse();
        Teacher courseOwnerTeacher = course.getTeacher();

        if (!loggedInTeacher.getTeacherId().equals(courseOwnerTeacher.getTeacherId())) {
            throw new AccessDeniedException("You do not have permission to add grades to this course.");
        }

        Grade newGrade = new Grade();
        newGrade.setEnrollment(enrollment);
        newGrade.setValue(dto.getValue());
        newGrade.setDescription(dto.getDescription());
        newGrade.setDateOfGiven(LocalDate.now());

        gradeRepository.save(newGrade);

    }
    @Transactional
    public void registerNewGrade(GradeRegistrationByStudentIdDto dto) {
        
        Enrollment enrollment = enrollmentRepository.getEnrollmentByStudentAndCourse(dto.getStudentId(), dto.getCourseId());
        
        if (enrollment == null) {
            throw new EntityNotFoundException("Student is not enrolled in this course");
        }
        
        Grade newGrade = new Grade();
        newGrade.setEnrollment(enrollment);
        newGrade.setValue(dto.getValue());
        newGrade.setDescription(dto.getDescription());
        newGrade.setDateOfGiven(LocalDate.now());
        
        gradeRepository.save(newGrade);
        

    }

    public List<GradeDto> getAllStudentGrades(int id){
        return convertGradeListToDtoList(gradeRepository.getAllStudentGradesById(id));
    }


    public List<GradeDto> convertGradeListToDtoList(List<Grade> grades) {

        Set<GradeDto> gradeDtoSet = new HashSet<>();
        return grades.stream()
                .map(gradeMapper::toDto)
                .toList();
    }

    public List<GradeDto> getAllStudentGradesByEmail(String email) {
        return gradeRepository.getAllStudentGradesByEmail(email).stream()
                .map(gradeMapper::toDto)
                .toList();
    }

    public List<GradeDto> getAllTeacherGradesByEmail(String email) {
        return gradeRepository.getAllTeacherGradesByEmail(email).stream()
                .map(gradeMapper::toDto)
                .toList();
    }

    public Page<GradeDto> getStudentCourseGrades(int courseId, int studentId, Pageable pageable) {
        return gradeRepository.getStudentCourseGrades(courseId, studentId, pageable).map(gradeMapper::toDto);

    }

    public Page<GradeDto> getStudentGradesByEnrollmentId(int enrollmentId, int studentId, Pageable pageable) {
        return gradeRepository.getGradesByEnrollmentIdAndStudentId(enrollmentId, studentId, pageable).map(gradeMapper::toDto);
    }

}
