package ru.tsj.tsjserver.security;

import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@RequiredArgsConstructor
public class SecurityConfig {

    private final DbUserDetailsService dbUserDetailsService;

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            .csrf(csrf -> csrf.disable())
            .headers(headers -> headers.frameOptions(frame -> frame.disable()))

            .userDetailsService(dbUserDetailsService)

            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/api/health", "/h2-console/**").permitAll()

                .requestMatchers("/api/stats/**")
                    .hasAnyRole("ADMIN", "CHAIRMAN", "ACCOUNTANT")

                .requestMatchers("/api/users/**").hasRole("ADMIN")

                .requestMatchers("/api/buildings/**", "/api/services/**")
                    .hasAnyRole("ADMIN", "CHAIRMAN")

                .requestMatchers("/api/apartments/**")
                    .hasAnyRole("ADMIN", "CHAIRMAN")

                .requestMatchers("/api/charges/**")
                    .hasAnyRole("ADMIN", "CHAIRMAN", "ACCOUNTANT")

                .requestMatchers("/api/payments/**")
                    .hasAnyRole("ADMIN", "ACCOUNTANT")

                .requestMatchers(HttpMethod.POST, "/api/requests/**")
                    .hasAnyRole("ADMIN", "DISPATCHER", "OWNER")

                .requestMatchers("/api/requests/**")
                    .hasAnyRole("ADMIN", "DISPATCHER")

                .requestMatchers("/api/owners/**")
                    .hasAnyRole("ADMIN", "CHAIRMAN", "DISPATCHER")

                .requestMatchers("/api/**").authenticated()

                .anyRequest().authenticated()
            )

            .httpBasic(Customizer.withDefaults())

            .formLogin(form -> form.disable())
            .logout(logout -> logout.disable());

        return http.build();
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }
}
