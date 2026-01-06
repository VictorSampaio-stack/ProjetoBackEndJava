package com.farmacia.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public class VendaDTO {
    
    @Schema(hidden = true)
    private Long id;
    
    @NotNull(message = "Cliente é obrigatório")
    private Long clienteId;
    
    @Schema(hidden = true)
    private LocalDateTime dataVenda;
    
    private BigDecimal valorTotal;
    
    @Valid
    @NotNull(message = "Itens são obrigatórios")
    private List<ItemVendaDTO> itens;
    
    public VendaDTO() {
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
    
    public LocalDateTime getDataVenda() {
        return dataVenda;
    }
    
    public void setDataVenda(LocalDateTime dataVenda) {
        this.dataVenda = dataVenda;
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

