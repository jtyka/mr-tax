package de.jtyka.mrtax.konfiguration;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpStatus;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;
import org.springframework.security.web.authentication.logout.HttpStatusReturningLogoutSuccessHandler;

@Configuration
class SicherheitKonfiguration {

    @Bean
    SecurityFilterChain filterkette(HttpSecurity http) throws Exception {
        return http
                .authorizeHttpRequests(zugriff -> zugriff
                        .requestMatchers("/actuator/health").permitAll()
                        .requestMatchers("/api/**", "/v3/**", "/actuator/**").authenticated()
                        // Übrig bleibt nur das Frontend. Es enthält selbst keine Daten.
                        .anyRequest().permitAll())
                .csrf(csrf -> csrf.spa())
                .formLogin(anmeldung -> anmeldung
                        .loginProcessingUrl("/api/login")
                        .successHandler((anfrage, antwort, wer) -> antwort.setStatus(HttpStatus.NO_CONTENT.value()))
                        .failureHandler((anfrage, antwort, fehler) -> antwort.setStatus(HttpStatus.UNAUTHORIZED.value())))
                .logout(abmeldung -> abmeldung
                        .logoutUrl("/api/logout")
                        .logoutSuccessHandler(new HttpStatusReturningLogoutSuccessHandler(HttpStatus.NO_CONTENT)))
                .exceptionHandling(fehler -> fehler
                        .authenticationEntryPoint(new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED)))
                .build();
    }

    @Bean
    PasswordEncoder passwortVerfahren() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    UserDetailsService benutzer(Anmeldung anmeldung) {
        return new InMemoryUserDetailsManager(
                User.withUsername(anmeldung.benutzer()).password(anmeldung.passwortHash()).build());
    }
}
