package edu.metrostate.bulletin.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.builders.AuthenticationManagerBuilder;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import edu.metrostate.bulletin.AuthenticationSuccessHandler;
import org.springframework.security.web.session.HttpSessionEventPublisher;


@Configuration
@EnableWebSecurity
public class SecurityConfig {
    @Autowired
    private UserService userService;

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .csrf(AbstractHttpConfigurer::disable)
                .authorizeHttpRequests(registry->{
            registry.requestMatchers("/Home.html", "/", "/home", "/signup", "/help").permitAll();
            registry.requestMatchers("/styles.css").permitAll();
            registry.requestMatchers("/images/**").permitAll();
            registry.requestMatchers("/*.html", "/*.js", "/*.jpg", "/*.ico").permitAll();
            registry.requestMatchers("/g/**").permitAll();
            registry.requestMatchers("/api/v1/accounts/login").permitAll();
            registry.requestMatchers("/error").permitAll();
            registry.requestMatchers("/cc/**", "/create").hasAnyRole("CONTENT_CREATOR", "ADMIN");
            registry.requestMatchers("/user/**", "/user/content").hasAnyRole("USER", "CONTENT_CREATOR", "ADMIN");
            registry.requestMatchers("/admin/**").hasRole("ADMIN");
            registry.requestMatchers("/api/v1/accounts/signup").permitAll();
            registry.requestMatchers("/api/v1/content").hasAnyRole("USER", "CONTENT_CREATOR", "ADMIN");
            registry.requestMatchers("/api/v1/content/**").hasAnyRole("USER", "CONTENT_CREATOR", "ADMIN");
            registry.requestMatchers("/api/v1/categories").hasAnyRole("USER", "CONTENT_CREATOR", "ADMIN");
            registry.requestMatchers("/api/v1/comments").hasAnyRole("USER", "CONTENT_CREATOR", "ADMIN");
            registry.requestMatchers("/api/v1/comments/**").hasAnyRole("USER", "CONTENT_CREATOR", "ADMIN");
            registry.requestMatchers("/api/v1/images").hasAnyRole("USER", "CONTENT_CREATOR", "ADMIN");
            registry.requestMatchers("/api/v1/images/**").hasAnyRole("USER", "CONTENT_CREATOR", "ADMIN");
            registry.anyRequest().authenticated();
        })
                .formLogin(httpSecurityFormLoginConfigurer ->{
                    httpSecurityFormLoginConfigurer.loginPage("/g/login.html")
                            .successHandler(new AuthenticationSuccessHandler())
                            .permitAll();
                })
                .logout(logout -> {
                    logout
                            .logoutUrl("/logout")  // The URL to trigger logout
                            .logoutSuccessUrl("/login")  // Where to redirect after successful logout
                            .invalidateHttpSession(true)  // Invalidate the session
                            .clearAuthentication(true)  // Clear authentication information
                            .deleteCookies("JSESSIONID");  // Optionally, delete the session cookie
                })
                .exceptionHandling(exception -> exception
                        .accessDeniedPage("/g/forbidden.html") // <-- Add this!
                );

        http
                .sessionManagement(session -> session
                        .maximumSessions(1)
                );

        return http.build();
    }


    @Bean
    public AuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider authProvider = new DaoAuthenticationProvider();
        authProvider.setUserDetailsService(userService);
        authProvider.setPasswordEncoder(passwordEncoder());
        return authProvider;
    }
    @Bean
    public AuthenticationManager authenticationManager(HttpSecurity http) throws Exception {
        AuthenticationManagerBuilder authManagerBuilder = http.getSharedObject(AuthenticationManagerBuilder.class);
        authManagerBuilder.authenticationProvider(authenticationProvider());
        return authManagerBuilder.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
    @Bean
    public HttpSessionEventPublisher httpSessionEventPublisher() {
        return new HttpSessionEventPublisher();
    }
}
