package com.etharaAI.team_task_manager.config;

import com.etharaAI.team_task_manager.filter.JwtFilter;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;

import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;

import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.List;

@EnableWebSecurity
@Configuration
@RequiredArgsConstructor
public class SecurityFilterChainConfig {

    private final JwtFilter jwtFilter;
    private final AccessDeniedHandler accessDeniedHandler;
    private final AuthenticationEntryPoint authenticationEntryPoint;

    @Bean
    SecurityFilterChain getSecurityFilterChain(
            HttpSecurity http
    ) throws Exception {

        http

                // ENABLE CORS
                .cors(cors -> {})

                .csrf(AbstractHttpConfigurer::disable)

                .formLogin(
                        AbstractHttpConfigurer::disable
                )

                .addFilterBefore(
                        jwtFilter,
                        UsernamePasswordAuthenticationFilter.class
                )

                .sessionManagement(session ->
                        session.sessionCreationPolicy(
                                SessionCreationPolicy.STATELESS
                        )
                )

                .authorizeHttpRequests(auth -> auth

                        .requestMatchers("/auth/**")
                        .permitAll()

                        .requestMatchers("/users/get/**")
                        .hasAnyRole(
                                "MEMBER",
                                "MANAGER",
                                "ADMIN"
                        )

                        .requestMatchers("/users/delete/**")
                        .hasRole("MANAGER")

                        .requestMatchers("/users/make-manager/**")
                        .hasRole("ADMIN")

                        .requestMatchers("/projects/**")
                        .hasAnyRole(
                                "ADMIN",
                                "MANAGER",
                                "MEMBER"
                        )

                        .requestMatchers("/projects/get/**")
                        .hasAnyRole(
                                "MEMBER",
                                "MANAGER",
                                "ADMIN"
                        )
                        .requestMatchers("/attachments/**")
                        .hasAnyRole("MEMBER", "MANAGER", "ADMIN")

                        .requestMatchers("/mail/**")
                        .hasAnyRole(
                                "MEMBER",
                                "MANAGER",
                                "ADMIN"
                        )
                        .requestMatchers("/queues/**")
                        .hasAnyRole(
                                "MEMBER",
                                "MANAGER",
                                "ADMIN"
                        )

                        // ADD TICKET APIs
                        .requestMatchers("/tickets/**")
                        .hasAnyRole(
                                "MEMBER",
                                "MANAGER",
                                "ADMIN"
                        )
                        .requestMatchers("/ws/**").permitAll()

                        .requestMatchers("/chat/**").authenticated()

                        .anyRequest()
                        .authenticated()
                )

                .exceptionHandling(ex -> ex
                        .accessDeniedHandler(
                                accessDeniedHandler
                        )
                        .authenticationEntryPoint(
                                authenticationEntryPoint
                        )
                );

        return http.build();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {

        CorsConfiguration configuration =
                new CorsConfiguration();

        configuration.setAllowedOrigins(
                List.of("http://192.168.1.105:3000")
        );

        configuration.setAllowedMethods(
                List.of("*")
        );

        configuration.setAllowedHeaders(
                List.of("*")
        );

        // IMPORTANT
        configuration.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource source =
                new UrlBasedCorsConfigurationSource();

        source.registerCorsConfiguration(
                "/**",
                configuration
        );

        return source;
    }
}