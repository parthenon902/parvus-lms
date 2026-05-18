package com.pipoprojects.Petlms.security;

import com.pipoprojects.Petlms.entity.UserAccount;
import com.pipoprojects.Petlms.repository.StudentRepository;
import com.pipoprojects.Petlms.repository.TeacherRepository;
import com.pipoprojects.Petlms.repository.UserAccountRepository;
import com.pipoprojects.Petlms.role.Role;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.Collections;

@Service
@RequiredArgsConstructor
public class MyUserDetailsService implements UserDetailsService {

    private final UserAccountRepository userAccountRepository;
    private final StudentRepository studentRepository;
    private final TeacherRepository teacherRepository;

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        UserAccount userAccount = userAccountRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("Користувача з email " + email + " не знайдено"));

        Collection<? extends GrantedAuthority> authorities =
                Collections.singleton(new SimpleGrantedAuthority(userAccount.getRole().name()));

        int profileId = -1; // Значение по умолчанию, если это ADMIN

        if (userAccount.getRole() == Role.ROLE_STUDENT) {
            // Находим studentId по userId (или по email)
            profileId = studentRepository.findByUserAccount_Email(email)
                    .orElseThrow(() -> new UsernameNotFoundException("Студент не знайдений для email: " + email))
                    .getStudentId();
        } else if (userAccount.getRole() == Role.ROLE_TEACHER) {
             // Находим teacherId по email
            profileId = teacherRepository.findByUserAccount_Email(email)
                    .orElseThrow(() -> new UsernameNotFoundException("Вчитель не знайдений для email: " + email))
                    .getTeacherId();
        }

        // Кладем в CustomUserDetails именно profileId (т.е. ID студента или учителя, а не userId из таблицы аккаунтов)
        return new CustomUserDetails(userAccount.getEmail(), userAccount.getPassword(), authorities, profileId);
    }
}
