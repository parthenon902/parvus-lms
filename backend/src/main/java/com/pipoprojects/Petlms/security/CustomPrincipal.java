package com.pipoprojects.Petlms.security;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.security.Principal;

@Getter
@AllArgsConstructor
public class CustomPrincipal implements Principal {
    private String email;
    @Getter
    private int profileId;

    @Override
    public String getName() {
        return this.email;
    }

}
