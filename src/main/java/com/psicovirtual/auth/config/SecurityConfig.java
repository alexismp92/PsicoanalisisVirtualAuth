package com.psicovirtual.auth.config;

import com.psicovirtual.auth.component.CustomAuthEntryPoint;
import com.psicovirtual.auth.component.JwtFilter;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.env.Environment;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import static com.psicovirtual.auth.utils.Constants.*;
import static com.psicovirtual.auth.utils.EnvUtils.isRunningLocal;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    private final Environment environment;
    private final JwtFilter jwtFilter;
    private final AuthenticationProvider authenticationProvider;
    private final CustomAuthEntryPoint customAuthEntryPoint;
    private final AccessDeniedHandler accessDeniedHandler;


    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {

        if(!isRunningLocal(environment.getActiveProfiles())){
            http.requiresChannel(channel -> channel.anyRequest().requiresSecure());
        }

        http.csrf(csrf -> csrf.disable());
        http.authorizeHttpRequests(auth -> auth.requestMatchers(LOGIN_ENDPOINTS).permitAll());
        http.authorizeHttpRequests(auth -> auth.requestMatchers(SWAGGER_ENDPOINTS).permitAll());
        http.authorizeHttpRequests(auth -> auth.requestMatchers(H2_ENDPOINTS).permitAll());
        http.authorizeHttpRequests(auth -> auth.requestMatchers(ACTUATOR_ENDPOINTS).permitAll());
        http.authorizeHttpRequests(auth -> auth.requestMatchers(HttpMethod.GET, USER_ENDPOINTS).permitAll());
        http.authorizeHttpRequests(auth -> auth.anyRequest().authenticated());
        http.headers(headers -> headers.frameOptions(frameOptions -> frameOptions.disable()));
        http.sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS));
        http.authenticationProvider(authenticationProvider);
        http.addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class);
        http.exceptionHandling(ex -> {
            ex.authenticationEntryPoint(customAuthEntryPoint);
            ex.accessDeniedHandler(accessDeniedHandler);
        });
        return http.build();
    }

}
