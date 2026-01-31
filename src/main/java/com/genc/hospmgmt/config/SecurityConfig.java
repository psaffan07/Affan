package com.genc.hospmgmt.config;

import com.genc.hospmgmt.service.CustomUserDetailsService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    private final CustomUserDetailsService customUserDetailsService;

    public SecurityConfig(CustomUserDetailsService customUserDetailsService) {
        this.customUserDetailsService = customUserDetailsService;
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public DaoAuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider authProvider = new DaoAuthenticationProvider();
        authProvider.setUserDetailsService(customUserDetailsService);
        authProvider.setPasswordEncoder(passwordEncoder());
        return authProvider;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            .authorizeHttpRequests(authorize -> authorize
                // Allow error page and assets so they don't loop back to login
                .requestMatchers("/","/landingpage", "/login", "/signup", "/css/**", "/js/**", "/fonts/**", "/images/**" , "/check-availability", "/error-unauthorized").permitAll()
                .requestMatchers("/admin/**").hasRole("ADMIN")
                .requestMatchers("/patient/dashboard", "/appointment/book", "/my-bills","/news-details","/news-details2").hasRole("PATIENT")
                .requestMatchers("/doctor/dashboard", "/appointment/review").hasRole("DOCTOR")
                .anyRequest().authenticated()
            )
            .formLogin(form -> form
                .loginPage("/login")
                .loginProcessingUrl("/authenticate")
                .usernameParameter("email")
                .passwordParameter("password")
                .successHandler(customAuthenticationSuccessHandler())
                .permitAll()
            )
            // --- ADDED EXCEPTION HANDLING ---
            .exceptionHandling(exception -> exception
                // 1. Redirect to errorhandling.html when NOT logged in (401)
                .authenticationEntryPoint((request, response, authException) -> {
                    response.sendRedirect("/error-unauthorized");
                })
                // 2. Redirect to errorhandling.html when role is WRONG (403)
                .accessDeniedHandler((request, response, accessDeniedException) -> {
                    response.sendRedirect("/error-unauthorized");
                })
            )
            // --------------------------------
            .logout(logout -> logout
                .logoutUrl("/logout")
                .logoutSuccessUrl("/landingpage")
                .permitAll()
            );

        return http.build();
    }

    @Bean
    public AuthenticationSuccessHandler customAuthenticationSuccessHandler() {
        return (request, response, authentication) -> {
            String submittedRole = request.getParameter("userRole");

            boolean isPatient = authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_PATIENT"));
            boolean isDoctor = authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_DOCTOR"));
            boolean isAdmin = authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));

            String targetUrl;

            if (isPatient && "patient".equalsIgnoreCase(submittedRole)) {
                targetUrl = "/patient/dashboard";
            } else if (isDoctor && "doctor".equalsIgnoreCase(submittedRole)) {
                targetUrl = "/doctor/dashboard";
            } else if (isAdmin && "admin".equalsIgnoreCase(submittedRole)) {
                targetUrl = "/admin/dashboard";
            } else {
                SecurityContextHolder.clearContext();
                targetUrl = "/landingpage";
            }
            response.sendRedirect(targetUrl);
        };
    }
}