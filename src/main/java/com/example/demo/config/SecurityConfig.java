package com.example.demo.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Autowired
    private CustomAuthenticationSuccessHandler successHandler;

    @Bean
    public AuthenticationManager authenticationManager(
            AuthenticationConfiguration authenticationConfiguration) throws Exception {
        return authenticationConfiguration.getAuthenticationManager();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .csrf(csrf -> csrf.disable())
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/", "/login", "/register", "/css/**", "/js/**",
                                "/images/**", "/webjars/**").permitAll()

                        // авторизованные пользователи
                        .requestMatchers("/patients/", "/patients/patients_list", "/doctors/doctors_list",
                                "/schedules/schedules_list", "/appointments/appointments_list").authenticated()

                        // менеджер и врач могут записывать на прием
                        .requestMatchers("/appointments/book/**").hasAnyRole("MANAGER", "DOCTOR")

                        // врач может управлять своим расписанием
                        .requestMatchers("/schedules/my_schedule", "/schedules/my_schedule_form",
                                "/schedules/my_schedule/create", "/schedules/my_schedule/edit/**",
                                "/schedules/my_schedule/delete/**").hasRole("DOCTOR")

                        // менеджер
                        .requestMatchers("/patients/create_patient", "/patients/edit_patient/**",
                                "/patients/delete_patient/**", "/doctors/create_doctor",
                                "/doctors/edit_doctor/**", "/doctors/delete_doctor/**",
                                "/schedules/create_schedule", "/schedules/schedule_form",
                                "/schedules/edit_schedule/**", "/schedules/edit/**",
                                "/schedules/delete_schedule/**", "/schedules/delete/**").hasRole("MANAGER")

                        // врач может работать с медицинскими картами и направлениями
                        .requestMatchers("/records/**", "/referrals/**").hasAnyRole("MANAGER", "DOCTOR")

                        // статистика только для менеджера
                        .requestMatchers("/stats/**").hasRole("MANAGER")


                        // admin
                        .requestMatchers("/admin/**", "/admin/doctors/**").hasRole("ADMIN")

                        .anyRequest().authenticated()
                )
                .formLogin(form -> form
                        .loginPage("/login")
                        .loginProcessingUrl("/login")
                        .successHandler(successHandler)
                        .failureUrl("/login?error")
                        .permitAll()
                )
                .logout(logout -> logout
                        .logoutSuccessUrl("/login?logout")
                        .permitAll()
                )
                .exceptionHandling(exception -> exception
                        .accessDeniedPage("/patients/access-denied"))
        ;

        return http.build();
    }
}
