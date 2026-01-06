package com.farmacia.repository;

import com.farmacia.entity.MovimentacaoEstoque;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MovimentacaoEstoqueRepository extends JpaRepository<MovimentacaoEstoque, Long> {
    
    List<MovimentacaoEstoque> findByMedicamentoIdOrderByDataMovimentacaoDesc(Long medicamentoId);
    
    @Query("SELECT m FROM MovimentacaoEstoque m WHERE m.medicamento.id = :medicamentoId ORDER BY m.dataMovimentacao DESC")
    List<MovimentacaoEstoque> findHistoricoPorMedicamento(@Param("medicamentoId") Long medicamentoId);
}

