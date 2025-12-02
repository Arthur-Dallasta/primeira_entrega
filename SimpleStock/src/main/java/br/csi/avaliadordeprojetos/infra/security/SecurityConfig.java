package br.csi.avaliadordeprojetos.infra.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import java.util.List;

@Configuration
@EnableWebSecurity
public class SecurityConfig {
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http, br.csi.avaliadordeprojetos.service.TokenServiceJWT tokenService, br.csi.avaliadordeprojetos.service.AutenticacaoService autenticacaoService) throws Exception {
    // configurar autorização por rota e adicionar filtro JWT
    http.csrf(crsf -> crsf.disable())
        .cors(cors -> cors.configurationSource(corsConfigurationSource()))
        .sessionManagement(sm -> sm.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
        .authorizeHttpRequests(auth -> auth
            .requestMatchers("/login").permitAll()
            // permitir cadastro de novo usuário sem autenticação
            .requestMatchers("POST", "/usuario").permitAll()
            .requestMatchers("/produto/listar", "/categoria/listar", "/movimentacao/listar").permitAll()
            .requestMatchers("GET", "/produto/**").permitAll()
            // liberar endpoints do swagger/openapi
            .requestMatchers("/swagger-ui.html", "/swagger-ui/**", "/api-docs", "/api-docs/**", "/v3/api-docs", "/v3/api-docs/**").permitAll()
            // operações que modificam os recursos exigem ADMIN
            // Permitir que qualquer usuário autenticado realize operações de escrita (POST/PUT/DELETE)
            // em categorias, produtos e movimentações — facilita desenvolvimento e uso sem exigir ROLE=ADMIN.
            .requestMatchers("POST", "/categoria/**", "/produto/**", "/movimentacao/**").authenticated()
            .requestMatchers("PUT", "/categoria/**", "/produto/**", "/movimentacao/**").authenticated()
            .requestMatchers("DELETE", "/categoria/**", "/produto/**", "/movimentacao/**").authenticated()
            .anyRequest().authenticated()
        );

        // registrar filtro JWT
        JwtAuthenticationFilter jwtFilter = new JwtAuthenticationFilter(tokenService, autenticacaoService);
        http.addFilterBefore(jwtFilter, org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        configuration.setAllowedOrigins(List.of("http://localhost:4200"));
        configuration.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "OPTIONS"));
        configuration.setAllowedHeaders(List.of("*"));
        configuration.setAllowCredentials(true);
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration configuration) throws Exception {
        return configuration.getAuthenticationManager();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
