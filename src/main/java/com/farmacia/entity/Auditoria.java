package com.farmacia.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "auditoria")
public class Auditoria {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false, length = 50)
    private String usuario;
    
    @Column(nullable = false, length = 100)
    private String acao; // CREATE, UPDATE, DELETE, READ, LOGIN, etc.
    
    @Column(length = 50)
    private String entidade; // Medicamento, Cliente, Venda, etc.
    
    @Column(name = "entidade_id")
    private Long entidadeId;
    
    @Column(columnDefinition = "TEXT")
    private String detalhes; // JSON com dados alterados
    
    @Column(name = "ip_address", length = 45)
    private String ipAddress;
    
    @Column(name = "data_operacao", nullable = false, updatable = false)
    private LocalDateTime dataOperacao;
    
    @PrePersist
    protected void onCreate() {
        dataOperacao = LocalDateTime.now();
    }
    
    public Auditoria() {
    }
    
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public String getUsuario() {
        return usuario;
    }
    
    public void setUsuario(String usuario) {
        this.usuario = usuario;
    }
    
    public String getAcao() {
        return acao;
    }
    
    public void setAcao(String acao) {
        this.acao = acao;
    }
    
    public String getEntidade() {
        return entidade;
    }
    
    public void setEntidade(String entidade) {
        this.entidade = entidade;
    }
    
    public Long getEntidadeId() {
        return entidadeId;
    }
    
    public void setEntidadeId(Long entidadeId) {
        this.entidadeId = entidadeId;
    }
    
    public String getDetalhes() {
        return detalhes;
    }
    
    public void setDetalhes(String detalhes) {
        this.detalhes = detalhes;
    }
    
    public String getIpAddress() {
        return ipAddress;
    }
    
    public void setIpAddress(String ipAddress) {
        this.ipAddress = ipAddress;
    }
    
    public LocalDateTime getDataOperacao() {
        return dataOperacao;
    }
    
    public void setDataOperacao(LocalDateTime dataOperacao) {
        this.dataOperacao = dataOperacao;
    }
}

