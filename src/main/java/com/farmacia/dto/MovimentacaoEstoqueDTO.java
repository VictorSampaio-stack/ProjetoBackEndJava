package com.farmacia.dto;

import com.farmacia.entity.MovimentacaoEstoque;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;

public class MovimentacaoEstoqueDTO {
    
    @Schema(hidden = true)
    private Long id;
    
    @NotNull(message = "Medicamento é obrigatório")
    private Long medicamentoId;
    
    // Tipo é definido automaticamente pelo endpoint (ENTRADA ou SAIDA)
    // Não precisa ser enviado no request, será ignorado se enviado
    private MovimentacaoEstoque.TipoMovimentacao tipo;
    
    @NotNull(message = "Quantidade é obrigatória")
    @Min(value = 1, message = "Quantidade deve ser pelo menos 1")
    private Integer quantidade;
    
    private LocalDateTime dataMovimentacao;
    
    private String observacao;
    
    private Integer estoqueAnterior;
    
    private Integer estoqueAtual;
    
    public MovimentacaoEstoqueDTO() {
    }
    
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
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
    
    public Integer getEstoqueAnterior() {
        return estoqueAnterior;
    }
    
    public void setEstoqueAnterior(Integer estoqueAnterior) {
        this.estoqueAnterior = estoqueAnterior;
    }
    
    public Integer getEstoqueAtual() {
        return estoqueAtual;
    }
    
    public void setEstoqueAtual(Integer estoqueAtual) {
        this.estoqueAtual = estoqueAtual;
    }
}

