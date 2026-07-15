package com.duoc.cursos.security.config;

import com.duoc.cursos.security.jwt.JwtAuthenticationFilter;
import com.duoc.cursos.security.oauth.OAuth2IdaasProperties;
import com.duoc.cursos.security.service.CustomUserDetailsService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.annotation.web.configurers.HeadersConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.List;

@Configuration
@EnableMethodSecurity
public class SecurityConfig {

    private final CustomUserDetailsService customUserDetailsService;
    private final JwtAuthenticationFilter jwtAuthenticationFilter;
    private final OAuth2IdaasProperties oAuth2IdaasProperties;

    public SecurityConfig(
            CustomUserDetailsService customUserDetailsService,
            JwtAuthenticationFilter jwtAuthenticationFilter,
            OAuth2IdaasProperties oAuth2IdaasProperties
    ) {
        this.customUserDetailsService = customUserDetailsService;
        this.jwtAuthenticationFilter = jwtAuthenticationFilter;
        this.oAuth2IdaasProperties = oAuth2IdaasProperties;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .csrf(AbstractHttpConfigurer::disable)
                .cors(cors -> cors.configurationSource(corsConfigurationSource()))
                .sessionManagement(session -> session.sessionCreationPolicy(
                        oAuth2IdaasProperties.isClientEnabled()
                                ? SessionCreationPolicy.IF_REQUIRED
                                : SessionCreationPolicy.STATELESS
                ))
                .headers(headers -> headers.frameOptions(HeadersConfigurer.FrameOptionsConfig::sameOrigin))
                .authenticationProvider(authenticationProvider())
                .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);

        if (oAuth2IdaasProperties.isResourceServerEnabled()) {
            http.oauth2ResourceServer(oauth2 -> oauth2.jwt(Customizer.withDefaults()));
        }

        if (oAuth2IdaasProperties.isClientEnabled()) {
            http.oauth2Login(Customizer.withDefaults());
        }

        http.authorizeHttpRequests(auth -> auth
                .requestMatchers(
                        "/api/auth/**",
                        "/h2-console/**",
                        "/swagger-ui.html",
                        "/swagger-ui/**",
                        "/v3/api-docs/**",
                        "/error",
                        "/oauth2/**",
                        "/login/oauth2/**"
                ).permitAll()
                .requestMatchers(HttpMethod.GET, "/api/cursos/**")
                .hasAnyRole("ESTUDIANTE", "INSTRUCTOR", "ADMIN")
                .requestMatchers(HttpMethod.POST, "/api/cursos/**")
                .hasAnyRole("INSTRUCTOR", "ADMIN")
                .requestMatchers("/api/inscripciones/**")
                .hasAnyRole("ESTUDIANTE", "ADMIN")
                .requestMatchers("/api/examenes/**")
                .hasAnyRole("ESTUDIANTE", "INSTRUCTOR", "ADMIN")
                .requestMatchers(HttpMethod.GET, "/api/calificaciones/**")
                .hasAnyRole("ESTUDIANTE", "INSTRUCTOR", "ADMIN")
                .requestMatchers(HttpMethod.POST, "/api/calificaciones/**")
                .hasAnyRole("INSTRUCTOR", "ADMIN")
                .requestMatchers(HttpMethod.PUT, "/api/calificaciones/**")
                .hasAnyRole("INSTRUCTOR", "ADMIN")
                .requestMatchers("/api/resumenes/**")
                .hasAnyRole("ESTUDIANTE", "INSTRUCTOR", "ADMIN")
                .requestMatchers("/api/bff/**")
                .hasAnyRole("ESTUDIANTE", "INSTRUCTOR", "ADMIN")
                .requestMatchers("/api/resumen-compra/**")
                .hasAnyRole("ESTUDIANTE", "INSTRUCTOR", "ADMIN")
                .anyRequest().authenticated()
        );

        return http.build();
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration authConfig) throws Exception {
        return authConfig.getAuthenticationManager();
    }

    @Bean
    public AuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider authProvider = new DaoAuthenticationProvider();
        authProvider.setUserDetailsService(customUserDetailsService);
        authProvider.setPasswordEncoder(passwordEncoder());
        return authProvider;
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        configuration.setAllowedOriginPatterns(List.of("http://localhost:*", "https://*"));
        configuration.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "OPTIONS"));
        configuration.setAllowedHeaders(List.of("*"));
        configuration.setAllowCredentials(true);
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }
}
