package com.vdobrev.renewflow.auth;

public record UserLoggedInEvent(Long userId, String username) {
}
