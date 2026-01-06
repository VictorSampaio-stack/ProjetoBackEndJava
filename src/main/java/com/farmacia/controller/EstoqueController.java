package com.farmacia.controller;

import com.farmacia.dto.EstoqueAtualDTO;
import com.farmacia.dto.HistoricoEstoqueDTO;
import com.farmacia.dto.MovimentacaoEstoqueDTO;
import com.farmacia.service.EstoqueService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/estoque")
@Tag(name = "Estoque", description = "API para gerenciamento de estoque")
public class EstoqueController {
    
    @Autowired
    private EstoqueService estoqueService;
    
    @PostMapping("/entrada")
    @Operation(summary = "Registrar entrada de estoque")
    public ResponseEntity<MovimentacaoEstoqueDTO> registrarEntrada(@Valid @RequestBody MovimentacaoEstoqueDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(estoqueService.registrarEntrada(dto));
    }
    
    @PostMapping("/saida")
    @Operation(summary = "Registrar saída de estoque")
    public ResponseEntity<MovimentacaoEstoqueDTO> registrarSaida(@Valid @RequestBody MovimentacaoEstoqueDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(estoqueService.registrarSaida(dto));
    }
    
    @GetMapping("/{medicamentoId}")
    @Operation(summary = "Consultar estoque e histórico de movimentações de um medicamento")
    public ResponseEntity<EstoqueAtualDTO> consultarEstoque(@PathVariable Long medicamentoId) {
        return ResponseEntity.ok(estoqueService.consultarEstoqueAtual(medicamentoId));
    }
    
    @GetMapping("/{medicamentoId}/historico")
    @Operation(summary = "Consultar histórico completo de movimentações de um medicamento")
    public ResponseEntity<List<HistoricoEstoqueDTO>> consultarHistorico(@PathVariable Long medicamentoId) {
        return ResponseEntity.ok(estoqueService.consultarHistorico(medicamentoId));
    }
}

