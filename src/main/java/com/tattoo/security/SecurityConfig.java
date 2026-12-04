package com.tattoo.security;

import com.tattoo.repository.UserAccountRepository;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableMethodSecurity
public class SecurityConfig {

    // Шифрование паролей
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    // Загрузка пользователя из базы данных
    @Bean
    public UserDetailsService userDetailsService(UserAccountRepository repository) {
        return username -> repository.findByUsername(username)
                .map(account -> User.withUsername(account.getUsername())
                        .password(account.getPassword())
                        .roles(account.getRole())
                        .build())
                .orElseThrow(() ->
                        new UsernameNotFoundException("User not found"));
    }

    // Настройка Spring Security
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http)
            throws Exception {

        http
                // Для учебного проекта отключаем CSRF
                .csrf(csrf -> csrf.disable())

                // Какие страницы кому доступны
                .authorizeHttpRequests(auth -> auth

                        // Доступны всем
                        .requestMatchers(
                                "/",
                                "/login",
                                "/login.html",
                                "/register",
                                "/register.html",
                                "/access-denied.html",

                                // Swagger
                                "/swagger-ui/**",
                                "/swagger-ui.html",
                                "/v3/api-docs/**",
                                "/api-docs/**",

                                "/error"
                        ).permitAll()

                        // Только ADMIN
                        .requestMatchers("/admin/**")
                        .hasRole("ADMIN")

                        // USER и ADMIN
                        .requestMatchers("/user/**")
                        .hasAnyRole("USER", "ADMIN")

                        // Остальные API пока доступны
                        .anyRequest().permitAll()
                )

                // Авторизация через форму
                .formLogin(form -> form
                        .loginPage("/login")
                        .defaultSuccessUrl("/", true)
                        .permitAll()
                )

                // Выход из аккаунта
                .logout(logout -> logout
                        .logoutSuccessUrl("/login?logout")
                        .permitAll()
                )

                // Если доступа нет — специальная страница
                .exceptionHandling(exception -> exception
                        .accessDeniedPage("/access-denied.html")
                );

        return http.build();
    }
}