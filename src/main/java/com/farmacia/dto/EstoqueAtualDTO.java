package com.farmacia.dto;

import com.farmacia.entity.MovimentacaoEstoque;
import java.time.LocalDateTime;

public class EstoqueAtualDTO {
    
    private Long medicamentoId;
    
    private MovimentacaoEstoque.TipoMovimentacao tipo;
    
    private LocalDateTime dataMovimentacao;
    
    private Integer estoqueAtual;
    
    public EstoqueAtualDTO() {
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
    
    public LocalDateTime getDataMovimentacao() {
        return dataMovimentacao;
    }
    
    public void setDataMovimentacao(LocalDateTime dataMovimentacao) {
        this.dataMovimentacao = dataMovimentacao;
    }
    
    public Integer getEstoqueAtual() {
        return estoqueAtual;
    }
    
    public void setEstoqueAtual(Integer estoqueAtual) {
        this.estoqueAtual = estoqueAtual;
    }
}

