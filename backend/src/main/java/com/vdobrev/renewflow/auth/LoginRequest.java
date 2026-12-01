package com.vdobrev.renewflow.auth;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

record LoginRequest(@NotBlank @Size(max = 50) String username, @NotBlank @Size(max = 100) String password) {

    @Override
    public String toString() {
        return "LoginRequest[username=" + username + "]";
    }
}
