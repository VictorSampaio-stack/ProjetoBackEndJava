package com.farmacia.util;

import org.springframework.stereotype.Component;

/**
 * Utilitário para sanitização de inputs
 * Previne XSS e outros ataques de injeção
 */
@Component
public class InputSanitizer {
    
    /**
     * Remove ou escapa caracteres perigosos para prevenir XSS
     */
    public String sanitize(String input) {
        if (input == null) {
            return null;
        }
        
        return input
            .replace("<", "&lt;")
            .replace(">", "&gt;")
            .replace("\"", "&quot;")
            .replace("'", "&#x27;")
            .replace("/", "&#x2F;")
            .trim();
    }
    
    /**
     * Remove caracteres SQL perigosos
     */
    public String sanitizeSql(String input) {
        if (input == null) {
            return null;
        }
        
        return input
            .replace("'", "''")
            .replace(";", "")
            .replace("--", "")
            .replace("/*", "")
            .replace("*/", "")
            .trim();
    }
    
    /**
     * Valida tamanho máximo de string
     */
    public boolean isValidLength(String input, int maxLength) {
        return input == null || input.length() <= maxLength;
    }
    
    /**
     * Remove caracteres não alfanuméricos (exceto espaços e alguns especiais)
     */
    public String sanitizeAlphanumeric(String input) {
        if (input == null) {
            return null;
        }
        
        return input.replaceAll("[^a-zA-Z0-9\\s\\-_\\.]", "").trim();
    }
}

