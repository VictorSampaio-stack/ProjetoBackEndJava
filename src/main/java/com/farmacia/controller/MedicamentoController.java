package com.farmacia.controller;

import com.farmacia.dto.MedicamentoDTO;
import com.farmacia.dto.StatusMedicamentoDTO;
import com.farmacia.service.MedicamentoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Controller REST para gerenciamento de medicamentos.
 * Fornece endpoints para criar, buscar, atualizar e deletar medicamentos.
 * 
 * @author Sistema de Farmácia
 * @version 1.0.0
 */
@RestController
@RequestMapping("/api/v1/medicamentos")
@Tag(name = "Medicamentos", description = "API para gerenciamento de medicamentos")
public class MedicamentoController {
    
    private static final Logger logger = LoggerFactory.getLogger(MedicamentoController.class);
    
    @Autowired
    private MedicamentoService medicamentoService;
    
    /**
     * Lista todos os medicamentos cadastrados no sistema.
     * 
     * @return Lista de medicamentos
     */
    @GetMapping
    @Operation(summary = "Listar todos os medicamentos")
    public ResponseEntity<List<MedicamentoDTO>> listarTodos() {
        logger.debug("Listando todos os medicamentos");
        return ResponseEntity.ok(medicamentoService.listarTodos());
    }
    
    /**
     * Busca um medicamento específico pelo ID.
     * 
     * @param id ID do medicamento
     * @return Medicamento encontrado
     */
    @GetMapping("/{id}")
    @Operation(summary = "Buscar medicamento por ID")
    public ResponseEntity<MedicamentoDTO> buscarPorId(@PathVariable Long id) {
        logger.debug("Buscando medicamento com ID: {}", id);
        return ResponseEntity.ok(medicamentoService.buscarPorId(id));
    }
    
    /**
     * Busca medicamentos pelo nome (busca parcial, case-insensitive).
     * 
     * @param nome Nome ou parte do nome do medicamento
     * @return Lista de medicamentos que correspondem ao nome
     */
    @GetMapping("/buscar")
    @Operation(summary = "Buscar medicamentos por nome")
    public ResponseEntity<List<MedicamentoDTO>> buscarPorNome(@RequestParam String nome) {
        logger.debug("Buscando medicamentos com nome: {}", nome);
        return ResponseEntity.ok(medicamentoService.buscarPorNome(nome));
    }
    
    /**
     * Lista medicamentos com estoque abaixo do limite especificado.
     * 
     * @param quantidadeMinima Quantidade mínima de estoque (padrão: 10)
     * @return Lista de medicamentos com estoque baixo
     */
    @GetMapping("/estoque-baixo")
    @Operation(summary = "Listar medicamentos com estoque baixo")
    public ResponseEntity<List<MedicamentoDTO>> buscarEstoqueBaixo(
            @RequestParam(defaultValue = "10") Integer quantidadeMinima) {
        logger.debug("Buscando medicamentos com estoque abaixo de: {}", quantidadeMinima);
        return ResponseEntity.ok(medicamentoService.buscarEstoqueBaixo(quantidadeMinima));
    }
    
    /**
     * Lista medicamentos que já estão vencidos (data de validade anterior à data atual).
     * 
     * @return Lista de medicamentos vencidos
     */
    @GetMapping("/vencidos")
    @Operation(summary = "Listar medicamentos vencidos")
    public ResponseEntity<List<MedicamentoDTO>> buscarMedicamentosVencidos() {
        logger.debug("Buscando medicamentos vencidos");
        return ResponseEntity.ok(medicamentoService.buscarMedicamentosVencidos());
    }
    
    /**
     * Cria um novo medicamento no sistema.
     * 
     * @param dto DTO contendo os dados do medicamento
     * @return Medicamento criado com status HTTP 201
     */
    @PostMapping
    @Operation(summary = "Criar novo medicamento")
    public ResponseEntity<MedicamentoDTO> criar(@Valid @RequestBody MedicamentoDTO dto) {
        logger.info("Criando novo medicamento: {}", dto.getNome());
        MedicamentoDTO medicamentoCriado = medicamentoService.criar(dto);
        logger.info("Medicamento criado com sucesso. ID: {}", medicamentoCriado.getId());
        return ResponseEntity.status(HttpStatus.CREATED).body(medicamentoCriado);
    }
    
    /**
     * Atualiza os dados de um medicamento existente.
     * 
     * @param id ID do medicamento a ser atualizado
     * @param dto DTO contendo os novos dados do medicamento
     * @return Medicamento atualizado
     */
    @PutMapping("/{id}")
    @Operation(summary = "Atualizar medicamento")
    public ResponseEntity<MedicamentoDTO> atualizar(@PathVariable Long id, 
                                                     @Valid @RequestBody MedicamentoDTO dto) {
        logger.info("Atualizando medicamento com ID: {}", id);
        return ResponseEntity.ok(medicamentoService.atualizar(id, dto));
    }
    
    /**
     * Realiza soft delete de um medicamento (marca como inativo ao invés de deletar fisicamente).
     * 
     * @param id ID do medicamento a ser deletado
     * @return Resposta vazia com status HTTP 204
     */
    @DeleteMapping("/{id}")
    @Operation(summary = "Deletar medicamento (soft delete - marca como inativo)")
    public ResponseEntity<Void> deletar(@PathVariable Long id) {
        logger.info("Deletando (soft delete) medicamento com ID: {}", id);
        medicamentoService.deletar(id);
        logger.info("Medicamento deletado com sucesso. ID: {}", id);
        return ResponseEntity.noContent().build();
    }
    
    /**
     * Atualiza o status (ativo/inativo) de um medicamento.
     * 
     * @param id ID do medicamento
     * @param statusDTO DTO contendo o status (ativo: true/false)
     * @return Medicamento atualizado
     */
    @PatchMapping("/{id}/status")
    @Operation(summary = "Atualizar status do medicamento (ativar/inativar)")
    public ResponseEntity<MedicamentoDTO> atualizarStatus(
            @PathVariable Long id, 
            @Valid @RequestBody StatusMedicamentoDTO statusDTO) {
        logger.info("Atualizando status do medicamento ID: {} para: {}", id, statusDTO.getAtivo());
        return ResponseEntity.ok(medicamentoService.atualizarStatus(id, statusDTO.getAtivo()));
    }
}

