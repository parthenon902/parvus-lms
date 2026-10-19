package com.parvus.lms.security;

import com.parvus.lms.entity.UserAccount;
import lombok.Getter;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.User;

import java.util.Collection;

@Getter
public class CustomUserDetails extends User {

    private final int userId;
    private final UserAccount userAccount;

    public CustomUserDetails(String username, String password, Collection<? extends GrantedAuthority> authorities, int userId, UserAccount userAccount) {
        super(username, password, authorities);
        this.userId = userId;
        this.userAccount = userAccount;
    }
}
