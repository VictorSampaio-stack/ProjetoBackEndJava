package com.farmacia.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public class AlertaValidadeDTO {
    
    private Long medicamentoId;
    private String nome;
    private LocalDate dataValidade;
    private Integer diasAteVencimento;
    private Integer quantidadeEstoque;
    private BigDecimal preco;
    private String categoria;
    
    public AlertaValidadeDTO() {
    }
    
    public AlertaValidadeDTO(Long medicamentoId, String nome, LocalDate dataValidade, Integer diasAteVencimento, Integer quantidadeEstoque, BigDecimal preco, String categoria) {
        this.medicamentoId = medicamentoId;
        this.nome = nome;
        this.dataValidade = dataValidade;
        this.diasAteVencimento = diasAteVencimento;
        this.quantidadeEstoque = quantidadeEstoque;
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
    
    public LocalDate getDataValidade() {
        return dataValidade;
    }
    
    public void setDataValidade(LocalDate dataValidade) {
        this.dataValidade = dataValidade;
    }
    
    public Integer getDiasAteVencimento() {
        return diasAteVencimento;
    }
    
    public void setDiasAteVencimento(Integer diasAteVencimento) {
        this.diasAteVencimento = diasAteVencimento;
    }
    
    public Integer getQuantidadeEstoque() {
        return quantidadeEstoque;
    }
    
    public void setQuantidadeEstoque(Integer quantidadeEstoque) {
        this.quantidadeEstoque = quantidadeEstoque;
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

