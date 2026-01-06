package com.farmacia.config;

import com.farmacia.entity.Usuario;
import com.farmacia.repository.UsuarioRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * Componente responsável por inicializar dados padrão no banco de dados
 * quando a aplicação é iniciada pela primeira vez.
 * 
 * @author Sistema de Farmácia
 * @version 1.0.0
 */
@Component
public class DataInitializer implements CommandLineRunner {
    
    private static final Logger logger = LoggerFactory.getLogger(DataInitializer.class);
    
    @Autowired
    private UsuarioRepository usuarioRepository;
    
    @Autowired
    private PasswordEncoder passwordEncoder;
    
    /**
     * Método executado após a inicialização da aplicação.
     * Cria usuários padrão caso não existam no banco de dados.
     * 
     * @param args Argumentos da linha de comando
     */
    @Override
    public void run(String... args) {
        if (usuarioRepository.count() == 0) {
            logger.info("Inicializando usuários padrão no banco de dados");
            criarUsuarioAdmin();
            criarUsuarioGerente();
            criarUsuarioComum();
            logger.info("Usuários padrão criados com sucesso");
        } else {
            logger.debug("Usuários já existem no banco de dados. Pulando inicialização.");
        }
    }
    
    /**
     * Cria o usuário administrador padrão.
     * Credenciais: admin/admin123
     */
    private void criarUsuarioAdmin() {
        if (!usuarioRepository.findByUsername("admin").isPresent()) {
            Usuario admin = new Usuario();
            admin.setUsername("admin");
            admin.setPassword(passwordEncoder.encode("admin123"));
            admin.setEmail("admin@farmacia.com");
            admin.setRole(Usuario.Role.ADMIN);
            admin.setAtivo(true);
            usuarioRepository.save(admin);
            logger.info("Usuário ADMIN criado: admin/admin123");
        } else {
            logger.debug("Usuário ADMIN já existe");
        }
    }
    
    /**
     * Cria o usuário gerente padrão.
     * Credenciais: gerente/gerente123
     */
    private void criarUsuarioGerente() {
        if (!usuarioRepository.findByUsername("gerente").isPresent()) {
            Usuario gerente = new Usuario();
            gerente.setUsername("gerente");
            gerente.setPassword(passwordEncoder.encode("gerente123"));
            gerente.setEmail("gerente@farmacia.com");
            gerente.setRole(Usuario.Role.GERENTE);
            gerente.setAtivo(true);
            usuarioRepository.save(gerente);
            logger.info("Usuário GERENTE criado: gerente/gerente123");
        } else {
            logger.debug("Usuário GERENTE já existe");
        }
    }
    
    /**
     * Cria o usuário comum padrão.
     * Credenciais: user/user123
     */
    private void criarUsuarioComum() {
        if (!usuarioRepository.findByUsername("user").isPresent()) {
            Usuario user = new Usuario();
            user.setUsername("user");
            user.setPassword(passwordEncoder.encode("user123"));
            user.setEmail("user@farmacia.com");
            user.setRole(Usuario.Role.USER);
            user.setAtivo(true);
            usuarioRepository.save(user);
            logger.info("Usuário USER criado: user/user123");
        } else {
            logger.debug("Usuário USER já existe");
        }
    }
}
