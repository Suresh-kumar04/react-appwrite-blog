package com.myapp.blog_backend.config;

import com.myapp.blog_backend.security.JwtAuthenticationFilter;
import com.myapp.blog_backend.security.RestAuthenticationEntryPoint;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
public class SecurityConfig {
    @Bean
    PasswordEncoder passwordEncoder(){
        return PasswordEncoderFactories.createDelegatingPasswordEncoder();
    }

    @Bean
    AuthenticationManager authenticationManager (AuthenticationConfiguration configuration){
        return configuration.getAuthenticationManager();
    }
    //Spring Boot automatically registers Spring-managed Filter beans with the servlet container (Tomcat)
    //because of extends OncePerRequestFilter.
    //Spring Security also maintains its own filter chain.
    //When a JWT filter is added using http.addFilterBefore(),
    // it can be registered in two places:
    //Servlet container filter chain.
    //Spring Security filter chain hence manually disable it using registration.setEnabled(false);
    @Bean
    FilterRegistrationBean<JwtAuthenticationFilter> jwtFilterRegistration(JwtAuthenticationFilter filter){
        FilterRegistrationBean<JwtAuthenticationFilter> registration = new FilterRegistrationBean<>(filter);
        registration.setEnabled(false);
        return registration;
    }

    @Bean
    SecurityFilterChain securityFilterChain(HttpSecurity http,
                                            JwtAuthenticationFilter jwtAuthenticationFilter,
                                            RestAuthenticationEntryPoint entryPoint) throws Exception{
        http
            .csrf(csrf ->csrf.disable())
                            //run this                 //before this
            .addFilterBefore(jwtAuthenticationFilter , UsernamePasswordAuthenticationFilter.class)
            .sessionManagement(session ->
                    session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .exceptionHandling(ex -> ex.authenticationEntryPoint(entryPoint))
            .authorizeHttpRequests(auth -> auth
                    .requestMatchers("/api/auth/**","/error").permitAll()
                    .requestMatchers(HttpMethod.GET,"/api/posts","/api/posts/*").permitAll()
                    .anyRequest().authenticated()
            );
        return http.build();
    }

}
