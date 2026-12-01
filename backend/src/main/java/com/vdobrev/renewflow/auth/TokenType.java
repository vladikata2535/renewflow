package com.vdobrev.renewflow.auth;

import java.util.Locale;

enum TokenType {
    ACCESS,
    REFRESH;

    static final String CLAIM = "token_type";

    String claimValue() {
        return name().toLowerCase(Locale.ROOT);
    }
}
