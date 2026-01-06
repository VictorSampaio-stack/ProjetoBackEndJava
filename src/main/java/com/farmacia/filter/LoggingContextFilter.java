package com.farmacia.filter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.UUID;

/**
 * Filtro responsável por adicionar contexto de log às requisições HTTP.
 * Adiciona informações como Request ID e usuário autenticado ao MDC (Mapped Diagnostic Context)
 * para que sejam incluídas automaticamente nos logs.
 * 
 * @author Sistema de Farmácia
 * @version 1.0.0
 */
@Component
public class LoggingContextFilter extends OncePerRequestFilter {
    
    private static final Logger logger = LoggerFactory.getLogger(LoggingContextFilter.class);
    private static final String REQUEST_ID_HEADER = "X-Request-ID";
    private static final String REQUEST_ID_MDC_KEY = "requestId";
    private static final String USER_MDC_KEY = "user";
    private static final String METHOD_MDC_KEY = "httpMethod";
    private static final String URI_MDC_KEY = "uri";
    
    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, 
                                   FilterChain filterChain) throws ServletException, IOException {
        
        try {
            // Gerar ou usar Request ID existente
            String requestId = getOrCreateRequestId(request);
            MDC.put(REQUEST_ID_MDC_KEY, requestId);
            
            // Adicionar método HTTP e URI
            MDC.put(METHOD_MDC_KEY, request.getMethod());
            MDC.put(URI_MDC_KEY, request.getRequestURI());
            
            // Adicionar usuário autenticado se existir
            String username = getAuthenticatedUsername();
            if (username != null) {
                MDC.put(USER_MDC_KEY, username);
            }
            
            // Adicionar Request ID ao header da resposta
            response.setHeader(REQUEST_ID_HEADER, requestId);
            
            logger.debug("Requisição recebida: {} {} [RequestId: {}]", 
                    request.getMethod(), request.getRequestURI(), requestId);
            
            filterChain.doFilter(request, response);
            
        } finally {
            // Limpar MDC após o processamento da requisição
            MDC.clear();
        }
    }
    
    /**
     * Obtém o Request ID do header da requisição ou gera um novo UUID.
     * 
     * @param request Requisição HTTP
     * @return Request ID
     */
    private String getOrCreateRequestId(HttpServletRequest request) {
        String requestId = request.getHeader(REQUEST_ID_HEADER);
        if (requestId == null || requestId.isEmpty()) {
            requestId = UUID.randomUUID().toString();
        }
        return requestId;
    }
    
    /**
     * Obtém o nome do usuário autenticado do contexto de segurança.
     * 
     * @return Nome do usuário autenticado ou null se não houver autenticação
     */
    private String getAuthenticatedUsername() {
        try {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            if (authentication != null && authentication.isAuthenticated() 
                    && authentication.getPrincipal() instanceof String) {
                return (String) authentication.getPrincipal();
            }
        } catch (Exception e) {
            logger.trace("Erro ao obter usuário autenticado", e);
        }
        return null;
    }
}

