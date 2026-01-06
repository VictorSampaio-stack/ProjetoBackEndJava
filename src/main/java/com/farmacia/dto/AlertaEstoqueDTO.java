package com.farmacia.dto;

import java.math.BigDecimal;

public class AlertaEstoqueDTO {
    
    private Long medicamentoId;
    private String nome;
    private Integer quantidadeEstoque;
    private Integer quantidadeMinima;
    private BigDecimal preco;
    private String categoria;
    
    public AlertaEstoqueDTO() {
    }
    
    public AlertaEstoqueDTO(Long medicamentoId, String nome, Integer quantidadeEstoque, Integer quantidadeMinima, BigDecimal preco, String categoria) {
        this.medicamentoId = medicamentoId;
        this.nome = nome;
        this.quantidadeEstoque = quantidadeEstoque;
        this.quantidadeMinima = quantidadeMinima;
        this.preco = preco;
        this.categoria = categoria;
    }
    
    public Long getMedicamentoId() {
        return medicamentoId;
    }
    
    public void setMedicamentoId(Long medicamentoId) {
        this.medicamentoId = medicamentoId;
    }
    
    public String getNome() {
        return nome;
    }
    
    public void setNome(String nome) {
        this.nome = nome;
    }
    
    public Integer getQuantidadeEstoque() {
        return quantidadeEstoque;
    }
    
    public void setQuantidadeEstoque(Integer quantidadeEstoque) {
        this.quantidadeEstoque = quantidadeEstoque;
    }
    
    public Integer getQuantidadeMinima() {
        return quantidadeMinima;
    }
    
    public void setQuantidadeMinima(Integer quantidadeMinima) {
        this.quantidadeMinima = quantidadeMinima;
    }
    
    public BigDecimal getPreco() {
        return preco;
    }
    
    public void setPreco(BigDecimal preco) {
        this.preco = preco;
    }
    
    public String getCategoria() {
        return categoria;
    }
    
    public void setCategoria(String categoria) {
        this.categoria = categoria;
    }
}

