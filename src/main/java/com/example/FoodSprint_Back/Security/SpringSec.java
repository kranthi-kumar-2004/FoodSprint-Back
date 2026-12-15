package com.example.FoodSprint_Back.Security;

import com.example.FoodSprint_Back.Temp_pro.SecretKeyFilter;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import org.springframework.boot.web.servlet.FilterRegistrationBean;

import java.util.List;

@Configuration
@EnableWebSecurity
public class SpringSec {

    private final SecretKeyFilter secretKeyFilter;

    public SpringSec(SecretKeyFilter secretKeyFilter) {
        this.secretKeyFilter = secretKeyFilter;
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    // CORS CONFIGURATION
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {

        CorsConfiguration config = new CorsConfiguration();

        config.setAllowedOrigins(
                List.of("http://localhost:5173","https://foodsprint.vercel.app")
        );

        config.setAllowedMethods(
                List.of("GET", "POST", "PUT", "DELETE", "OPTIONS")
        );

        config.setAllowedHeaders(
                List.of("Content-Type", "secretKey", "username")
        );

        config.setAllowCredentials(false);

        UrlBasedCorsConfigurationSource source =
                new UrlBasedCorsConfigurationSource();

        source.registerCorsConfiguration("/api/**", config);

        return source;
    }

    // SECURITY CONFIGURATION
    @Bean
    public SecurityFilterChain security(HttpSecurity http) throws Exception {

        http
            .cors(cors -> cors.configurationSource(corsConfigurationSource()))

            .csrf(csrf -> csrf.disable())

            .authorizeHttpRequests(auth -> auth

                .requestMatchers("/api/login", "/api/register").permitAll()

                .requestMatchers("/api/restaurants/**").permitAll()

                .requestMatchers("/api/**").permitAll()

                .anyRequest().authenticated()
            )

            .addFilterBefore(
                    secretKeyFilter,
                    UsernamePasswordAuthenticationFilter.class
            );

        return http.build();
    }

    // PREVENT DUPLICATE SERVLET FILTER REGISTRATION
    @Bean
    public FilterRegistrationBean<SecretKeyFilter> secretKeyFilterRegistration(
            SecretKeyFilter filter) {

        FilterRegistrationBean<SecretKeyFilter> registration =
                new FilterRegistrationBean<>(filter);

        registration.setEnabled(false);

        return registration;
    }
}
