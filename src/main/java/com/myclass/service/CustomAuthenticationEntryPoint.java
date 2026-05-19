package com.myclass.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.myclass.util.Util;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Component
@RequiredArgsConstructor
public class CustomAuthenticationEntryPoint implements AuthenticationEntryPoint {

    private final ObjectMapper objectMapper;

    @Override
    public void commence(HttpServletRequest request, HttpServletResponse response, AuthenticationException authException) throws IOException, ServletException {
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        response.setContentType("application/json");
//        AuthenticationErrorResponse error = new AuthenticationErrorResponse("401","");

        objectMapper.writeValue(response.getOutputStream(), Util.mapToGeneralResponse(null,"UNAUTHENTICATED","Invalid username or password!"));
    }
}

