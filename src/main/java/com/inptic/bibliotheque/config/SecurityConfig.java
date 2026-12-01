package com.inptic.bibliotheque.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/login", "/css/**").permitAll()
                .requestMatchers("/admin/**").hasRole("ADMIN")
                .requestMatchers("/ouvrages/nouveau", "/ouvrages/enregistrer", "/ouvrages/modifier/**", "/ouvrages/supprimer/**").hasRole("BIBLIOTHECAIRE")
                .requestMatchers("/lecteurs/ma-carte").hasRole("ETUDIANT")
                .requestMatchers("/lecteurs/**").hasRole("BIBLIOTHECAIRE")
                .requestMatchers("/emprunts/mes-emprunts").hasRole("ETUDIANT")
                .requestMatchers("/emprunts/**").hasRole("BIBLIOTHECAIRE")
                .requestMatchers("/reservations/reserver/**", "/reservations/mes-reservations", "/reservations/annuler/**").hasAnyRole("ETUDIANT", "BIBLIOTHECAIRE")
                .requestMatchers("/reservations/**").hasRole("BIBLIOTHECAIRE")
                .requestMatchers("/penalites/mes-penalites").hasRole("ETUDIANT")
                .requestMatchers("/penalites/**").hasRole("BIBLIOTHECAIRE")
                .requestMatchers("/ouvrages", "/dashboard", "/").authenticated()
                .anyRequest().authenticated()
            )
            .formLogin(form -> form
                .loginPage("/login")
                .defaultSuccessUrl("/dashboard", true)
                .failureUrl("/login?error=true")
                .permitAll()
            )
            .logout(logout -> logout
                .logoutSuccessUrl("/login?logout=true")
                .permitAll()
            )
            .exceptionHandling(ex -> ex
                .accessDeniedPage("/erreur-403")
            );
        return http.build();
    }
}
