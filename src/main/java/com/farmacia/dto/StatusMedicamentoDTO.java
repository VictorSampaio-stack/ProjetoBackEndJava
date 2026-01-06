package com.farmacia.dto;

import jakarta.validation.constraints.NotNull;

/**
 * DTO para atualização de status de medicamento.
 * 
 * @author Sistema de Farmácia
 * @version 1.0.0
 */
public class StatusMedicamentoDTO {
    
    @NotNull(message = "Status ativo é obrigatório")
    private Boolean ativo;
    
    public StatusMedicamentoDTO() {
    }
    
    public StatusMedicamentoDTO(Boolean ativo) {
        this.ativo = ativo;
    }
    
    public Boolean getAtivo() {
        return ativo;
    }
    
    public void setAtivo(Boolean ativo) {
        this.ativo = ativo;
    }
}

