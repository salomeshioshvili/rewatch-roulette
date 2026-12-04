package com.example.rewatch;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {

    // WHO can do WHAT
    @Bean
    SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .authorizeHttpRequests(auth -> auth
                        // only admins can delete movies or open the database console
                        .requestMatchers(HttpMethod.DELETE, "/api/movies/**").hasRole("ADMIN")
                        .requestMatchers("/h2-console/**").hasRole("ADMIN")
                        // everything else just needs a logged-in user
                        .anyRequest().authenticated())
                // browser: our own cinema-styled login page (static/login.html)
                .formLogin(form -> form
                        .loginPage("/login.html")
                        .loginProcessingUrl("/login")
                        .failureUrl("/login.html?error")
                        .permitAll())
                // curl / RestClient: username + password sent with each request
                .httpBasic(Customizer.withDefaults())
                // kept off so curl and the page's fetch() calls can POST/PUT/DELETE
                // without a CSRF token (fine for a class demo, not for production)
                .csrf(csrf -> csrf.disable())
                // the H2 console is shown inside a frame
                .headers(headers -> headers.frameOptions(frame -> frame.sameOrigin()));
        return http.build();
    }

    // passwords are stored hashed, never as plain text
    @Bean
    PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    // the users of the app
    @Bean
    UserDetailsService users(PasswordEncoder encoder) {
        return new InMemoryUserDetailsManager(
                User.withUsername("user").password(encoder.encode("popcorn")).roles("USER").build(),
                User.withUsername("admin").password(encoder.encode("director")).roles("USER", "ADMIN").build());
    }
}