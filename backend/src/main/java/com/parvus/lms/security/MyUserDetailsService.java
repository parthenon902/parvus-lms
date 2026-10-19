package com.parvus.lms.security;

import com.parvus.lms.entity.UserAccount;
import com.parvus.lms.repository.StudentRepository;
import com.parvus.lms.repository.TeacherRepository;
import com.parvus.lms.repository.UserAccountRepository;
import com.parvus.lms.role.Role;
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

        int profileId = -1;

        if (userAccount.getRole() == Role.ROLE_STUDENT) {

            profileId = studentRepository.findByUserAccount_Email(email)
                    .orElseThrow(() -> new UsernameNotFoundException("Студент не знайдений для email: " + email))
                    .getStudentId();
        } else if (userAccount.getRole() == Role.ROLE_TEACHER) {

            profileId = teacherRepository.findByUserAccount_Email(email)
                    .orElseThrow(() -> new UsernameNotFoundException("Вчитель не знайдений для email: " + email))
                    .getTeacherId();
        }

        return new CustomUserDetails(userAccount.getEmail(), userAccount.getPassword(), authorities, profileId, userAccount);
    }
}
