package com.example.FoodSprint_Back.Temp_pro;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

@Component
public class SecretKeyFilter extends OncePerRequestFilter {

    @Value("${app.security.secret-key}")
    private String secretKey;
@Override
protected boolean shouldNotFilter(HttpServletRequest request) {

    String path = request.getServletPath();

    return request.getMethod().equalsIgnoreCase("OPTIONS")
            || path.equals("/api/login")
            || path.equals("/api/register");
}

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain)
            throws ServletException, IOException {

        String requestKey = request.getHeader("secretKey");

        if (requestKey == null ||
                !MessageDigest.isEqual(
                        secretKey.getBytes(StandardCharsets.UTF_8),
                        requestKey.getBytes(StandardCharsets.UTF_8))) {

            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.setContentType("application/json");
            response.getWriter().write(
                    "{\"message\":\"Invalid or missing secret key\"}"
            );
            return;
        }

        filterChain.doFilter(request, response);
    }
    
}