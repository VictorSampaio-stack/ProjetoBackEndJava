package com.farmacia.service;

import com.farmacia.dto.JwtResponseDTO;
import com.farmacia.dto.LoginDTO;
import com.farmacia.entity.Usuario;
import com.farmacia.repository.UsuarioRepository;
import com.farmacia.security.JwtTokenProvider;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {
    
    @Autowired
    private AuthenticationManager authenticationManager;
    
    @Autowired
    private JwtTokenProvider tokenProvider;
    
    @Autowired
    private UsuarioRepository usuarioRepository;
    
    @Transactional
    public JwtResponseDTO login(LoginDTO loginDTO) {
        try {
            Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                    loginDTO.getEmail(),
                    loginDTO.getPassword()
                )
            );
            
            SecurityContextHolder.getContext().setAuthentication(authentication);
            
            String jwt = tokenProvider.generateToken(authentication);
            Usuario usuario = usuarioRepository.findByEmail(loginDTO.getEmail())
                    .orElseThrow(() -> new RuntimeException("Usuário não encontrado"));
            
            // Atualizar último acesso
            usuario.setUltimoAcesso(java.time.LocalDateTime.now());
            usuarioRepository.save(usuario);
            
            return new JwtResponseDTO(jwt, usuario.getUsername(), usuario.getRole().name());
        } catch (BadCredentialsException e) {
            throw new RuntimeException("Credenciais inválidas");
        }
    }
}

