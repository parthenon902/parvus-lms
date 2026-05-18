package com.pipoprojects.Petlms.service;

import com.pipoprojects.Petlms.dto.student.ClassmatesDto;
import com.pipoprojects.Petlms.dto.student.StudentDto;
import com.pipoprojects.Petlms.dto.student.StudentRegistrationDto;
import com.pipoprojects.Petlms.dto.student.StudentUpdateDto;
import com.pipoprojects.Petlms.entity.Student;
import com.pipoprojects.Petlms.entity.UserAccount;
import com.pipoprojects.Petlms.mapper.StudentMapper;
import com.pipoprojects.Petlms.repository.StudentRepository;
import com.pipoprojects.Petlms.repository.UserAccountRepository;
import com.pipoprojects.Petlms.role.Role;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;


@Service
@RequiredArgsConstructor
public class StudentService {

    private final StudentRepository studentRepository;
    private final UserAccountRepository userAccountRepository;
    private final PasswordEncoder passwordEncoder;
    private final StudentMapper studentMapper;

    public StudentDto getStudentById(int id){
        Student student = studentRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Студент з ID " + id + " не знайдений"));
        return studentMapper.toDto(student);
    }

    public Page<StudentDto> getAllStudents(String searchQuery, Pageable pageable) {
        Page<Student> studentPage;

        if (searchQuery == null || searchQuery.trim().isEmpty()) {
            studentPage = studentRepository.findAll(pageable);
        } else {
            studentPage = studentRepository.searchStudents(searchQuery, pageable);
        }

        return studentPage.map(studentMapper::toDto);
    }

    @Transactional
    public void create(StudentRegistrationDto dto) {
        if(userAccountRepository.findByEmail(dto.getEmail()).isPresent()) {
            throw new IllegalStateException("Цей email вже використовується");
        }

        UserAccount newUserAccount = new UserAccount();
        newUserAccount.setEmail(dto.getEmail());
        newUserAccount.setPassword(passwordEncoder.encode(dto.getPassword()));
        newUserAccount.setRole(Role.ROLE_STUDENT);

        userAccountRepository.save(newUserAccount);

        Student newStudent = new Student();
        newStudent.setFirstName(dto.getFirstName());
        newStudent.setLastName(dto.getLastName());
        newStudent.setPhoneNumber(dto.getPhoneNumber());
        newStudent.setUserAccount(newUserAccount);

        studentRepository.save(newStudent);
    }

    @Transactional
    public void update(StudentUpdateDto dto) {
        Student existingStudent = studentRepository.findById(dto.getId())
                .orElseThrow(() -> new EntityNotFoundException("Студент не знайдений"));

        UserAccount account = existingStudent.getUserAccount();

        if (!account.getEmail().equals(dto.getEmail())) {
            if (userAccountRepository.findByEmail(dto.getEmail()).isPresent()) {
                throw new IllegalStateException("Цей email вже зайнятий іншим користувачем");
            }
            if(dto.getEmail() != null && !dto.getEmail().isBlank()) {
                account.setEmail(dto.getEmail());
            }
        }

        if (dto.getFirstName() != null && !dto.getFirstName().isBlank()) {
            existingStudent.setFirstName(dto.getFirstName());
        }

        if (dto.getLastName() != null && !dto.getLastName().isBlank()) {
            existingStudent.setLastName(dto.getLastName());
        }

        if (dto.getPhoneNumber() != null && !dto.getPhoneNumber().isBlank()) {
            existingStudent.setPhoneNumber(dto.getPhoneNumber());
        }

        if (dto.getPassword() != null && !dto.getPassword().isBlank()) {
            account.setPassword(passwordEncoder.encode(dto.getPassword()));
        }
    }

    @PreAuthorize("hasRole('ADMIN')")
    @Transactional
    public void deleteById(int id) {
        studentRepository.deleteById(id);
    }

    public int getStudentIdByEmail(String email) {
        Student student = studentRepository.findByUserAccount_Email(email)
                .orElseThrow(() -> new EntityNotFoundException("Студент з таким email не знайдено"));
        return student.getStudentId();
    }

    public StudentDto getStudentByEmail(String email) {
        return studentMapper.toDto(studentRepository.findByUserAccount_Email(email).orElseThrow(
                () -> new EntityNotFoundException("Студент з таким email не знайдено")));
    }

    public Page<ClassmatesDto> getClassmates(int courseId, Pageable pageable) {
        return studentRepository.getClassmates(courseId, pageable).map(studentMapper::toClassmatesDto);
    }
}
