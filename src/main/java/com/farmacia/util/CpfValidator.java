package com.farmacia.util;

/**
 * Utilitário para validação de CPF.
 * Implementa o algoritmo de validação de dígitos verificadores do CPF brasileiro.
 * 
 * @author Sistema de Farmácia
 * @version 1.0.0
 */
public class CpfValidator {
    
    /**
     * Valida se um CPF é válido usando o algoritmo de dígitos verificadores.
     * 
     * @param cpf CPF para validar (apenas números, 11 dígitos)
     * @return true se o CPF for válido, false caso contrário
     */
    public static boolean isValid(String cpf) {
        if (cpf == null || cpf.length() != 11) {
            return false;
        }
        
        // Verifica se todos os dígitos são iguais (CPFs inválidos conhecidos)
        if (cpf.matches("(\\d)\\1{10}")) {
            return false;
        }
        
        try {
            // Calcular primeiro dígito verificador
            int soma = 0;
            for (int i = 0; i < 9; i++) {
                int digito = Character.getNumericValue(cpf.charAt(i));
                soma += digito * (10 - i);
            }
            int primeiroDigito = 11 - (soma % 11);
            if (primeiroDigito >= 10) {
                primeiroDigito = 0;
            }
            
            // Verificar primeiro dígito
            if (Character.getNumericValue(cpf.charAt(9)) != primeiroDigito) {
                return false;
            }
            
            // Calcular segundo dígito verificador
            soma = 0;
            for (int i = 0; i < 10; i++) {
                int digito = Character.getNumericValue(cpf.charAt(i));
                soma += digito * (11 - i);
            }
            int segundoDigito = 11 - (soma % 11);
            if (segundoDigito >= 10) {
                segundoDigito = 0;
            }
            
            // Verificar segundo dígito
            return Character.getNumericValue(cpf.charAt(10)) == segundoDigito;
            
        } catch (NumberFormatException e) {
            return false;
        }
    }
}

