package com.farmacia.repository;

import com.farmacia.entity.Medicamento;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface MedicamentoRepository extends JpaRepository<Medicamento, Long> {
    
    Optional<Medicamento> findByNome(String nome);
    
    List<Medicamento> findByFabricante(String fabricante);
    
    List<Medicamento> findByPrincipioAtivo(String principioAtivo);
    
    @Query("SELECT m FROM Medicamento m WHERE m.quantidadeEstoque < :quantidadeMinima")
    List<Medicamento> findEstoqueBaixo(@Param("quantidadeMinima") Integer quantidadeMinima);
    
    @Query("SELECT m FROM Medicamento m WHERE m.dataValidade <= :data")
    List<Medicamento> findMedicamentosVencidos(@Param("data") LocalDate data);
    
    @Query("SELECT m FROM Medicamento m WHERE m.nome LIKE %:nome% AND m.ativo = true")
    List<Medicamento> findByNomeContaining(@Param("nome") String nome);
    
    @Query("SELECT m FROM Medicamento m WHERE m.ativo = true")
    List<Medicamento> findByAtivoTrue();
    
    @Query("SELECT m FROM Medicamento m WHERE m.quantidadeEstoque < :quantidadeMinima AND m.ativo = true")
    List<Medicamento> findEstoqueBaixoAtivos(@Param("quantidadeMinima") Integer quantidadeMinima);
    
    @Query("SELECT m FROM Medicamento m WHERE m.dataValidade <= :data AND m.ativo = true")
    List<Medicamento> findMedicamentosVencidosAtivos(@Param("data") LocalDate data);
    
    @Query("SELECT m FROM Medicamento m WHERE m.quantidadeEstoque < :quantidadeMinima AND m.ativo = true ORDER BY m.quantidadeEstoque ASC")
    List<Medicamento> findEstoqueBaixoOrdenado(@Param("quantidadeMinima") Integer quantidadeMinima);
    
    @Query("SELECT m FROM Medicamento m WHERE m.dataValidade >= :dataInicio AND m.dataValidade <= :dataFim AND m.ativo = true ORDER BY m.dataValidade ASC")
    List<Medicamento> findMedicamentosValidadeProxima(@Param("dataInicio") LocalDate dataInicio, @Param("dataFim") LocalDate dataFim);
}

