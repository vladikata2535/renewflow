package com.vdobrev.renewflow.auth;

import com.vdobrev.renewflow.common.ErrorCode;
import com.vdobrev.renewflow.common.ProblemResponseWriter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import org.springframework.http.HttpHeaders;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;

@Component
class ProblemAuthenticationEntryPoint implements AuthenticationEntryPoint {

    private final ProblemResponseWriter problemResponseWriter;

    ProblemAuthenticationEntryPoint(ProblemResponseWriter problemResponseWriter) {
        this.problemResponseWriter = problemResponseWriter;
    }

    @Override
    public void commence(HttpServletRequest request, HttpServletResponse response, AuthenticationException exception)
            throws IOException {
        response.setHeader(HttpHeaders.WWW_AUTHENTICATE, "Bearer");
        if (exception instanceof OAuth2AuthenticationException) {
            problemResponseWriter.write(request, response, ErrorCode.INVALID_TOKEN,
                    "The access token is invalid or has expired");
        } else {
            problemResponseWriter.write(request, response, ErrorCode.UNAUTHORIZED, "Authentication is required");
        }
    }
}
