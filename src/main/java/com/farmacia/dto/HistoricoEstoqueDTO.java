package com.farmacia.dto;

import com.farmacia.entity.MovimentacaoEstoque;
import java.time.LocalDateTime;

public class HistoricoEstoqueDTO {
    
    private Long medicamentoId;
    
    private MovimentacaoEstoque.TipoMovimentacao tipo;
    
    private Integer quantidade;
    
    private LocalDateTime dataMovimentacao;
    
    private String observacao;
    
    public HistoricoEstoqueDTO() {
    }
    
    public Long getMedicamentoId() {
        return medicamentoId;
    }
    
    public void setMedicamentoId(Long medicamentoId) {
        this.medicamentoId = medicamentoId;
    }
    
    public MovimentacaoEstoque.TipoMovimentacao getTipo() {
        return tipo;
    }
    
    public void setTipo(MovimentacaoEstoque.TipoMovimentacao tipo) {
        this.tipo = tipo;
    }
    
    public Integer getQuantidade() {
        return quantidade;
    }
    
    public void setQuantidade(Integer quantidade) {
        this.quantidade = quantidade;
    }
    
    public LocalDateTime getDataMovimentacao() {
        return dataMovimentacao;
    }
    
    public void setDataMovimentacao(LocalDateTime dataMovimentacao) {
        this.dataMovimentacao = dataMovimentacao;
    }
    
    public String getObservacao() {
        return observacao;
    }
    
    public void setObservacao(String observacao) {
        this.observacao = observacao;
    }
}

