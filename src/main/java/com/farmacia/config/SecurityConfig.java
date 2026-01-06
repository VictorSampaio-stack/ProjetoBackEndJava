package com.farmacia.config;

import com.farmacia.filter.LoggingContextFilter;
import com.farmacia.filter.RateLimitFilter;
import com.farmacia.security.JwtAuthenticationFilter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfigurationSource;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import java.io.IOException;

/**
 * Configuração de segurança do Spring Security.
 * Implementa autenticação JWT, autorização baseada em roles (RBAC),
 * CORS, Rate Limiting e tratamento de exceções de autenticação.
 * 
 * <p>Roles disponíveis:
 * <ul>
 *   <li>ADMIN - Acesso total ao sistema</li>
 *   <li>GERENTE - Acesso a vendas e estoque</li>
 *   <li>USER - Acesso limitado (criação/leitura de medicamentos e clientes)</li>
 * </ul>
 * 
 * @author Sistema de Farmácia
 * @version 1.0.0
 */
@Configuration
@EnableWebSecurity
@EnableMethodSecurity(prePostEnabled = true)
public class SecurityConfig {
    
    private final CorsConfigurationSource corsConfigurationSource;
    
    @Autowired
    private JwtAuthenticationFilter jwtAuthenticationFilter;
    
    @Autowired
    private LoggingContextFilter loggingContextFilter;
    
    @Autowired
    private RateLimitFilter rateLimitFilter;
    
    @Autowired
    private UserDetailsService userDetailsService;
    
    public SecurityConfig(CorsConfigurationSource corsConfigurationSource) {
        this.corsConfigurationSource = corsConfigurationSource;
    }
    
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
    
    @Bean
    public DaoAuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider authProvider = new DaoAuthenticationProvider();
        authProvider.setUserDetailsService(userDetailsService);
        authProvider.setPasswordEncoder(passwordEncoder());
        return authProvider;
    }
    
    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration authConfig) throws Exception {
        return authConfig.getAuthenticationManager();
    }
    
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            // Desabilitar CSRF para API REST (JWT já protege contra CSRF)
            .csrf(csrf -> csrf.disable())
            
            // Configurar CORS
            .cors(cors -> cors.configurationSource(corsConfigurationSource))
            
            // Configurar autenticação
            .authenticationProvider(authenticationProvider())
            
            // Configurar autorização de endpoints
            // IMPORTANTE: Ordem importa! Regras mais específicas primeiro
            .authorizeHttpRequests(auth -> auth
                // Endpoints públicos (apenas Swagger, docs e autenticação)
                .requestMatchers(
                    "/swagger-ui.html",
                    "/swagger-ui/**",
                    "/api-docs/**",
                    "/v3/api-docs/**",
                    "/error",
                    "/api/v1/auth/**"
                ).permitAll()
                
                // Endpoints de vendas requerem ADMIN ou GERENTE
                .requestMatchers("/api/v1/vendas/**").hasAnyRole("ADMIN", "GERENTE")
                
                // Endpoints de estoque requerem ADMIN ou GERENTE
                .requestMatchers("/api/v1/estoque/**").hasAnyRole("ADMIN", "GERENTE")
                
                // Endpoints de clientes requerem autenticação
                .requestMatchers("/api/v1/clientes/**").hasAnyRole("USER", "ADMIN", "GERENTE")
                
                // Endpoints de alertas requerem autenticação
                .requestMatchers("/api/v1/alertas/**").hasAnyRole("USER", "ADMIN", "GERENTE")
                
                // POST medicamentos requer autenticação
                .requestMatchers(org.springframework.http.HttpMethod.POST, "/api/v1/medicamentos").hasAnyRole("USER", "ADMIN", "GERENTE")
                
                // PUT medicamentos requer autenticação
                .requestMatchers(org.springframework.http.HttpMethod.PUT, "/api/v1/medicamentos/**").hasAnyRole("USER", "ADMIN", "GERENTE")
                
                // DELETE medicamentos requer ADMIN
                .requestMatchers(org.springframework.http.HttpMethod.DELETE, "/api/v1/medicamentos/**").hasAnyRole("ADMIN", "GERENTE")
                
                // PATCH medicamentos requer ADMIN
                .requestMatchers(org.springframework.http.HttpMethod.PATCH, "/api/v1/medicamentos/**").hasAnyRole("ADMIN", "GERENTE")
                
                // GET medicamentos requer autenticação (TODOS os GETs agora requerem autenticação)
                .requestMatchers(org.springframework.http.HttpMethod.GET, "/api/v1/medicamentos/**").hasAnyRole("USER", "ADMIN", "GERENTE")
                
                // POST categorias requer autenticação
                .requestMatchers(org.springframework.http.HttpMethod.POST, "/api/v1/categorias").hasAnyRole("USER", "ADMIN", "GERENTE")
                
                // PUT categorias requer autenticação
                .requestMatchers(org.springframework.http.HttpMethod.PUT, "/api/v1/categorias/**").hasAnyRole("USER", "ADMIN", "GERENTE")
                
                // DELETE categorias requer ADMIN
                .requestMatchers(org.springframework.http.HttpMethod.DELETE, "/api/v1/categorias/**").hasAnyRole("ADMIN", "GERENTE")
                
                // GET categorias requer autenticação (TODOS os GETs agora requerem autenticação)
                .requestMatchers(org.springframework.http.HttpMethod.GET, "/api/v1/categorias/**").hasAnyRole("USER", "ADMIN", "GERENTE")
                
                // Demais endpoints requerem autenticação
                .anyRequest().authenticated()
            )
            
            // Configurar sessões (stateless para JWT)
            .sessionManagement(session -> 
                session.sessionCreationPolicy(SessionCreationPolicy.STATELESS)
            )
            
            // Configurar tratamento de exceções de autenticação
            .exceptionHandling(exceptions -> 
                exceptions.authenticationEntryPoint(new CustomAuthenticationEntryPoint())
            )
            
            // Adicionar filtros (ordem importa!)
            // 1. Logging Context primeiro (para capturar Request ID e usuário)
            // 2. Rate Limit
            // 3. JWT Authentication
            .addFilterBefore(loggingContextFilter, UsernamePasswordAuthenticationFilter.class)
            .addFilterBefore(rateLimitFilter, UsernamePasswordAuthenticationFilter.class)
            .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class)
        ;
        
        return http.build();
    }
    
    /**
     * Custom AuthenticationEntryPoint para retornar 401 quando não autenticado
     */
    private static class CustomAuthenticationEntryPoint implements AuthenticationEntryPoint {
        @Override
        public void commence(HttpServletRequest request, HttpServletResponse response,
                AuthenticationException authException) throws IOException {
            response.setContentType("application/json;charset=UTF-8");
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.getWriter().write("{\"error\":\"Unauthorized\",\"message\":\"Token JWT ausente ou inválido\"}");
        }
    }
}

