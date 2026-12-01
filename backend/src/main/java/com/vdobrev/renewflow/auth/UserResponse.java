package com.vdobrev.renewflow.auth;

record UserResponse(String username, String fullName, Role role) {

    static UserResponse from(AppUser user) {
        return new UserResponse(user.getUsername(), user.getFullName(), user.getRole());
    }
}
