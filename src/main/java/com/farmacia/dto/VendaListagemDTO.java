package com.farmacia.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.util.List;

public class VendaListagemDTO {
    
    private Long id;
    
    @NotNull(message = "Cliente é obrigatório")
    private Long clienteId;
    
    private BigDecimal valorTotal;
    
    @Valid
    @NotNull(message = "Itens são obrigatórios")
    private List<ItemVendaDTO> itens;
    
    public VendaListagemDTO() {
    }
    
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public Long getClienteId() {
        return clienteId;
    }
    
    public void setClienteId(Long clienteId) {
        this.clienteId = clienteId;
    }
    
    public BigDecimal getValorTotal() {
        return valorTotal;
    }
    
    public void setValorTotal(BigDecimal valorTotal) {
        this.valorTotal = valorTotal;
    }
    
    public List<ItemVendaDTO> getItens() {
        return itens;
    }
    
    public void setItens(List<ItemVendaDTO> itens) {
        this.itens = itens;
    }
}

