package com.pipoprojects.Petlms.service;

import com.pipoprojects.Petlms.entity.UserAccount;
import com.pipoprojects.Petlms.repository.StudentRepository;
import com.pipoprojects.Petlms.repository.UserAccountRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;

public class UserAccountService {

    UserAccountRepository userAccountRepository;
    StudentRepository studentRepository;

    public UserAccountService() {

    }

    @Autowired
    public UserAccountService(UserAccountRepository userAccountRepository, StudentRepository studentRepository) {
        this.userAccountRepository = userAccountRepository;
        this.studentRepository = studentRepository;
    }

    public UserAccount findByEmail(String email) {
        return userAccountRepository.findByEmail(email).orElseThrow(() -> new EntityNotFoundException("Користувача з таким email не знайдено"));

    }



}
