package com.hypergrid.lms.config;

import com.hypergrid.lms.security.JwtAuthenticationFilter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
@EnableMethodSecurity(prePostEnabled = true)
//it enablees @preauthorize for role based access on methods
@Configuration
public class SecurityConfig {
//     What is this file for?
//
//    This file tells Spring Security:
//
//    allow /api/user/register and /api/user/login without authentication....
//
//    protect all other APIs
//
//    attach our JwtAuthenticationFilter to the filter chain
//
//    disable CSRF (because we use JWT)
//
//    configure stateless session

    private final JwtAuthenticationFilter jwtFilter;

    public SecurityConfig(JwtAuthenticationFilter jwtFilter) {
        this.jwtFilter = jwtFilter;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {

        http
                .csrf(csrf -> csrf.disable())   // Disable CSRF for JWT
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/api/user/register", "/api/user/login").permitAll() // public APIs
                        .requestMatchers("api/admin/**").hasRole("ADMIN") // admin only
                        .requestMatchers("/api/trainer/**").hasAnyRole("TRAINER","ADMIN")// admin and trainer only
                        .requestMatchers("/api/student/**").hasAnyRole("STUDENT","TRAINER","ADMIN")// all roles allowed
                        .anyRequest().authenticated()  // all others require token
                )
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS));

        // Add our custom JWT filter BEFORE UsernamePasswordAuthenticationFilter
        http.addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }
}
