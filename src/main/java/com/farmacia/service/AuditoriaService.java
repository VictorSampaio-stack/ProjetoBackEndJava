package com.farmacia.service;

import com.farmacia.entity.Auditoria;
import com.farmacia.repository.AuditoriaRepository;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

@Service
public class AuditoriaService {
    
    @Autowired
    private AuditoriaRepository auditoriaRepository;
    
    @Async
    @Transactional
    public void registrarAcao(String acao, String entidade, Long entidadeId, String detalhes) {
        try {
            Auditoria auditoria = new Auditoria();
            
            // Obter usuário autenticado
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            String username = authentication != null && authentication.isAuthenticated() 
                ? authentication.getName() 
                : "ANONYMOUS";
            
            auditoria.setUsuario(username);
            auditoria.setAcao(acao);
            auditoria.setEntidade(entidade);
            auditoria.setEntidadeId(entidadeId);
            auditoria.setDetalhes(detalhes);
            
            // Obter IP do request
            try {
                ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
                if (attributes != null) {
                    HttpServletRequest request = attributes.getRequest();
                    String ip = getClientIpAddress(request);
                    auditoria.setIpAddress(ip);
                }
            } catch (Exception e) {
                // Ignorar se não conseguir obter IP
            }
            
            auditoriaRepository.save(auditoria);
        } catch (Exception e) {
            // Log mas não interrompe o fluxo principal
            System.err.println("Erro ao registrar auditoria: " + e.getMessage());
        }
    }
    
    private String getClientIpAddress(HttpServletRequest request) {
        String xForwardedFor = request.getHeader("X-Forwarded-For");
        if (xForwardedFor != null && !xForwardedFor.isEmpty()) {
            return xForwardedFor.split(",")[0].trim();
        }
        String xRealIp = request.getHeader("X-Real-IP");
        if (xRealIp != null && !xRealIp.isEmpty()) {
            return xRealIp;
        }
        return request.getRemoteAddr();
    }
}

