package com.farmacia.repository;

import com.farmacia.entity.Auditoria;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface AuditoriaRepository extends JpaRepository<Auditoria, Long> {
    
    List<Auditoria> findByUsuarioOrderByDataOperacaoDesc(String usuario);
    
    List<Auditoria> findByEntidadeAndEntidadeIdOrderByDataOperacaoDesc(String entidade, Long entidadeId);
    
    @Query("SELECT a FROM Auditoria a WHERE a.dataOperacao BETWEEN :inicio AND :fim ORDER BY a.dataOperacao DESC")
    List<Auditoria> findByPeriodo(@Param("inicio") LocalDateTime inicio, @Param("fim") LocalDateTime fim);
    
    @Query("SELECT a FROM Auditoria a WHERE a.acao = :acao ORDER BY a.dataOperacao DESC")
    List<Auditoria> findByAcao(@Param("acao") String acao);
}

