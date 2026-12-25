package com.example.blog.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http)
            throws Exception {

        http.authorizeHttpRequests(auth -> auth

                        // Public login and registration
                        .requestMatchers(
                                "/login",
                                "/register",
                                "/error",
                                "/access-denied"
                        ).permitAll()

                        // Post creation and editing require authentication
                        .requestMatchers(
                                HttpMethod.GET,
                                "/posts/new",
                                "/posts/*/edit"
                        ).authenticated()

                        // Comment editing requires authentication
                        .requestMatchers(
                                HttpMethod.GET,
                                "/posts/comments/*/edit"
                        ).authenticated()

                        // Post creation, editing and deletion
                        .requestMatchers(
                                HttpMethod.POST,
                                "/posts",
                                "/posts/*/edit",
                                "/posts/*/delete"
                        ).hasAnyRole("AUTHOR", "ADMIN")

                        // Comment editing and deletion
                        .requestMatchers(
                                HttpMethod.POST,
                                "/posts/comments/*/edit",
                                "/posts/comments/*/delete"
                        ).authenticated()

                        // Public post reading
                        .requestMatchers(
                                HttpMethod.GET,
                                "/",
                                "/posts",
                                "/posts/**"
                        ).permitAll()

                        // Public comment creation
                        .requestMatchers(
                                HttpMethod.POST,
                                "/posts/*/comments"
                        ).permitAll()

                        .anyRequest().authenticated()
                )

                .formLogin(form -> form
                        .loginPage("/login")
                        .defaultSuccessUrl("/posts", true)
                        .permitAll()
                )

//

        .logout(logout -> logout.permitAll())

                .exceptionHandling(exception -> exception
                        .accessDeniedPage("/access-denied")
                );


        return http.build();
    }
}