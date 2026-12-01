package com.vdobrev.renewflow.auth;

import com.vdobrev.renewflow.common.BusinessException;
import com.vdobrev.renewflow.common.ErrorCode;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

@Component
public class CurrentUser {

    private final AppUserRepository users;

    CurrentUser(AppUserRepository users) {
        this.users = users;
    }

    public String username() {
        var authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null) {
            throw new BusinessException(ErrorCode.UNAUTHORIZED, "No authenticated user");
        }
        return authentication.getName();
    }

    public AppUser user() {
        return users.findByUsername(username())
                .orElseThrow(() -> new BusinessException(ErrorCode.UNAUTHORIZED, "The user is unknown"));
    }
}
