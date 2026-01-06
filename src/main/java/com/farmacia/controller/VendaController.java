package com.farmacia.controller;

import com.farmacia.dto.VendaCriadaDTO;
import com.farmacia.dto.VendaListagemDTO;
import com.farmacia.dto.VendaDTO;
import com.farmacia.service.VendaService;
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
 * Controller REST para gerenciamento de vendas.
 * Fornece endpoints para criar e consultar vendas de medicamentos.
 * 
 * @author Sistema de Farmácia
 * @version 1.0.0
 */
@RestController
@RequestMapping("/api/v1/vendas")
@Tag(name = "Vendas", description = "API para gerenciamento de vendas")
public class VendaController {
    
    private static final Logger logger = LoggerFactory.getLogger(VendaController.class);
    
    @Autowired
    private VendaService vendaService;
    
    /**
     * Lista todas as vendas cadastradas no sistema.
     * 
     * @return Lista de todas as vendas
     */
    @GetMapping
    @Operation(summary = "Listar todas as vendas")
    public ResponseEntity<List<VendaListagemDTO>> listarTodas() {
        logger.debug("Listando todas as vendas");
        return ResponseEntity.ok(vendaService.listarTodas());
    }
    
    /**
     * Busca uma venda específica pelo ID.
     * 
     * @param id ID da venda
     * @return Venda encontrada
     */
    @GetMapping("/{id}")
    @Operation(summary = "Buscar venda por ID")
    public ResponseEntity<VendaDTO> buscarPorId(@PathVariable Long id) {
        logger.debug("Buscando venda com ID: {}", id);
        return ResponseEntity.ok(vendaService.buscarPorId(id));
    }
    
    /**
     * Busca todas as vendas realizadas por um cliente específico.
     * 
     * @param clienteId ID do cliente
     * @return Lista de vendas do cliente
     */
    @GetMapping("/cliente/{clienteId}")
    @Operation(summary = "Buscar vendas por cliente")
    public ResponseEntity<List<VendaDTO>> buscarPorCliente(@PathVariable Long clienteId) {
        logger.debug("Buscando vendas do cliente com ID: {}", clienteId);
        return ResponseEntity.ok(vendaService.buscarPorCliente(clienteId));
    }
    
    /**
     * Cria uma nova venda no sistema.
     * Valida estoque, preços e medicamentos antes de processar a venda.
     * Atualiza o estoque automaticamente após a venda ser confirmada.
     * 
     * @param dto DTO contendo os dados da venda (cliente e itens)
     * @return Venda criada com status HTTP 201
     */
    @PostMapping
    @Operation(summary = "Criar nova venda")
    public ResponseEntity<VendaCriadaDTO> criar(@Valid @RequestBody VendaDTO dto) {
        logger.info("Criando nova venda para cliente ID: {}", dto.getClienteId());
        VendaCriadaDTO vendaCriada = vendaService.criar(dto);
        logger.info("Venda criada com sucesso. ID: {}, Valor Total: {}", 
                vendaCriada.getId(), vendaCriada.getValorTotal());
        return ResponseEntity.status(HttpStatus.CREATED).body(vendaCriada);
    }
    
    /**
     * Atualiza uma venda existente no sistema.
     * Reverte o estoque dos itens antigos e processa os novos itens.
     * Valida estoque, preços e medicamentos antes de processar a atualização.
     * 
     * @param id ID da venda a ser atualizada
     * @param dto DTO contendo os novos dados da venda (cliente e itens)
     * @return Venda atualizada
     */
    @PutMapping("/{id}")
    @Operation(summary = "Atualizar venda")
    public ResponseEntity<VendaDTO> atualizar(@PathVariable Long id, @Valid @RequestBody VendaDTO dto) {
        logger.info("Atualizando venda com ID: {}", id);
        VendaDTO vendaAtualizada = vendaService.atualizar(id, dto);
        logger.info("Venda atualizada com sucesso. ID: {}, Valor Total: {}", 
                vendaAtualizada.getId(), vendaAtualizada.getValorTotal());
        return ResponseEntity.ok(vendaAtualizada);
    }
    
    /**
     * Deleta uma venda do sistema.
     * Reverte o estoque de todos os itens da venda antes de deletar.
     * 
     * @param id ID da venda a ser deletada
     * @return Resposta vazia com status HTTP 204
     */
    @DeleteMapping("/{id}")
    @Operation(summary = "Deletar venda")
    public ResponseEntity<Void> deletar(@PathVariable Long id) {
        logger.info("Deletando venda com ID: {}", id);
        vendaService.deletar(id);
        logger.info("Venda deletada com sucesso. ID: {}", id);
        return ResponseEntity.noContent().build();
    }
}

