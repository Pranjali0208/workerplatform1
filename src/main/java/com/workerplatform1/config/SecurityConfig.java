package com.workerplatform1.config;

import com.workerplatform1.service.UserDetailsServiceImpl;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    private final UserDetailsServiceImpl userDetailsService;

    public SecurityConfig(UserDetailsServiceImpl userDetailsService) {
        this.userDetailsService = userDetailsService;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .authorizeRequests(auth -> auth
                        // Public URLs (no authentication needed)
                        .requestMatchers(
                                "/", "/home", "/services", "/about-us", "/contact-us", "/login", "/register",
                                "/auth/register", "/auth/login",  // ✅ Added these for public access
                                "/static/**", "/css/**", "/js/**", "/images/**", "/uploads/**"
                        ).permitAll()
                        // Allow API registration and image upload without authentication
                        .requestMatchers("/api/users/register", "/api/images/upload").permitAll()

                        // Role-based access control
                        .requestMatchers("/services/book/**").permitAll()  // Permit booking without authentication (public access)
                        .requestMatchers("/worker-dashboard", "/worker-services/**", "/services/add_service", "/services/delete/**").hasRole("WORKER")
                        .requestMatchers("/bookings/worker", "/bookings/accept/**", "/bookings/reject/**").hasRole("WORKER")

                        .requestMatchers("/admin-dashboard", "/admin/**").hasRole("ADMIN")
                        .requestMatchers("/dashboard", "/my-bookings").hasRole("CUSTOMER")
                        .requestMatchers("/bookings/my", "/bookings/cancel/**").hasRole("CUSTOMER")

                        // All other requests require authentication
                        .anyRequest().authenticated()
                )
                .csrf(csrf -> csrf
                        // Excluding CSRF protection for the necessary dynamic routes
                        .ignoringRequestMatchers(
                                "/services/book/**",
                                "/api/users/register",
                                "/api/images/upload",
                                "/uploads/**",
                                "/bookings/**"
                        )
                )
                .formLogin(login -> login
                        // Specify login page and processing URL
                        .loginPage("/login")
                        .loginProcessingUrl("/perform_login")
                        // Handle login success with custom logic (based on roles)
                        .successHandler(customAuthenticationSuccessHandler())
                        .permitAll()
                )
                .logout(logout -> logout
                        // Specify logout URL and redirect on success
                        .logoutUrl("/logout")
                        .logoutSuccessUrl("/login?logout")
                        .invalidateHttpSession(true)
                        .deleteCookies("JSESSIONID")
                        .permitAll()
                )
                .authenticationProvider(daoAuthenticationProvider());  // Custom authentication provider

        return http.build();
    }

    // Custom handler to redirect users after successful authentication based on their role
    @Bean
    public AuthenticationSuccessHandler customAuthenticationSuccessHandler() {
        return (request, response, authentication) -> {
            String redirectUrl = "/home";

            // Get the user's role and redirect to appropriate page based on it
            String role = authentication.getAuthorities().stream()
                    .map(auth -> auth.getAuthority())
                    .findFirst()
                    .orElse("");

            switch (role) {
                case "ROLE_ADMIN":
                    redirectUrl = "/admin-dashboard";
                    break;
                case "ROLE_WORKER":
                    redirectUrl = "/worker-dashboard";
                    break;
                case "ROLE_CUSTOMER":
                    redirectUrl = "/dashboard";
                    break;
            }

            response.sendRedirect(response.encodeRedirectURL(redirectUrl));
        };
    }

    // Password encoder bean
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    // Authentication manager bean
    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration authenticationConfiguration) throws Exception {
        return authenticationConfiguration.getAuthenticationManager();
    }

    // Authentication provider to use custom UserDetailsService and PasswordEncoder
    @Bean
    public DaoAuthenticationProvider daoAuthenticationProvider() {
        DaoAuthenticationProvider authProvider = new DaoAuthenticationProvider();
        authProvider.setUserDetailsService(userDetailsService);
        authProvider.setPasswordEncoder(passwordEncoder());
        return authProvider;
    }
}
