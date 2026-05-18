package com.pipoprojects.Petlms.service;

import com.pipoprojects.Petlms.dto.teacher.TeacherDto;
import com.pipoprojects.Petlms.dto.teacher.TeacherRegistrationDto;
import com.pipoprojects.Petlms.dto.teacher.TeacherUpdateDto;
import com.pipoprojects.Petlms.entity.Teacher;
import com.pipoprojects.Petlms.entity.UserAccount;
import com.pipoprojects.Petlms.mapper.TeacherMapper;
import com.pipoprojects.Petlms.repository.TeacherRepository;
import com.pipoprojects.Petlms.repository.UserAccountRepository;
import com.pipoprojects.Petlms.role.Role;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;


@Service
public class TeacherService {

    private final TeacherRepository teacherRepository;
    private final UserAccountRepository userAccountRepository;
    private final PasswordEncoder passwordEncoder;
    private final TeacherMapper teacherMapper;

    public TeacherService(TeacherRepository teacherRepository, UserAccountRepository userAccountRepository, PasswordEncoder passwordEncoder, TeacherMapper teacherMapper) {
        this.teacherRepository = teacherRepository;
        this.userAccountRepository = userAccountRepository;
        this.passwordEncoder = passwordEncoder;
        this.teacherMapper = teacherMapper;
    }

    @Transactional
    public void registerNewTeacher(TeacherRegistrationDto dto) {
        if (userAccountRepository.findByEmail(dto.getEmail()).isPresent()) {
            throw new IllegalStateException("Користувач з таким email вже існує!");
        }

        UserAccount newUserAccount = new UserAccount(
                dto.getEmail(),
                passwordEncoder.encode(dto.getPassword()),
                Role.ROLE_TEACHER);
        var newSavedUserAccount = userAccountRepository.save(newUserAccount);

        Teacher newTeacher = new Teacher(
                dto.getFirstName(),
                dto.getLastName(),
                dto.getPhoneNumber(),
                newSavedUserAccount);

        teacherRepository.save(newTeacher);
    }

    public Page<TeacherDto> getAllTeachers(Pageable pageable, String searchQuery) {

        if(searchQuery == null || searchQuery.trim().isEmpty()) {
            return teacherRepository.findAll(pageable)
                    .map(teacherMapper::toDto);
        }
        else {
            return teacherRepository.searchTeachers(searchQuery, pageable)
                    .map(teacherMapper::toDto);
        }

    }

    public TeacherDto getTeacherByEmail(String email){
        return teacherMapper.toDto(teacherRepository.findByUserAccount_Email(email).orElseThrow(
                () -> new EntityNotFoundException("Вчитель з таким email не знайдено")
        ));
    }

    public TeacherDto getTeacherById(int id) {
        Teacher teacher = teacherRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Вчитель з ID " + id + " не знайдений"));
        return teacherMapper.toDto(teacher);
    }

    @Transactional
    public void update(TeacherUpdateDto dto) {
        Teacher existingTeacher = teacherRepository.findById(dto.getId())
                .orElseThrow(() -> new EntityNotFoundException("Вчитель не знайдений"));

        UserAccount account = existingTeacher.getUserAccount();

        if (dto.getEmail() != null && !account.getEmail().equals(dto.getEmail())) {
            if (userAccountRepository.findByEmail(dto.getEmail()).isPresent()) {
                throw new IllegalStateException("Цей email вже зайнятий іншим користувачем");
            }
            account.setEmail(dto.getEmail());
        }

        if (dto.getFirstName() != null && !dto.getFirstName().isBlank()) {
            existingTeacher.setFirstName(dto.getFirstName());
        }

        if (dto.getLastName() != null && !dto.getLastName().isBlank()) {
            existingTeacher.setLastName(dto.getLastName());
        }

        if (dto.getPhoneNumber() != null && !dto.getPhoneNumber().isBlank()) {
            existingTeacher.setPhoneNumber(dto.getPhoneNumber());
        }

        if (dto.getPassword() != null && !dto.getPassword().isBlank()) {
            account.setPassword(passwordEncoder.encode(dto.getPassword()));
        }
    }

    @Transactional
    public void deleteById(int id) {
        teacherRepository.deleteById(id);
    }
}
