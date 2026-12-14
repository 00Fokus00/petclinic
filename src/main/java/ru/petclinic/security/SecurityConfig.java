package ru.petclinic.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;

/**
 * Обязательная авторизация (логин/пароль) и права по ролям. Администратор: клиенты, пациенты, запись на приём,
 * экспорт, статистика. Врач: просмотр списков и медицинские данные своих приёмов (дополнительно проверяет AppointmentService).
 * Это единственный конфигурационный класс: цепочку фильтров Spring Security иначе не объявить.
 */
@Configuration
public class SecurityConfig {

    @Bean
    SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/login", "/style.css", "/error").permitAll()
                        .requestMatchers("/patients/**", "/owners/**", "/stats").hasRole("ADMIN")
                        .requestMatchers("/appointments/new", "/appointments/export.csv", "/appointments/*/delete")
                        .hasRole("ADMIN")
                        .requestMatchers(HttpMethod.POST, "/appointments").hasRole("ADMIN")
                        .anyRequest().authenticated())
                .formLogin(form -> form.loginPage("/login").defaultSuccessUrl("/", true).permitAll())
                .logout(logout -> logout.logoutSuccessUrl("/login?logout"));
        return http.build();
    }
}
